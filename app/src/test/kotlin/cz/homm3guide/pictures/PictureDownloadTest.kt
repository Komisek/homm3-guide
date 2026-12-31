// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.pictures

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import cz.homm3guide.content.PictureBook
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The download from the first tap to the picture on the screen, against a server on this machine. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35])
class PictureDownloadTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val server = FakePublisher()
    private val networks = FakeNetworks(server.connector)
    private val onlyFree = MutableStateFlow(true)
    private val pauses = CopyOnWriteArrayList<Long>()
    private val scopes = mutableListOf<CoroutineScope>()
    private var space = Long.MAX_VALUE
    private var pages: (File) -> PageDrawer = { FakePages(SmallBook.book, SmallBook.documentOf(it)) }

    private val keeper = object : Keeper {
        val calls = CopyOnWriteArrayList<String>()
        override fun keep(onlyFree: Boolean) { calls += if (onlyFree) "free" else "any" }
        override fun release() { calls += "release" }
    }

    @Before
    fun publish() = SmallBook.publish(server)

    @After
    fun close() {
        scopes.forEach { it.cancel() }
        server.close()
    }

    /** The app after a start of the process. */
    private fun start(book: PictureBook = SmallBook.book, version: String = "1", networks: Networks = this.networks): Pictures {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default).also { scopes += it }
        val tools = PictureTools({ Fetcher("Test") }, { pages(it) }, { space }, { pauses += it })
        return Pictures(folder.root, { book }, { version }, onlyFree, networks, keeper, tools, scope).also { runBlocking { it.prepare() } }
    }

    private fun waitFor(condition: () -> Boolean) = runBlocking {
        withTimeout(20_000) { while (!condition()) delay(5) }
    }

    /** Waits until an order was given and has ended. */
    private fun Pictures.finish(): PictureOrder = runBlocking {
        withTimeout(20_000) { status.first { it.order.wasAsked && !it.order.isActive && it.step == null }.order }
    }

    private fun Pictures.get(vararg packs: String, withWeb: Boolean = true, again: Boolean = false): PictureOrder {
        runBlocking { download(packs.toSet(), withWeb, again).join() }
        return finish()
    }

    private val coreIds = SmallBook.book.packs.first { it.id == "core" }.let { pack -> pack.documents.flatMap { SmallBook.book.of(it).values.flatten().map { (id, _) -> id } } + pack.web.keys }.toSet()

    @Test
    fun `without an order nothing is loaded`() {
        val pictures = start()
        assertEquals(emptySet<String>(), pictures.available.value)
        assertFalse(pictures.status.value.order.wasAsked)
        assertNull(runBlocking { pictures.load("rules/1/card-0", 100, 100) })
        assertEquals(emptyList<String>(), server.requests)
    }

    @Test
    fun `an order brings all pictures of its pack and deletes the documents again`() {
        val pictures = start()
        val steps = CopyOnWriteArrayList<PictureStatus>()
        CoroutineScope(Dispatchers.Unconfined).also { scopes += it }.launch { pictures.status.collect { steps += it } }
        val order = pictures.get("core")
        assertEquals(coreIds, pictures.available.value)
        assertEquals(emptyMap<String, PictureProblem>(), order.problems)
        assertEquals(setOf("core"), order.packs)
        // Every document and every picture was asked for once.
        assertEquals(listOf("/files/rules.pdf", "/files/guide.pdf") + (1..4).map { "/assets/pack-$it.webp" }, server.requests)
        assertTrue("documents are left", folder.root.walk().none { it.name.endsWith(".pdf") || it.name.endsWith(".part") })
        val fractions = steps.map { it.fraction }
        assertTrue("$fractions", fractions.zipWithNext().all { (a, b) -> b >= a || b == 0f } && fractions.max() > 0.9f)
        assertTrue(steps.any { it.step is PictureStep.Loading } && steps.any { it.step is PictureStep.Cutting })
        assertEquals("free", keeper.calls.first { it != "release" })
        assertEquals("release", keeper.calls.last())
        assertEquals(Pictures.Missing(0, 0), pictures.missing(pictures.book.packs.first(), true, pictures.available.value, order))
    }

    @Test
    fun `a picture shows what lies in its rectangle`() {
        val pictures = start()
        pictures.get("core")
        for (id in listOf("rules/2/card-4", "guide/4/symbol")) {
            val area = SmallBook.book.pictures.getValue(id)
            val place = PictureLoader.pixels(area, SmallBook.book.documents[area.doc])
            val file = folder.root.walk().filter { it.extension == "jpg" && it.path.contains("/${id.substringBefore('/')}/") }
            assertTrue(file.any())
            val bitmap = runBlocking { pictures.load(id, 4000, 4000) }!!
            assertEquals(id, place.width() to place.height(), bitmap.width to bitmap.height)
            assertTrue(id, Look.isSame(area.print, look(bitmap)))
        }
        // A small place gets a small picture.
        val area = SmallBook.book.pictures.getValue("rules/2/card-4")
        val small = runBlocking { pictures.load("rules/2/card-4", 60, 60) }!!
        assertTrue(small.width < PictureLoader.pixels(area, SmallBook.book.documents[0]).width() / 2 + 1)
        assertNotNull(pictures.recent("rules/2/card-4", 60, 60))
    }

    private fun look(picture: androidx.compose.ui.graphics.ImageBitmap): String {
        val pixels = IntArray(picture.width * picture.height)
        picture.readPixels(pixels)
        return Look.of(pixels, picture.width, picture.height)
    }

    @Test
    fun `after a restart the pictures are there without a network`() {
        start().get("core")
        server.close()
        networks.none()
        val pictures = start()
        assertEquals(coreIds, pictures.available.value)
        assertNotNull(runBlocking { pictures.load("guide/1/card-0", 200, 200) })
        assertFalse(pictures.status.value.order.isActive)
    }

    @Test
    fun `only what is missing is loaded`() {
        val pictures = start()
        pictures.get("core")
        server.requests.clear()
        pictures.get("core")
        assertEquals(emptyList<String>(), server.requests)
        pictures.get("core", "rampart")
        assertEquals(listOf("/files/other.pdf"), server.requests)
    }

    @Test
    fun `without the pictures of the community their site is never asked`() {
        val pictures = start()
        val order = pictures.get("core", withWeb = false)
        assertEquals(listOf("/files/rules.pdf", "/files/guide.pdf"), server.requests)
        assertEquals(coreIds - SmallBook.book.web.keys, pictures.available.value)
        assertEquals(0, pictures.missing(pictures.book.packs.first(), false, pictures.available.value, order).count)
        assertEquals(4, pictures.missing(pictures.book.packs.first(), true, pictures.available.value, order).count)
    }

    // ------------------------------------------------------------------------------------------ networks

    @Test
    fun `mobile data are only used when the user allows it`() {
        networks.mobile()
        val pictures = start()
        pictures.download(setOf("core"), true)
        waitFor { pictures.status.value.step is PictureStep.Waiting && pictures.status.value.step?.item == "rules" }
        Thread.sleep(100)
        assertEquals(emptyList<String>(), server.requests)
        assertEquals("free", keeper.calls.last())
        onlyFree.value = false
        pictures.finish()
        assertEquals(coreIds, pictures.available.value)
        assertTrue("any" in keeper.calls)
    }

    @Test
    fun `when the wifi goes away the download stops, and goes on where it was`() {
        val isHalf = CountDownLatch(1)
        server.special = { exchange -> halfThen(exchange, isHalf) }
        val pictures = start()
        pictures.download(setOf("rampart"), true)
        assertTrue(isHalf.await(10, TimeUnit.SECONDS))
        waitFor { (pictures.status.value.step as? PictureStep.Loading)?.let { it.loaded >= 300_000 } == true }
        networks.mobile()
        waitFor { pictures.status.value.step is PictureStep.Waiting }
        server.special = { false }
        assertEquals(1, server.requests.size)
        networks.wifi()
        assertEquals(emptyMap<String, PictureProblem>(), pictures.finish().problems)
        assertEquals(19, pictures.available.value.size)
        assertEquals(listOf("/files/other.pdf", "/files/other.pdf from 300000"), server.requests)
        assertEquals("waiting for a network is no failure", emptyList<Long>(), pauses.filter { it > 1000 })
    }

    /** Sends 300 000 bytes and then nothing more, until the other side hangs up. */
    private fun halfThen(exchange: Exchange, isHalf: CountDownLatch): Boolean {
        server.serve(exchange, upTo = 300_000)
        isHalf.countDown()
        Thread.sleep(1000)
        return true
    }

    // ------------------------------------------------------------------------------------------ failures

    @Test
    fun `a broken connection goes on at the same place`() {
        var tries = 0
        server.special = { exchange ->
            val isFirst = exchange.path.endsWith("rules.pdf") && tries++ == 0
            if (isFirst) server.serve(exchange, upTo = 400_000)
            isFirst
        }
        val pictures = start()
        assertEquals(emptyMap<String, PictureProblem>(), pictures.get("core").problems)
        assertEquals(coreIds, pictures.available.value)
        assertEquals(listOf("/files/rules.pdf", "/files/rules.pdf from 400000", "/files/guide.pdf"), server.requests.take(3))
    }

    @Test
    fun `a file that changed in the meantime is loaded from the start`() {
        var tries = 0
        server.special = { exchange ->
            val isFirst = tries++ == 0
            if (isFirst) {
                server.serve(exchange, upTo = 400_000)
                server.files[SmallBook.path("other")] = SmallBook.bytes("other", "second")
            }
            isFirst
        }
        val pictures = start()
        // The new edition looks the same, so its pictures are right.
        assertEquals(emptyMap<String, PictureProblem>(), pictures.get("rampart").problems)
        assertEquals(19, pictures.available.value.size)
    }

    @Test
    fun `a busy server is asked again after longer and longer pauses, then the user can try again`() {
        server.special = { exchange ->
            val isBusy = exchange.path.endsWith("guide.pdf")
            if (isBusy) {
                exchange.answer["Retry-After"] = "20"
                exchange.send(503)
            }
            isBusy
        }
        val pictures = start()
        val order = pictures.get("core")
        assertEquals(mapOf("guide" to PictureProblem.SERVER), order.problems)
        assertEquals(4, server.requests.count { it == "/files/guide.pdf" })
        assertEquals(listOf(20_000L, 20_000L, 30_000L), pauses.filter { it > 1000 })
        assertEquals("the rest is there", coreIds.filter { !it.startsWith("guide/") }.toSet(), pictures.available.value)
        // Only the failed document is loaded again.
        server.special = { false }
        server.requests.clear()
        assertEquals(emptyMap<String, PictureProblem>(), pictures.get("core").problems)
        assertEquals(listOf("/files/guide.pdf"), server.requests)
        assertEquals(coreIds, pictures.available.value)
    }

    @Test
    fun `a web page instead of a document counts as a busy server`() {
        server.special = { exchange ->
            // Who comes back with the ticket is let in.
            val isWaiting = exchange.header("Cookie") != "place=17"
            if (isWaiting) {
                exchange.answer["Content-Type"] = "text/html; charset=utf-8"
                exchange.answer["Set-Cookie"] = "place=17; Path=/; HttpOnly"
                exchange.send(200, "<html>You are in the waiting room.</html>".toByteArray())
            }
            isWaiting
        }
        val pictures = start()
        assertEquals(emptyMap<String, PictureProblem>(), pictures.get("rampart").problems)
        assertEquals(19, pictures.available.value.size)
        assertEquals(2, server.requests.size)
    }

    @Test
    fun `a missing document does not stop the others`() {
        server.files.remove(SmallBook.path("rules"))
        val pictures = start()
        assertEquals(mapOf("rules" to PictureProblem.GONE), pictures.get("core").problems)
        assertEquals(1, server.requests.count { it.endsWith("rules.pdf") })
        assertEquals(coreIds.filter { !it.startsWith("rules/") }.toSet(), pictures.available.value)
    }

    @Test
    fun `a file that is no document is refused`() {
        server.files[SmallBook.path("other")] = "Nothing to see here".toByteArray()
        val pictures = start()
        assertEquals(mapOf("other" to PictureProblem.BROKEN), pictures.get("rampart").problems)
        assertEquals(emptySet<String>(), pictures.available.value)
        assertTrue(folder.root.walk().none { it.name.endsWith(".pdf") })
    }

    @Test
    fun `redirects are followed only to encrypted addresses`() {
        val moved = "/moved/other.pdf"
        server.files[moved] = SmallBook.bytes("other")
        var target = "https://files.publisher.example$moved"
        server.special = { exchange ->
            val isOld = exchange.path == SmallBook.path("other")
            if (isOld) {
                exchange.answer["Location"] = target
                exchange.send(302)
            }
            isOld
        }
        val pictures = start()
        assertEquals(emptyMap<String, PictureProblem>(), pictures.get("rampart").problems)
        assertEquals(listOf(SmallBook.path("other"), moved), server.requests)
        target = "http://files.publisher.example$moved"
        server.requests.clear()
        assertEquals(mapOf("other" to PictureProblem.INSECURE), pictures.get("rampart", again = true).problems)
        assertEquals("the unsafe address is never asked", listOf(SmallBook.path("other")), server.requests)
    }

    @Test
    fun `without enough room nothing is loaded`() {
        space = 20_000_000
        val pictures = start()
        assertEquals(mapOf("rules" to PictureProblem.NO_SPACE), pictures.get("core").problems)
        assertEquals(emptyList<String>(), server.requests)
        space = Long.MAX_VALUE
        assertEquals(emptyMap<String, PictureProblem>(), pictures.get("core").problems)
        assertEquals(coreIds, pictures.available.value)
    }

    // ------------------------------------------------------------------------------------------ new editions

    @Test
    fun `a new edition with another layout is refused as a whole`() {
        server.files[SmallBook.path("other")] = SmallBook.bytes("other", "second")
        val document = SmallBook.book.document("other")!!
        val ids = SmallBook.book.of(document).values.flatten()
        // Every picture stands where another one was before.
        pages = { FakePages(SmallBook.book, document, prints = ids.zip(ids.drop(1) + ids.first()) { (id, _), (_, other) -> id to other.print }.toMap()) }
        val pictures = start()
        assertEquals(mapOf("other" to PictureProblem.CHANGED), pictures.get("rampart").problems)
        assertEquals(emptySet<String>(), pictures.available.value)
        pages = { FakePages(SmallBook.book, document, pages = 5) }
        assertEquals("another number of pages", mapOf("other" to PictureProblem.CHANGED), pictures.get("rampart").problems)
        pages = { FakePages(SmallBook.book, document, size = 612 to 792) }
        assertEquals("another size of the pages", mapOf("other" to PictureProblem.CHANGED), pictures.get("rampart").problems)
        assertEquals(emptySet<String>(), pictures.available.value)
        assertEquals(0L, runBlocking { pictures.size() })
    }

    @Test
    fun `a new edition with one other picture gives all pictures but this one`() {
        server.files[SmallBook.path("other")] = SmallBook.bytes("other", "second")
        val document = SmallBook.book.document("other")!!
        val changed = "other/2/card-3"
        pages = { FakePages(SmallBook.book, document, prints = mapOf(changed to "0".repeat(32) + "f".repeat(32))) }
        val pictures = start()
        val order = pictures.get("rampart")
        assertEquals(emptyMap<String, PictureProblem>(), order.problems)
        assertEquals(setOf(changed), order.refused)
        assertEquals(18, pictures.available.value.size)
        assertFalse(changed in pictures.available.value)
        // It counts as "cannot be had", so nobody is asked to load it again.
        assertEquals(0, pictures.missing(pictures.book.packs.first { it.id == "rampart" }, true, pictures.available.value, order).count)
        server.requests.clear()
        pictures.get("rampart")
        assertEquals(emptyList<String>(), server.requests)
        // Another crop map may know the new edition.
        assertEquals(emptySet<String>(), start(version = "2").status.value.order.refused)
    }

    @Test
    fun `a new edition that breaks in the middle leaves nothing behind`() {
        server.files[SmallBook.path("other")] = SmallBook.bytes("other", "second")
        drawing("other") { page -> if (page == 2) throw IOException("damaged") }
        val pictures = start()
        assertEquals(mapOf("other" to PictureProblem.BROKEN), pictures.get("rampart").problems)
        assertEquals(emptySet<String>(), pictures.available.value)
        assertEquals("nor after a restart", emptySet<String>(), start().available.value)
    }

    /** Something happens on the pages of one document. All others are drawn as usual. */
    private fun drawing(id: String, before: (page: Int) -> Unit) {
        pages = { file ->
            val usual = FakePages(SmallBook.book, SmallBook.documentOf(file))
            object : PageDrawer by usual {
                override fun draw(page: Int, scale: Float, left: Int, top: Int, into: Bitmap) {
                    if (file.name == "$id.pdf") before(page)
                    usual.draw(page, scale, left, top, into)
                }
            }
        }
    }

    @Test
    fun `pages that this device cannot draw are not shown as empty pictures`() {
        pages = { file -> object : PageDrawer by FakePages(SmallBook.book, SmallBook.documentOf(file)) {
            override fun draw(page: Int, scale: Float, left: Int, top: Int, into: Bitmap) = into.eraseColor(Color.WHITE)
        } }
        val pictures = start()
        assertEquals(mapOf("other" to PictureProblem.BROKEN), pictures.get("rampart").problems)
        assertEquals(emptySet<String>(), pictures.available.value)
    }

    @Test
    fun `a page without memory for it counts as one that cannot be drawn`() {
        pages = { file -> object : PageDrawer by FakePages(SmallBook.book, SmallBook.documentOf(file)) {
            override fun draw(page: Int, scale: Float, left: Int, top: Int, into: Bitmap) = throw OutOfMemoryError("test")
        } }
        val pictures = start()
        assertEquals(mapOf("other" to PictureProblem.BROKEN), pictures.get("rampart").problems)
        assertTrue(folder.root.walk().none { it.extension == "pdf" || it.extension == "tries" })
    }

    @Test
    fun `an error that nobody expects costs only the document in which it happens`() {
        drawing("rules") { throw UnsupportedOperationException("test") }
        val pictures = start()
        assertEquals(mapOf("rules" to PictureProblem.UNEXPECTED), pictures.get("core").problems)
        assertEquals(coreIds.filter { !it.startsWith("rules/") }.toSet(), pictures.available.value)
        assertTrue(folder.root.walk().none { it.extension == "pdf" || it.extension == "tries" })
    }

    @Test
    fun `a device that forbids the connection does not end the app`() {
        val pictures = start(networks = FakeNetworks { throw SecurityException("test") })
        val order = pictures.get("core")
        assertEquals(listOf("rules", "guide", "web-core").associateWith { PictureProblem.UNEXPECTED }, order.problems)
        assertFalse(order.isActive)
        assertEquals(emptySet<String>(), pictures.available.value)
    }

    @Test
    fun `a device that keeps its network to itself does not end the app at every start`() {
        val silent = object : Networks { override val way = flow<Way?> { throw SecurityException("test") } }
        val pictures = start(networks = silent)
        assertEquals(mapOf("rules" to PictureProblem.UNEXPECTED, "other" to PictureProblem.UNEXPECTED), pictures.get("core", "rampart").problems)
        assertEquals("release", keeper.calls.last())
        assertFalse(start(networks = silent).status.value.order.isActive)
        assertEquals(emptyList<String>(), server.requests)
        // The next try can be a better one.
        assertEquals(emptyMap<String, PictureProblem>(), start().get("core", "rampart").problems)
        assertEquals(coreIds.size + 19, start().available.value.size)
    }

    @Test
    fun `a document that brings the app down is not tried for ever`() {
        val isDrawing = CountDownLatch(1)
        pages = { file -> object : PageDrawer by FakePages(SmallBook.book, SmallBook.documentOf(file)) {
            override fun draw(page: Int, scale: Float, left: Int, top: Int, into: Bitmap) {
                isDrawing.countDown()
                Thread.sleep(300)
            }
        } }
        val before = start()
        before.download(setOf("rampart"), true)
        assertTrue(isDrawing.await(10, TimeUnit.SECONDS))
        val tries = folder.root.walk().single { it.extension == "tries" }
        assertEquals(1L, tries.length())
        // What the folder looks like when the app was ended three times at this place.
        val rest = folder.root.walk().filter { it.isFile }.associateWith { it.readBytes() }
        scopes.last().cancel()
        waitFor { !tries.exists() }
        rest.forEach { (file, bytes) -> file.writeBytes(bytes) }
        tries.writeText("III")
        pages = { FakePages(SmallBook.book, SmallBook.documentOf(it)) }
        val after = start()
        assertEquals(mapOf("other" to PictureProblem.BROKEN), after.finish().problems)
        assertTrue(folder.root.walk().none { it.extension == "pdf" || it.extension == "tries" })
        // The user can still ask for it again.
        assertEquals(emptyMap<String, PictureProblem>(), after.get("rampart").problems)
        assertEquals(19, after.available.value.size)
    }

    @Test
    fun `a changed picture of the community is left out`() {
        server.files["/assets/pack-2.webp"] = webp(Bitmap.createBitmap(80, 112, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.BLACK) })
        val pictures = start()
        val order = pictures.get("core")
        assertEquals(setOf("fans/pack-2.webp"), order.refused)
        assertEquals(coreIds - "fans/pack-2.webp", pictures.available.value)
    }

    @Suppress("DEPRECATION")
    private fun webp(bitmap: Bitmap): ByteArray = ByteArrayOutputStream().also { bitmap.compress(Bitmap.CompressFormat.WEBP, 80, it) }.toByteArray()

    @Test
    fun `a picture of the community that would fill the memory is left out`() {
        val usual = BitmapFactory.decodeByteArray(SmallBook.webFile, 0, SmallBook.webFile.size)
        server.files["/assets/pack-2.webp"] = webp(Bitmap.createScaledBitmap(usual, 800, 1120, true))
        server.files["/assets/pack-3.webp"] = webp(Bitmap.createScaledBitmap(usual, 2800, 3920, true))
        val pictures = start()
        val order = pictures.get("core")
        assertEquals("a better picture is welcome, a huge one is not", setOf("fans/pack-3.webp"), order.refused)
        assertEquals(coreIds - "fans/pack-3.webp", pictures.available.value)
    }

    // ------------------------------------------------------------------------------------------ stop, restart, delete

    @Test
    fun `a stopped download can be continued`() {
        val isHalf = CountDownLatch(1)
        server.special = { exchange -> exchange.path.endsWith("guide.pdf") && halfThen(exchange, isHalf) }
        val pictures = start()
        pictures.download(setOf("core"), true)
        assertTrue(isHalf.await(10, TimeUnit.SECONDS))
        waitFor { (pictures.status.value.step as? PictureStep.Loading)?.let { it.item == "guide" && it.loaded >= 300_000 } == true }
        pictures.stop()
        waitFor { !pictures.status.value.order.isActive && pictures.status.value.step == null }
        assertEquals("release", keeper.calls.last())
        assertEquals("the first document is done", 19, pictures.available.value.size)
        assertTrue(runBlocking { pictures.size() } > 300_000)
        server.special = { false }
        server.requests.clear()
        pictures.get("core")
        assertEquals("/files/guide.pdf from 300000", server.requests.first())
        assertEquals(coreIds, pictures.available.value)
    }

    @Test
    fun `a download goes on when the process was ended`() {
        val isHalf = CountDownLatch(1)
        server.special = { exchange -> exchange.path.endsWith("guide.pdf") && halfThen(exchange, isHalf) }
        val before = start()
        before.download(setOf("core"), true)
        assertTrue(isHalf.await(10, TimeUnit.SECONDS))
        waitFor { (before.status.value.step as? PictureStep.Loading)?.let { it.item == "guide" && it.loaded >= 300_000 } == true }
        // The system ends the process without a word.
        scopes.last().cancel()
        server.special = { false }
        server.requests.clear()
        val after = start()
        assertTrue(after.status.value.order.isActive)
        assertEquals(emptyMap<String, PictureProblem>(), after.finish().problems)
        assertEquals(coreIds, after.available.value)
        assertEquals("/files/guide.pdf from 300000", server.requests.first())
        assertTrue(server.requests.none { it.contains("rules.pdf") })
    }

    @Test
    fun `deleted pictures leave nothing behind and can be loaded again`() {
        val pictures = start()
        pictures.get("core", "rampart")
        val both = runBlocking { pictures.size() }
        pictures.delete(setOf("core"))
        waitFor { pictures.available.value.size == 19 }
        waitFor { pictures.status.value.order.packs == setOf("rampart") }
        assertTrue(runBlocking { pictures.size() } in 1 until both)
        assertNull(pictures.recent("rules/1/card-0", 60, 60))
        pictures.delete(setOf("rampart"))
        waitFor { pictures.available.value.isEmpty() }
        waitFor { pictures.status.value.order.packs.isEmpty() }
        assertEquals(0L, runBlocking { pictures.size() })
        server.requests.clear()
        pictures.get("rampart")
        assertEquals(19, pictures.available.value.size)
        assertEquals(listOf("/files/other.pdf"), server.requests)
        pictures.get("rampart", again = true)
        assertEquals(2, server.requests.size)
    }

    @Test
    fun `a damaged picture is noticed and loaded again`() {
        val pictures = start()
        pictures.get("rampart")
        val file = folder.root.walk().first { it.extension == "jpg" }
        file.writeBytes(file.readBytes().copyOf((file.length() / 2).toInt()))
        val restarted = start()
        val broken = restarted.available.value.filter { runBlocking { restarted.load(it, 100, 100) } == null }
        assertEquals(1, broken.size)
        waitFor { broken.single() !in restarted.available.value }
        assertFalse(file.exists())
        server.requests.clear()
        restarted.get("rampart")
        assertEquals(listOf("/files/other.pdf"), server.requests)
        assertEquals(19, restarted.available.value.size)
    }

    @Test
    fun `a picture that is deleted while it is read is simply not there`() {
        val pictures = start()
        pictures.get("rampart")
        // A folder exists too, but it cannot be opened: just like a file that goes away in this very moment.
        val file = folder.root.walk().first { it.extension == "jpg" }
        assertTrue(file.delete() && file.mkdir())
        val gone = pictures.available.value.filter { runBlocking { pictures.load(it, 100, 100) } == null }
        assertEquals(1, gone.size)
        waitFor { gone.single() !in pictures.available.value }
        assertEquals(18, pictures.available.value.size)
    }

    @Test
    fun `pictures of an old crop map are not used any more`() {
        start().get("rampart")
        val moved = SmallBook.book.copy(pictures = SmallBook.book.pictures.mapValues { (id, area) -> if (id == "other/1/card-0") area.copy(at = listOf(600, 600, 3000, 3000)) else area })
        val pictures = start(moved)
        assertEquals("only the moved picture is missing", 18, pictures.available.value.size)
        assertFalse("other/1/card-0" in pictures.available.value)
        assertEquals(18, folder.root.walk().count { it.extension == "jpg" })
        // A new format of the crop map makes all of them old.
        assertEquals(emptySet<String>(), start(SmallBook.book.copy(format = 2)).available.value)
        assertEquals(0, folder.root.walk().count { it.extension == "jpg" })
    }

    @Test
    fun `an unreadable order counts as none`() {
        start().get("rampart")
        File(folder.root, "order.json").writeText("{ this is no order")
        val pictures = start()
        assertEquals(PictureOrder(version = "1"), pictures.status.value.order)
        assertEquals("the pictures are still there", 19, pictures.available.value.size)
    }

    @Test
    fun `the question about the pictures comes only once`() {
        val pictures = start()
        runBlocking { pictures.dismiss().join() }
        assertTrue(pictures.status.value.order.wasAsked)
        assertTrue(start().status.value.order.wasAsked)
        assertEquals(emptyList<String>(), server.requests)
    }
}
