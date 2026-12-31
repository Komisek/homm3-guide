// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.pictures

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import cz.homm3guide.content.LText
import cz.homm3guide.content.PictureArea
import cz.homm3guide.content.PictureBook
import cz.homm3guide.content.PictureDocument
import cz.homm3guide.content.PictureShape
import cz.homm3guide.content.PictureSite
import cz.homm3guide.content.WebPicture
import java.io.ByteArrayOutputStream
import java.io.Closeable
import java.io.File
import java.io.OutputStream
import java.net.HttpURLConnection
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.net.URL
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.concurrent.thread
import kotlin.random.Random
import kotlinx.coroutines.flow.MutableStateFlow

/** One request and its answer. */
class Exchange(val path: String, private val headers: Map<String, String>, private val output: OutputStream) {
    /** The first byte that the other side wants. */
    val start: Int = header("Range")?.substringAfter("bytes=")?.substringBefore('-')?.toInt() ?: 0
    val answer = mutableMapOf<String, String>()

    fun header(name: String): String? = headers[name.lowercase()]

    /** Sends the [body]. With a larger [length] the connection breaks before everything has arrived. */
    fun send(code: Int, body: ByteArray = ByteArray(0), length: Int = body.size) {
        val lines = listOf("HTTP/1.1 $code Answer", "Content-Length: $length", "Connection: close") + answer.map { "${it.key}: ${it.value}" }
        output.write((lines.joinToString("\r\n") + "\r\n\r\n").toByteArray())
        output.write(body)
        output.flush()
    }
}

/**
 * Plays the publisher and the community site: a small server on this machine, with invented documents. No test asks a real site, and
 * no picture of the game is involved.
 */
class FakePublisher : Closeable {
    private val server = ServerSocket(0, 50, InetAddress.getLoopbackAddress())

    /** The bytes behind every path. */
    val files = ConcurrentHashMap<String, ByteArray>()

    /** Path and first wanted byte of every request, in order. */
    val requests = CopyOnWriteArrayList<String>()

    /** Handles a request in another way. True when it did. */
    @Volatile var special: (Exchange) -> Boolean = { false }

    /** Every address leads to this server, whatever its host is. */
    val connector = Connector { url -> URL("http://127.0.0.1:${server.localPort}${url.path}").openConnection() as HttpURLConnection }

    init {
        thread(isDaemon = true) {
            // Closing the server ends the loop.
            runCatching { while (true) server.accept().let { socket -> thread(isDaemon = true) { runCatching { socket.use(::answer) } } } }
        }
    }

    private fun answer(socket: Socket) {
        val input = socket.getInputStream().bufferedReader(Charsets.ISO_8859_1)
        val path = input.readLine().split(' ')[1]
        val headers = generateSequence { input.readLine().ifEmpty { null } }.associate { it.substringBefore(':').lowercase() to it.substringAfter(':').trim() }
        val exchange = Exchange(path, headers, socket.getOutputStream())
        requests += path + if (exchange.start > 0) " from ${exchange.start}" else ""
        if (!special(exchange)) serve(exchange)
    }

    /** Sends the file, or the rest of it when the server still has the same edition. [upTo] cuts the connection after so many bytes. */
    fun serve(exchange: Exchange, upTo: Int? = null) {
        val file = files[exchange.path] ?: return exchange.send(404)
        val mark = "\"${sha256(file).take(12)}\""
        val start = if (exchange.header("If-Range") == mark) exchange.start else 0
        exchange.answer["ETag"] = mark
        exchange.answer["Content-Type"] = if (exchange.path.endsWith(".pdf")) "application/pdf" else "image/webp"
        if (start > 0) exchange.answer["Content-Range"] = "bytes $start-${file.size - 1}/${file.size}"
        exchange.send(if (start > 0) 206 else 200, file.copyOfRange(start, upTo ?: file.size), file.size - start)
    }

    override fun close() = server.close()
}

fun sha256(bytes: ByteArray): String = MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

/** The network of the device in a test. */
class FakeNetworks(private val connector: Connector) : Networks {
    override val way = MutableStateFlow<Way?>(Way(true, connector))

    fun wifi() { way.value = Way(true, connector) }
    fun mobile() { way.value = Way(false, connector) }
    fun none() { way.value = null }
}

/** Draws every picture of a document so that it has the fingerprint of the crop map, unless [prints] says something else. */
class FakePages(private val book: PictureBook, private val document: PictureDocument, override val pages: Int = document.pages, private val prints: Map<String, String> = emptyMap(), private val size: Pair<Int, Int> = 595 to 842) : PageDrawer {
    override fun size(page: Int) = size

    override fun draw(page: Int, scale: Float, left: Int, top: Int, into: Bitmap) {
        val canvas = Canvas(into).apply { translate(-left.toFloat(), -top.toFloat()) }
        val paint = Paint().apply { isAntiAlias = false }
        for ((id, area) in book.of(document)[page].orEmpty()) {
            if (area.scale.toFloat() != scale) continue
            val place = PictureLoader.pixels(area, document)
            val print = prints[id] ?: area.print
            for (row in 0..7) for (column in 0..7) {
                val brightness = print[row * 8 + column].digitToInt(16) * 16 + 8
                paint.color = Color.rgb(brightness, brightness, brightness)
                canvas.drawRect(
                    Rect(
                        place.left + place.width() * column / 8, place.top + place.height() * row / 8,
                        place.left + place.width() * (column + 1) / 8, place.top + place.height() * (row + 1) / 8,
                    ),
                    paint,
                )
            }
        }
    }

    override fun close() = Unit
}

/** An invented crop map with two packs: "core" with two documents and pictures of the community, "rampart" with one document. */
object SmallBook {
    private val random = Random(7)
    private fun print() = buildString { repeat(64) { append(random.nextInt(16).digitToChar(16)) } }

    fun bytes(name: String, edition: String = "first"): ByteArray = "%PDF-1.4 $name $edition ".toByteArray() + Random(name.hashCode()).nextBytes(700_000)

    fun path(id: String) = "/files/$id.pdf"

    private fun document(id: String, product: String, count: Int) = PictureDocument(
        id = id, product = product, url = "https://publisher.example${path(id)}", bytes = bytes(id).size.toLong(), sha256 = sha256(bytes(id)),
        pages = 4, size = listOf(595.28, 841.89), count = count, cached = 40_000,
    )

    private fun areas(id: String, doc: Int): Map<String, PictureArea> = buildMap {
        for (page in 0..2) for (n in 0..5) {
            val left = 500 + n % 3 * 3000
            val top = 500 + n / 3 * 4000
            put("$id/${page + 1}/card-$n", PictureArea(doc, page, listOf(left, top, left + 2500, top + 3000), PictureShape.RECT, print = print()))
        }
        put("$id/4/symbol", PictureArea(doc, 3, listOf(5000, 5000, 5300, 5200), PictureShape.FREE, scale = 8.0, print = print()))
    }

    /** A picture of the community: a grey pattern as a WebP file. */
    val webFile: ByteArray by lazy {
        val bitmap = Bitmap.createBitmap(80, 112, Bitmap.Config.ARGB_8888)
        for (y in 0 until 112) for (x in 0 until 80) bitmap.setPixel(x, y, Color.rgb(x * 3, x * 3, x * 3))
        @Suppress("DEPRECATION")
        ByteArrayOutputStream().also { bitmap.compress(Bitmap.CompressFormat.WEBP, 100, it) }.toByteArray()
    }

    val book: PictureBook by lazy {
        val print = Look.of(android.graphics.BitmapFactory.decodeByteArray(webFile, 0, webFile.size))
        PictureBook(
            format = 1,
            documents = listOf(document("rules", "core", 19), document("guide", "core", 19), document("other", "rampart", 19)),
            pictures = areas("rules", 0) + areas("guide", 1) + areas("other", 2),
            sites = listOf(PictureSite("fans", "Fans", "https://fans.example/", "https://fans.example/assets/", "2026-12-31", LText("By fans."))),
            web = (1..4).associate { "fans/pack-$it.webp" to WebPicture(0, "pack-$it.webp", "core", webFile.size.toLong(), listOf(80, 112), print) },
        )
    }

    /** Puts all files on the server. */
    fun publish(server: FakePublisher) {
        book.documents.forEach { server.files[path(it.id)] = bytes(it.id) }
        book.web.values.forEach { server.files["/assets/${it.file}"] = webFile }
    }

    fun documentOf(file: File): PictureDocument = book.document(file.name.substringBefore('.'))!!
}
