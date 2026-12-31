// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide

import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import cz.homm3guide.content.PictureDocument
import cz.homm3guide.pictures.PictureApp
import cz.homm3guide.pictures.PictureProblem
import cz.homm3guide.pictures.PictureStep
import cz.homm3guide.ui.nav.Tab
import java.util.concurrent.CountDownLatch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.robolectric.annotation.Config

/** The download of the pictures as the user sees it. No test asks a real server. */
@Config(application = PictureApp::class)
class PictureScreensTest : AppTest() {
    private val app: PictureApp get() = ApplicationProvider.getApplicationContext()
    private val pictures get() = guide.pictures
    private val order get() = pictures.status.value.order

    /** The documents of these packs. */
    private fun documents(vararg packs: String): List<PictureDocument> = pictures.book.packs.filter { it.id in packs }.flatMap { it.documents }

    private fun ids(vararg packs: String): Set<String> =
        documents(*packs).flatMap { pictures.book.of(it).values.flatten().map { (id, _) -> id } }.toSet() + pictures.book.packs.filter { it.id in packs }.flatMap { it.web.keys }

    private fun finish() = waitFor { order.wasAsked && !order.isActive && pictures.status.value.step == null }

    /** Starts a download and waits until it is over. The order is written a moment after the tap, so an old one must not count. */
    private fun load(start: () -> Unit = ::pressDownload) {
        val before = order
        start()
        waitFor { order !== before }
        finish()
    }

    private fun openPage() {
        open(Tab.MORE)
        tap("Obrázky hry")
    }

    /** The button at the bottom of the page. It names the size. */
    private fun pressDownload() {
        compose.onNode(hasText("Stáhnout (", substring = true)).performClick()
        compose.waitForIdle()
    }

    @Test
    fun `the first screen asks for the pictures as soon as it knows the boxes`() {
        assertEquals(0, count("Chcete vidět i obrázky hry?"))
        tap("Jen základní hra")
        waitFor { count("Chcete vidět i obrázky hry?") > 0 }
        picture("pictures-card")
        assertEquals("nothing without a tap", emptyList<String>(), app.publisher.requests)
        load { tap("Stáhnout (") }
        assertEquals(ids("core", "intro", "trays"), pictures.available.value)
        assertEquals(emptyMap<String, PictureProblem>(), order.problems)
        waitFor { count("Chcete vidět i obrázky hry?") == 0 && count("Stahují se obrázky") == 0 }
        // Android never puts this folder into a backup.
        val files = app.dataDir.walk().filter { it.extension == "jpg" || it.extension == "webp" }.toList()
        assertEquals(pictures.available.value.size, files.size)
        assertTrue(files.all { it.startsWith(app.noBackupFilesDir) })
        openPage()
        picture("pictures-page-done")
        find("${files.size} obrázků, zabírají").assertExists()
    }

    @Test
    fun `whoever wants no pictures is asked only once`() {
        tap("Obě kampaně")
        waitFor { count("Chcete vidět i obrázky hry?") > 0 }
        tap("Teď ne")
        waitFor { order.wasAsked && count("Chcete vidět i obrázky hry?") == 0 }
        assertEquals(emptyList<String>(), app.publisher.requests)
        open(Tab.MORE)
        find("Zatím nestaženo").assertExists()
    }

    @Test
    fun `who knows the app already is asked after the update`() {
        guide.launch { settings.update { it.copy(owned = setOf("core", "rampart"), welcomeDone = true) } }
        waitFor { count("Chcete vidět i obrázky hry?") > 0 }
        tap("Vybrat, co stáhnout")
        picture("pictures-page")
        for (name in listOf("Úvodní scénář", "Tácy na figurky", "Základní hra", "Rampart")) find(name).assertExists()
        // The own products are chosen, the others are not.
        compose.onAllNodes(hasText("Rampart", substring = true) and isToggleable()).onFirst().performClick()
        compose.waitForIdle()
        if (pictures.book.sites.isNotEmpty()) {
            find("Obrázky z fanouškovské wiki")
            press("Obrázky z fanouškovské wiki")
            waitFor { !guide.data.value!!.settings.picturesFromWeb }
        }
        load()
        assertEquals("the site of the fans is not asked", ids("core", "intro", "trays").filter { it in pictures.book.pictures }.toSet(), pictures.available.value)
    }

    @Test
    fun `without wifi the download waits until the user allows another network`() {
        app.networks.mobile()
        openPage()
        pressDownload()
        waitFor { pictures.status.value.step?.item != null }
        find("Čeká se na Wi-Fi bez omezení dat.").assertExists()
        picture("pictures-waiting")
        assertEquals(emptyList<String>(), app.publisher.requests)
        open(Tab.PLAY)
        find("Čeká se na Wi-Fi bez omezení dat.").assertExists()
        open(Tab.MORE)
        tap("Stahovat i přes jiné sítě")
        finish()
        assertFalse(guide.data.value!!.settings.picturesOnlyOnWifi)
        assertEquals(ids("core", "intro", "trays"), pictures.available.value)
    }

    @Test
    fun `a download can be stopped and goes on later`() {
        val isLoading = CountDownLatch(1)
        app.publisher.special = { exchange ->
            val isStuck = exchange.path == PictureApp.path(documents("intro").single())
            if (isStuck) {
                app.publisher.serve(exchange, upTo = 9000)
                isLoading.countDown()
                Thread.sleep(500)
            }
            isStuck
        }
        openPage()
        pressDownload()
        // Never block this thread: it is the main one, and the order needs it.
        waitFor { isLoading.count == 0L }
        waitFor { (pictures.status.value.step as? PictureStep.Loading)?.let { it.item == "intro-scenario" && it.loaded > 0 } == true }
        find("Stahuje se: Úvodní scénář").assertExists()
        picture("pictures-running")
        tap("Zastavit")
        waitFor { !order.isActive }
        assertEquals(ids("core").filter { it in pictures.book.pictures }.toSet(), pictures.available.value)
        app.publisher.special = { false }
        app.publisher.requests.clear()
        load()
        assertTrue(app.publisher.requests.first(), app.publisher.requests.first().endsWith(" from 9000"))
        assertEquals(ids("core", "intro", "trays"), pictures.available.value)
    }

    @Test
    fun `problems are told in words, and only the missing part is tried again`() {
        val guideBook = documents("core").first { it.id == "cg-core" }
        val trays = documents("trays").first()
        val file = app.publisher.files.remove(PictureApp.path(guideBook))!!
        app.publisher.special = { exchange -> (exchange.path == PictureApp.path(trays)).also { if (it) exchange.send(503) } }
        openPage()
        load()
        assertEquals(mapOf("cg-core" to PictureProblem.GONE, trays.id to PictureProblem.SERVER), order.problems)
        find("Něco se nepodařilo stáhnout").assertExists()
        find("na této adrese už nic není.").assertExists()
        find("server je vytížený nebo nefunguje.").assertExists()
        picture("pictures-trouble")
        open(Tab.PLAY)
        find("Něco se nepodařilo stáhnout").assertExists()
        app.publisher.files[PictureApp.path(guideBook)] = file
        app.publisher.special = { false }
        app.publisher.requests.clear()
        load { tap("Zkusit znovu") }
        assertEquals(listOf(PictureApp.path(guideBook), PictureApp.path(trays)), app.publisher.requests)
        assertEquals(ids("core", "intro", "trays"), pictures.available.value)
    }

    @Test
    fun `pictures can be deleted for one product or all together`() {
        openPage()
        load()
        find("Tácy na figurky")
        compose.onNode(hasContentDescription("Smazat obrázky: Tácy na figurky")).performClick()
        compose.waitForIdle()
        picture("pictures-delete")
        press("Smazat")
        waitFor { pictures.available.value == ids("core", "intro") }
        tap("Stáhnout znovu")
        load { press("Stáhnout znovu") }
        assertEquals(2, app.publisher.requests.count { it == PictureApp.path(documents("intro").single()) })
        assertEquals(ids("core", "intro"), pictures.available.value)
        tap("Smazat obrázky")
        press("Smazat")
        waitFor { pictures.available.value.isEmpty() }
        waitFor { order.packs.isEmpty() }
        waitFor { count("Stáhnout (", substring = true) > 0 }
        assertEquals(0, app.dataDir.walk().count { it.extension == "jpg" || it.extension == "webp" })
    }

    @Test
    @Config(qualifiers = ENGLISH)
    fun `the page in English`() {
        open(Tab.MORE)
        tap("Pictures of the game")
        picture("pictures-page-english")
        find("Download over Wi-Fi only").assertExists()
        find("Where the pictures come from").assertExists()
        for (site in pictures.book.sites) find(site.note.en).assertExists()
        picture("pictures-page-english-end")
    }
}
