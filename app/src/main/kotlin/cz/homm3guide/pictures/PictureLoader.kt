// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.pictures

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Rect
import android.util.Log
import androidx.core.graphics.createBitmap
import cz.homm3guide.content.PictureArea
import cz.homm3guide.content.PictureBook
import cz.homm3guide.content.PictureDocument
import cz.homm3guide.content.PicturePack
import cz.homm3guide.content.WebPicture
import java.io.File
import java.io.IOException
import java.security.MessageDigest
import kotlin.coroutines.coroutineContext
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/** What the loader needs from the outside. The tests bring their own server, clock and documents. */
class PictureTools(
    val fetcher: () -> Fetcher,
    val open: (File) -> PageDrawer = ::PdfPages,
    val freeSpace: (File) -> Long = File::getUsableSpace,
    val pause: suspend (Long) -> Unit = ::delay,
)

/**
 * Brings the pictures to the device: loads one document after the other, cuts the known rectangles out of its pages and deletes the
 * document again. Only what is missing is loaded.
 *
 * [ways] are the networks that the settings allow, null while there is none.
 */
class PictureLoader(
    private val book: PictureBook,
    private val store: PictureStore,
    private val folder: File,
    private val ways: Flow<Way?>,
    private val tools: PictureTools,
    private val onStep: (step: PictureStep, fraction: Float) -> Unit,
) {
    /** What came out: problems by document or product, and pictures that have to be left out. */
    class Outcome(val problems: Map<String, PictureProblem>, val refused: Set<String>)

    /** One part of an order. [bytes] is what has to be loaded, [stored] what stays on the device. */
    private inner class Errand(val id: String, val bytes: Long, val stored: Long, val run: suspend Errand.() -> Unit) {
        fun tellLoading(loaded: Long) = tell(PictureStep.Loading(id, loaded, bytes), done(LOADING_PART * loaded / bytes))
        fun tellCutting(done: Int, total: Int) = tell(PictureStep.Cutting(id, done, total), done(LOADING_PART + (1 - LOADING_PART) * done / total))
        fun done(part: Float): Float = ((finished + bytes * part.coerceIn(0f, 1f)) / all).coerceIn(0f, 1f)
    }

    private val fetcher = tools.fetcher()
    private var finished = 0L
    private var all = 1L
    private var fraction = 0f
    private val refused = mutableSetOf<String>()

    suspend fun run(packs: List<PicturePack>, withWeb: Boolean, known: Set<String>): Outcome {
        folder.mkdirs()
        refused += known
        val errands = packs.flatMap { pack -> pack.documents.mapNotNull(::errand) } + if (withWeb) packs.mapNotNull(::webErrand) else emptyList()
        // Rests of documents that nobody waits for.
        val names = errands.map { it.id }
        folder.listFiles().orEmpty().filter { it.name.substringBefore('.') !in names }.forEach { it.delete() }
        all = errands.sumOf { it.bytes }.coerceAtLeast(1)
        val problems = mutableMapOf<String, PictureProblem>()
        for (errand in errands) {
            try {
                if (tools.freeSpace(folder) < errand.bytes + errand.stored + RESERVE) throw PictureTrouble(PictureProblem.NO_SPACE)
                errand.run(errand)
            } catch (trouble: PictureTrouble) {
                problems[errand.id] = trouble.problem
                // The next document would not fit either.
                if (trouble.problem == PictureProblem.NO_SPACE) break
            } catch (error: IOException) {
                coroutineContext.ensureActive()
                problems[errand.id] = if (isFull()) PictureProblem.NO_SPACE else PictureProblem.BROKEN
            } catch (error: CancellationException) {
                throw error
            } catch (error: RuntimeException) {
                // Some devices fail in ways that nobody expects. That may cost this document, but not the others and not the app.
                Log.w(TAG, "The pictures of ${errand.id} failed", error)
                problems[errand.id] = PictureProblem.UNEXPECTED
            }
            finished += errand.bytes
        }
        return Outcome(problems, refused.toSet())
    }

    private fun isMissing(id: String) = id !in store.available.value && id !in refused

    /** Less than this is left: a write has failed because the storage is full. */
    private fun isFull() = tools.freeSpace(folder) < RESERVE / 10

    // ------------------------------------------------------------------------------------------ documents

    private fun errand(document: PictureDocument): Errand? {
        val missing = book.of(document).values.flatten().map { it.first }.filter(::isMissing)
        if (missing.isEmpty()) return null
        return Errand(document.id, document.bytes, document.cached * missing.size / document.count) {
            val file = File(folder, "${document.id}.pdf")
            if (!file.exists()) {
                val part = File(folder, "${document.id}.part")
                persistently(part) { connector -> fetcher.load(document.url, part, limitFor(document.bytes), connector, ::tellLoading) }
                if (!part.renameTo(file)) throw IOException("${part.name} cannot be renamed")
            }
            // One byte for every start of the drawing that made no progress. Should a document bring the PDF engine down and the app with it,
            // the app must not run into the same trouble at every start.
            val tries = File(folder, "${document.id}.${missing.size}.tries")
            try {
                if (tries.length() >= MOST_TRIES) throw PictureTrouble(PictureProblem.BROKEN, "drawing it has ended the app")
                tries.appendText("I")
                cut(document, file, missing.toSet()) { done, total -> tellCutting(done, total) }
            } finally {
                folder.listFiles().orEmpty().filter { it.name.startsWith("${document.id}.") && it.extension == tries.extension }.forEach { it.delete() }
                // After a stop in the middle the document is still here for the next time.
                if (coroutineContext.isActive) file.delete()
            }
        }
    }

    private suspend fun cut(document: PictureDocument, file: File, wanted: Set<String>, onPage: (Int, Int) -> Unit) {
        if (!file.inputStream().use { input -> ByteArray(1024).let { String(it, 0, input.read(it).coerceAtLeast(0), Charsets.ISO_8859_1) } }.contains("%PDF-")) {
            throw PictureTrouble(PictureProblem.BROKEN, "no PDF")
        }
        val isKnown = hash(file) == document.sha256
        // Of a new edition all pictures are compared: only together they tell whether the pages still look the same.
        val pages = book.of(document).mapValues { (_, areas) -> if (isKnown) areas.filter { it.first in wanted } else areas }.filterValues { it.isNotEmpty() }
        val wrong = mutableListOf<String>()
        val right = mutableListOf<String>()
        var isThrough = false
        try {
            tools.open(file).use { pdf ->
                if (pdf.pages != document.pages) throw PictureTrouble(if (isKnown) PictureProblem.BROKEN else PictureProblem.CHANGED, "${pdf.pages} pages")
                pages.entries.forEachIndexed { index, (page, areas) ->
                    coroutineContext.ensureActive()
                    onPage(index, pages.size)
                    if (!isKnown && !hasSize(pdf.size(page), document)) throw PictureTrouble(PictureProblem.CHANGED, "size of page $page")
                    draw(pdf, document, page, areas) { id, area, bitmap ->
                        val print = Look.of(bitmap)
                        // The rectangles of a known file are right. It can only happen that the device could not draw it.
                        val isRight = if (isKnown) !Look.isBlank(print) || Look.isBlank(area.print) else Look.isSame(print, area.print)
                        if (!isRight) {
                            wrong += id
                        } else {
                            if (id in wanted) save(id, bitmap)
                            right += id
                        }
                    }
                    if (isKnown) store.publish(right)
                }
            }
            isThrough = true
        } catch (error: IOException) {
            coroutineContext.ensureActive()
            throw PictureTrouble(if (isFull()) PictureProblem.NO_SPACE else PictureProblem.BROKEN, error.message.orEmpty())
        } catch (_: OutOfMemoryError) {
            throw PictureTrouble(PictureProblem.BROKEN, "not enough memory for a page")
        } finally {
            // Without the last page nobody knows whether a new edition still looks the same.
            if (!isThrough && !isKnown) store.delete(right.filter { it in wanted })
        }
        if (wrong.size > (right.size + wrong.size) * MOST_WRONG) {
            store.delete(right.filter { it in wanted })
            throw PictureTrouble(if (isKnown) PictureProblem.BROKEN else PictureProblem.CHANGED, "${wrong.size} of ${right.size + wrong.size} pictures differ")
        }
        refused += wrong
        store.publish(right.filter { it in wanted })
    }

    private fun hasSize(size: Pair<Int, Int>, document: PictureDocument): Boolean =
        abs(size.first - document.size[0]) <= SIZE_TOLERANCE && abs(size.second - document.size[1]) <= SIZE_TOLERANCE

    /** Cuts pictures out of a page. The ones with the usual scale share one drawing of the page. */
    private fun draw(pdf: PageDrawer, document: PictureDocument, page: Int, areas: List<Pair<String, PictureArea>>, use: (String, PictureArea, Bitmap) -> Unit) {
        val (together, alone) = areas.partition { it.second.scale == PictureArea.PAGE_SCALE }
        if (together.isNotEmpty()) {
            val places = together.map { (_, area) -> pixels(area, document) }
            val sheet = Rect(places.first()).apply { places.forEach { union(it) } }
            withDrawing(pdf, page, PictureArea.PAGE_SCALE, sheet) { drawing ->
                together.zip(places) { (id, area), place ->
                    val picture = Bitmap.createBitmap(drawing, place.left - sheet.left, place.top - sheet.top, place.width(), place.height())
                    use(id, area, picture)
                    if (picture !== drawing) picture.recycle()
                }
            }
        }
        for ((id, area) in alone) withDrawing(pdf, page, area.scale, pixels(area, document)) { use(id, area, it) }
    }

    private fun withDrawing(pdf: PageDrawer, page: Int, scale: Double, place: Rect, use: (Bitmap) -> Unit) {
        val bitmap = createBitmap(place.width(), place.height())
        try {
            // A page has no colour of its own where nothing is printed.
            bitmap.eraseColor(Color.WHITE)
            pdf.draw(page, scale.toFloat(), place.left, place.top, bitmap)
            use(bitmap)
        } finally {
            bitmap.recycle()
        }
    }

    private fun save(id: String, bitmap: Bitmap) = store.save(id) { output ->
        if (!bitmap.compress(Bitmap.CompressFormat.JPEG, QUALITY, output)) throw IOException("$id cannot be written")
    }

    // ------------------------------------------------------------------------------------------ pictures of the community

    private fun webErrand(pack: PicturePack): Errand? {
        val missing = pack.web.filterKeys(::isMissing)
        if (missing.isEmpty()) return null
        val bytes = missing.values.sumOf { it.bytes }
        return Errand(WEB + pack.id, bytes, bytes) {
            var before = 0L
            var gone = 0
            val file = File(folder, "$id.part")
            for ((picture, source) in missing) {
                try {
                    val address = book.sites[source.site].files + source.file
                    persistently(file) { connector -> fetcher.load(address, file, limitFor(source.bytes), connector) { tellLoading(before + it) } }
                    if (looksRight(file, source)) {
                        store.save(picture) { output -> file.inputStream().use { it.copyTo(output) } }
                        store.publish(listOf(picture))
                    } else {
                        refused += picture
                    }
                } catch (trouble: PictureTrouble) {
                    // One missing picture is no reason to stop. When there are several, the site has changed.
                    if (trouble.problem != PictureProblem.GONE || ++gone >= MOST_GONE) throw trouble
                } finally {
                    file.delete()
                }
                before += source.bytes
                // The site is the work of volunteers.
                tools.pause(REST_BETWEEN_PICTURES)
            }
            if (gone > 0) throw PictureTrouble(PictureProblem.GONE)
        }
    }

    private fun looksRight(file: File, source: WebPicture): Boolean {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.path, bounds)
        if (bounds.outWidth.toLong() * bounds.outHeight > MOST_PIXELS) return false
        val bitmap = BitmapFactory.decodeFile(file.path) ?: return false
        val ratio = bitmap.width.toFloat() / bitmap.height * source.size[1] / source.size[0]
        return (abs(ratio - 1) < 0.03f && Look.isSame(Look.of(bitmap), source.print)).also { bitmap.recycle() }
    }

    // ------------------------------------------------------------------------------------------ patience

    /**
     * Tries again after a pause when the connection breaks or the server is busy. Without a network that may be used it waits as long as it takes.
     * [file] tells whether a try got further than the one before.
     */
    private suspend fun Errand.persistently(file: File, load: suspend (Connector) -> Unit) {
        var failures = 0
        while (true) {
            val way = ways.first() ?: run {
                tell(PictureStep.Waiting(id), fraction)
                ways.filterNotNull().first()
            }
            val size = file.length()
            val trouble = try {
                if (whileAllowed { load(way.connector) }) return
                continue
            } catch (error: PictureTrouble) {
                if (!error.problem.isPassing) throw error
                error
            } catch (error: IOException) {
                if (isFull()) throw PictureTrouble(PictureProblem.NO_SPACE)
                PictureTrouble(PictureProblem.CONNECTION, error.message.orEmpty())
            }
            if (file.length() > size + PROGRESS) failures = 0
            if (failures == PAUSES.size) throw trouble
            tell(PictureStep.Resting(id), fraction)
            tools.pause(maxOf(PAUSES[failures++], trouble.wait.coerceAtMost(LONGEST_PAUSE)))
        }
    }

    /** False when the network went away or may not be used any more before the [block] was finished. */
    private suspend fun whileAllowed(block: suspend () -> Unit): Boolean = coroutineScope {
        val work = async { block() }
        val watch = launch {
            ways.first { it == null }
            work.cancel()
        }
        try {
            work.await()
            true
        } catch (_: CancellationException) {
            ensureActive()
            false
        } finally {
            watch.cancel()
        }
    }

    private fun tell(step: PictureStep, part: Float) {
        fraction = part
        onStep(step, part)
    }

    companion object {
        /** Marks the pictures of the community for a product, for example "web-core". */
        const val WEB = "web-"

        /** The name in the log of the device, for errors that nobody expected. */
        const val TAG = "Pictures"
        private const val QUALITY = 88

        /** What has to stay free on the device. */
        private const val RESERVE = 50_000_000L

        /** Loading takes most of the time, cutting the rest. */
        private const val LOADING_PART = 0.85f

        /** When more pictures than this differ, the whole document has changed. */
        private const val MOST_WRONG = 0.1
        private const val SIZE_TOLERANCE = 2.0
        private const val MOST_GONE = 3

        /** A picture of the community that needs more than 32 MB of memory is of no use. The ones that we know have 0.8 million pixels. */
        private const val MOST_PIXELS = 8_000_000
        private const val MOST_TRIES = 3
        private const val PROGRESS = 256 * 1024
        private const val REST_BETWEEN_PICTURES = 150L
        private const val LONGEST_PAUSE = 120_000L
        private val PAUSES = listOf(2_000L, 10_000L, 30_000L)

        private fun limitFor(bytes: Long) = bytes * 2 + 10_000_000

        /** The place of a picture on its page in pixels, rounded in the same way as in tools/measure_pictures.py. */
        fun pixels(area: PictureArea, document: PictureDocument): Rect {
            fun at(index: Int) = area.at[index] / PictureArea.WHOLE.toDouble() * document.size[index % 2] * area.scale
            val left = floor(at(0)).toInt()
            val top = floor(at(1)).toInt()
            return Rect(left, top, maxOf(left + 1, ceil(at(2)).toInt()), maxOf(top + 1, ceil(at(3)).toInt()))
        }

        fun hash(file: File): String {
            val digest = MessageDigest.getInstance("SHA-256")
            file.inputStream().use { input ->
                val buffer = ByteArray(64 * 1024)
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    digest.update(buffer, 0, count)
                }
            }
            return digest.digest().joinToString("") { "%02x".format(it) }
        }
    }
}
