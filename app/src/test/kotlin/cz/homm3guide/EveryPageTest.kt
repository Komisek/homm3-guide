// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide

import androidx.activity.compose.setContent
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.text.TextLayoutResult
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import cz.homm3guide.content.ContentRepository
import cz.homm3guide.data.LegalText
import cz.homm3guide.data.TextSize
import cz.homm3guide.pictures.PicturesOnDevice
import cz.homm3guide.ui.GuideApp
import cz.homm3guide.ui.nav.Route
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * Opens every page of the app, more than 1200, with large letters and reads it. The window is so high that nothing has to be
 * scrolled. [mayCutTitles] is for looks in which so little fits into a line that a long title cannot be read to the end.
 */
abstract class EveryPageTest(private val size: TextSize = TextSize.LARGEST, private val fontScale: Float = 1f, private val mayCutTitles: Boolean = false) : AppTest() {

    @Test
    fun `every page opens, has only finished texts and shows them whole`() {
        RuntimeEnvironment.setFontScale(fontScale)
        runBlocking { guide.settings.update { it.copy(textSize = size) } }
        lateinit var controller: NavHostController
        compose.runOnUiThread {
            compose.activity.setContent {
                controller = rememberNavController()
                GuideApp(guide, controller)
            }
        }
        compose.waitForIdle()
        val problems = mutableSetOf<String>()
        for (route in everyRoute(guide.content)) {
            compose.runOnUiThread { controller.navigate(route) { popUpTo(Route.Play) } }
            compose.waitForIdle()
            val texts = compose.onAllNodes(hasTestTag("list")).fetchSemanticsNodes().flatMap(::read)
            if (texts.isEmpty()) problems += "$route is empty"
            // The licences and the names of the libraries may look like anything.
            if (route !is Route.Licence) texts.filter { !ADDRESS.containsMatchIn(it) && UNFINISHED.containsMatchIn(it) }.mapTo(problems) { "$route: unfinished: $it" }
            if (route != Route.Libraries) compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().flatMap(::cutTexts).mapTo(problems) { "$route: $it" }
            compose.onAllNodes(isRoot()).fetchSemanticsNodes().flatMap(::namelessButtons).mapTo(problems) { "$route: $it" }
        }
        assertEquals("", problems.joinToString("\n"))
    }

    private fun read(node: SemanticsNode): List<String> = with(node.config) {
        getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } +
            listOfNotNull(getOrNull(SemanticsProperties.EditableText)?.text) +
            getOrNull(SemanticsProperties.ContentDescription).orEmpty() +
            node.children.flatMap(::read)
    }

    /** Whatever can be tapped needs words for a screen reader. Links inside a text are offered by the text itself. */
    @OptIn(ExperimentalComposeUiApi::class)
    private fun namelessButtons(node: SemanticsNode): List<String> {
        val isButton = SemanticsActions.OnClick in node.config && SemanticsProperties.InvisibleToUser !in node.config
        val name = with(node.config) { getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } + getOrNull(SemanticsProperties.ContentDescription).orEmpty() }
        val isNameless = isButton && name.all { it.isBlank() } && SemanticsActions.SetText !in node.config
        return listOfNotNull("button without a name at ${node.boundsInRoot}".takeIf { isNameless }) + node.children.flatMap(::namelessButtons)
    }

    private fun cutTexts(node: SemanticsNode): List<String> {
        val layouts = mutableListOf<TextLayoutResult>()
        node.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(layouts)
        val isTitle = SemanticsProperties.Heading in node.config
        return layouts.mapNotNull { defect(it, isTitle) } + node.children.flatMap(::cutTexts)
    }

    private fun defect(layout: TextLayoutResult, isTitle: Boolean): String? {
        val text = layout.layoutInput.text.text
        val lines = 0 until layout.lineCount
        val broken = lines.map(layout::getLineEnd).firstOrNull { it in 1..<text.length && text[it - 1].isLetter() && text[it].isLetter() }
        return when {
            layout.didOverflowHeight || lines.any(layout::isLineEllipsized) -> "cut: $text".takeUnless { isTitle && mayCutTitles }
            lines.any { layout.getLineRight(it) - layout.getLineLeft(it) > layout.size.width + 1 } -> "too wide: $text"
            broken != null && !ADDRESS.containsMatchIn(text) -> "broken word: ${text.substring(0, broken)}|${text.substring(broken)}"
            else -> null
        }
    }

    private companion object {
        val ADDRESS = Regex("""://|^www\.|\w\.com/""")

        /** Missing values, places for values that were not filled in, marks of the source format, ids of the content. */
        val UNFINISHED = Regex("""\bnull\b|%\d?\$?[ds]|\{\w+\}|\*\*|\[\[|\]\]|`|\b\w+_\w+|\b[a-z]+/[a-z]+-""")
    }
}

@Config(sdk = [35], qualifiers = "cs-rCZ-w411dp-h16000dp-hdpi")
class CzechPagesTest : EveryPageTest()

@Config(sdk = [35], qualifiers = "en-rUS-w411dp-h16000dp-hdpi")
class EnglishPagesTest : EveryPageTest()

@Config(sdk = [35], qualifiers = "cs-rCZ-w320dp-h16000dp-hdpi")
class SmallScreenPagesTest : EveryPageTest(mayCutTitles = true)

/** Twice the usual text size, the most that Android offers. */
@Config(sdk = [35], qualifiers = "en-rUS-w411dp-h20000dp-hdpi")
class DoubleTextPagesTest : EveryPageTest(size = TextSize.NORMAL, fontScale = 2f, mayCutTitles = true)

/** With all pictures on the device, as after a complete download. */
@Config(sdk = [35], qualifiers = "cs-rCZ-w411dp-h16000dp-hdpi")
class PagesWithPicturesTest : EveryPageTest() {
    @get:Rule(order = -5)
    val pictures = PicturesOnDevice()
}

/** All places of the app with the ids of the content. [ContentNamesTest] checks that no kind of page is missing here. */
fun everyRoute(content: ContentRepository): List<Route> = with(content) {
    buildList {
        addAll(listOf(Route.Play, Route.Rules, Route.Scenarios, Route.Boxes, Route.More))
        articles.groups.mapTo(this) { Route.Group(it.id) }
        articles.articles.mapTo(this) { Route.Article(it.id) }
        add(Route.Rulings)
        rulings.mapTo(this) { Route.Ruling(it.id) }
        add(Route.Faq)
        faq.mapTo(this) { Route.FaqEntry(it.id) }
        addAll(listOf(Route.Glossary(), Route.Glossary(glossary.terms.last().id)))
        addAll(listOf(Route.Symbols(), Route.Symbols(symbols.last().id)))
        add(Route.Units)
        units.mapTo(this) { Route.UnitCard(it.id) }
        add(Route.Heroes)
        heroes.mapTo(this) { Route.Hero(it.id) }
        add(Route.Towns)
        towns.mapTo(this) { Route.Town(it.faction) }
        add(Route.Locations)
        locations.mapTo(this) { Route.Location(it.id) }
        addAll(listOf(Route.Tiles(), Route.Tiles(tiles.last().id)))
        add(Route.Search())

        scenarioHeads.mapTo(this) { Route.Scenario(it.id) }
        add(Route.Campaigns)
        scenarioHeads.mapNotNull { it.campaign?.id }.distinct().mapTo(this) { Route.Campaign(it) }
        addAll(listOf(Route.Battlefield, Route.Tournament, Route.Tutorial))

        // Without a game these only say how to start one; PlayScreensTest and CombatScreensTest play.
        addAll(listOf(Route.Setup, Route.Game, Route.Combat, Route.Guards, Route.Trade, Route.Score, Route.PutAway))
        add(Route.NewGame())
        scenarioHeads.mapTo(this) { Route.NewGame(it.id) }

        storage.boxes.mapTo(this) { Route.Box(it.id) }
        storage.boxes.flatMap { it.units }.mapTo(this) { Route.Place(it.id) }
        storage.kinds.mapTo(this) { Route.Component(it.id) }
        trays.flatMapTo(this) { listOf(Route.Tray(it.id), Route.Tray(it.id, it.cavities.last().code)) }
        addAll(listOf(Route.FindComponent, Route.Catalogue))
        components.products.flatMap { it.sections }.mapTo(this) { Route.CatalogueSection(it.id) }
        addAll(listOf(Route.Gaps, Route.Profile))

        addAll(listOf(Route.Settings, Route.Pictures, Route.Products, Route.Sources, Route.About, Route.Libraries))
        LegalText.entries.mapTo(this) { Route.Licence(it.name) }
    }
}
