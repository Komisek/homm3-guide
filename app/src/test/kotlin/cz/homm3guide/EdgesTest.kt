// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide

import android.view.View
import androidx.activity.compose.setContent
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsCompat.Type
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import cz.homm3guide.data.Backup
import cz.homm3guide.data.TextSize
import cz.homm3guide.ui.GuideApp
import cz.homm3guide.ui.nav.Route
import cz.homm3guide.ui.nav.Tab
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * The app draws up to the edges of the screen. No text may lie under a camera or under the bars and buttons of the system there, and a
 * low window has to hold the tabs and a readable part of each page.
 */
class EdgesTest : AppTest() {

    @Test
    @Config(qualifiers = "en-rUS-w891dp-h411dp-land-xhdpi")
    fun `a phone in landscape with a camera on the left and buttons on the right`() =
        nothingIsCovered(camera = Insets.of(dp(48), 0, 0, 0), bars = Insets.of(0, dp(24), dp(48), 0))

    @Test
    @Config(qualifiers = "en-rUS-w891dp-h411dp-land-xhdpi")
    fun `a phone in landscape the other way round`() =
        nothingIsCovered(camera = Insets.of(0, 0, dp(48), 0), bars = Insets.of(dp(48), dp(24), 0, 0))

    @Test
    @Config(qualifiers = "en-rUS-w1280dp-h800dp-land-xhdpi")
    fun `a tablet with buttons at the bottom`() = nothingIsCovered(camera = Insets.NONE, bars = Insets.of(0, dp(24), 0, dp(48)))

    @Test
    fun `a phone upright with buttons at the bottom`() = nothingIsCovered(camera = Insets.of(0, dp(36), 0, 0), bars = Insets.of(0, dp(36), 0, dp(48)))

    @Test
    @Config(qualifiers = "cs-rCZ-w640dp-h360dp-land-xhdpi")
    fun `all tabs of a small phone in landscape fit with the largest letters`() {
        RuntimeEnvironment.setFontScale(2f)
        runBlocking { guide.settings.update { it.copy(textSize = TextSize.LARGEST) } }
        compose.activityRule.scenario.recreate()
        waitForStart()
        val bars = Insets.of(0, dp(24), 0, dp(24))
        report(WindowInsetsCompat.Builder().setInsets(Type.statusBars(), Insets.of(0, bars.top, 0, 0)).setInsets(Type.navigationBars(), Insets.of(0, 0, 0, bars.bottom)).build())
        picture("edges-tabs")
        val height = compose.activity.window.decorView.height
        for (tab in Tab.entries) {
            val place = compose.onNodeWithTag("tab-${tab.name}").fetchSemanticsNode().boundsInWindow
            assertTrue("$tab at $place", place.height >= dp(48) && place.top >= bars.top && place.bottom <= height - bars.bottom)
        }
    }

    @Test
    @Config(qualifiers = "cs-rCZ-w640dp-h312dp-land-xhdpi")
    fun `every kind of page leaves room for its list in a low window with the largest letters`() {
        RuntimeEnvironment.setFontScale(2f)
        val saved = checkNotNull(Backup.parse(checkNotNull(javaClass.getResource("/backup-0.8.0.json")).readText()))
        runBlocking { guide.backup.restore(saved.copy(settings = saved.settings?.copy(textSize = TextSize.LARGEST))) }
        lateinit var pages: NavHostController
        compose.runOnUiThread {
            compose.activity.setContent {
                pages = rememberNavController()
                GuideApp(guide, pages)
            }
        }
        compose.waitForIdle()
        val rooms = everyRoute(guide.content).distinctBy { it::class }.associateWith { route ->
            compose.runOnUiThread { pages.navigate(route) { popUpTo(Route.Play) } }
            compose.waitForIdle()
            compose.onNodeWithTag("list").fetchSemanticsNode().boundsInRoot.height
        }
        assertEquals("", rooms.filterValues { it < dp(64) }.entries.joinToString("\n"))
    }

    @Test
    @Config(qualifiers = "cs-rCZ-w640dp-h312dp-land-xhdpi")
    fun `sheets and questions can be used in a low window`() = useSheets()

    @Test
    @Config(qualifiers = "cs-rCZ-w640dp-h312dp-land-xhdpi")
    fun `sheets and questions can be used in a low window with the largest letters`() {
        RuntimeEnvironment.setFontScale(2f)
        runBlocking { guide.settings.update { it.copy(textSize = TextSize.LARGEST) } }
        compose.activityRule.scenario.recreate()
        waitForStart()
        useSheets()
    }

    private fun useSheets() {
        // Where a rule says so: the button that opens the document is the last thing in the sheet.
        open(Tab.RULES)
        tap("Souboj")
        tap("Ochromení")
        tap("Pravidla s. 30")
        compose.onNodeWithText("Otevřít oficiální PDF").performScrollTo().assertIsDisplayed().performClick()
        assertTrue(openedLink().endsWith("#page=30"))
        back()

        open(Tab.PLAY)
        tap("Připravit hru")
        tap("Volná hra bez scénáře")
        pick("Brave New World")
        find("Brave New World").assertIsDisplayed()

        open(Tab.MORE)
        tap("Nastavení")
        tap("Smazat všechna data")
        picture("edges-question-${compose.activity.resources.configuration.fontScale}")
        compose.onNodeWithText("Smaže se nastavení, rozehran", substring = true).performScrollTo().assertIsDisplayed()
        press("Smazat")
        // The test must not end while the app is still at it.
        waitFor { count("Všechna data jsou smazaná") > 0 }
    }

    private fun dp(value: Int) = (value * compose.density.density).toInt()

    private fun nothingIsCovered(camera: Insets, bars: Insets) {
        val insets = WindowInsetsCompat.Builder().setInsets(Type.displayCutout(), camera)
            .setInsets(Type.statusBars(), Insets.of(0, bars.top, 0, 0)).setInsets(Type.navigationBars(), Insets.of(bars.left, 0, bars.right, bars.bottom)).build()
        report(insets)
        val window = compose.activity.window.decorView
        val free = with(Insets.max(camera, bars)) {
            Rect(left.toFloat(), top.toFloat(), (window.width - right).toFloat(), (window.height - bottom).toFloat())
        }
        val problems = mutableListOf<String>()
        for (tab in Tab.entries) {
            open(tab)
            problems += covered(tab, free)
            // The end of the list has to come out from under the bars too.
            val list = compose.onAllNodes(hasScrollToNodeAction() and hasTestTag("list")).onFirst()
            list.performScrollToIndex(list.fetchSemanticsNode().config[SemanticsProperties.CollectionInfo].rowCount.let { if (it > 0) it - 1 else 0 })
            compose.waitForIdle()
            problems += covered(tab, free)
        }
        assertTrue("the insets have arrived", free.left + free.top > 0)
        picture("edges-${free.left.toInt()}-${free.bottom.toInt()}")
        assertEquals("", problems.distinct().joinToString("\n"))
    }

    /** Tells the app what a device would report about its edges. */
    private fun report(insets: WindowInsetsCompat) {
        val content = compose.activity.findViewById<View>(android.R.id.content)
        compose.runOnUiThread {
            ViewCompat.setOnApplyWindowInsetsListener(content) { _, _ -> insets }
            content.requestApplyInsets()
        }
        compose.waitForIdle()
    }

    /** Texts that are partly outside of the free part of the window. */
    private fun covered(tab: Tab, free: Rect): List<String> =
        compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true).fetchSemanticsNodes().mapNotNull { node ->
            val place = node.boundsInWindow
            val text = node.config[SemanticsProperties.Text].joinToString().take(40)
            val isInside = place.isEmpty || place.left >= free.left && place.top >= free.top && place.right <= free.right && place.bottom <= free.bottom
            if (isInside) null else "$tab: '$text' at $place, free is $free"
        }
}
