// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide

import android.os.Looper
import android.view.ViewGroup
import androidx.activity.compose.setContent
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getAllSemanticsNodes
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import androidx.test.core.app.ApplicationProvider
import cz.homm3guide.data.Backup
import cz.homm3guide.ui.GuideApp
import cz.homm3guide.ui.nav.Route
import java.time.Duration
import java.util.concurrent.CopyOnWriteArrayList
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.android.controller.ActivityController
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The test rule of Compose lays out every page before anything else happens. A device does not promise that: when a frame is not
 * drawn, for example because the display goes off, the effects of a new page run before its parts exist. No page may crash then.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = AppTest.ENGLISH)
class WithoutDrawingTest {

    private val guide get() = ApplicationProvider.getApplicationContext<GuideApplication>().guide
    private val errors = CopyOnWriteArrayList<Throwable>()
    private val handler = Thread.getDefaultUncaughtExceptionHandler()
    private lateinit var activity: ActivityController<MainActivity>

    @Before
    fun start() {
        Thread.setDefaultUncaughtExceptionHandler { _, error -> errors += error }
        activity = Robolectric.buildActivity(MainActivity::class.java).setup()
    }

    @After
    fun close() {
        activity.close()
        guide.close()
        Thread.setDefaultUncaughtExceptionHandler(handler)
    }

    @Test
    fun `every kind of page opens although its effects run first`() {
        waitFor(TITLE)
        // With the stored game, so that the pages of a game have something to show.
        val file = checkNotNull(javaClass.getResource("/backup-0.8.0.json")).readText()
        runBlocking { guide.backup.restore(checkNotNull(Backup.parse(file))) }
        lateinit var pages: NavHostController
        activity.get().setContent {
            pages = rememberNavController()
            GuideApp(guide, pages)
        }
        waitFor("Friday")
        for (route in everyRoute(guide.content).distinctBy { it::class }) {
            pages.navigate(route) { popUpTo(Route.Play) }
            turn(route)
            assertTrue("$route is empty", texts().isNotEmpty())
        }
    }

    /** Lets everything run that waits, and only then lays out the page. */
    @OptIn(ExperimentalComposeUiApi::class)
    private fun turn(place: Any) {
        repeat(2) {
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))
            assertEquals("$place", emptyList<Throwable>(), errors)
            root().measureAndLayoutForTest()
        }
    }

    private fun waitFor(text: String) {
        val end = System.currentTimeMillis() + 15_000
        while (texts().none { text in it }) {
            assertTrue("$text is missing: ${texts()}", System.currentTimeMillis() < end)
            turn(text)
            Thread.sleep(5)
        }
    }

    private fun root(): ViewRootForTest {
        val content = activity.get().findViewById<ViewGroup>(android.R.id.content).getChildAt(0) as ViewGroup
        return content.getChildAt(0) as ViewRootForTest
    }

    private fun texts(): List<String> = root().semanticsOwner.getAllSemanticsNodes(mergingEnabled = true)
        .flatMap { it.config.getOrElse(SemanticsProperties.Text) { emptyList() } }.map { it.text }

    private companion object {
        const val TITLE = "Which boxes do you own?"
    }
}
