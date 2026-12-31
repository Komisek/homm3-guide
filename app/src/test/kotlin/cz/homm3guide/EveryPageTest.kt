// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide

import androidx.activity.compose.setContent
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.performClick
import androidx.compose.ui.text.TextLayoutResult
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import cz.homm3guide.SampleGames.Companion.ANNA
import cz.homm3guide.SampleGames.Companion.EVA
import cz.homm3guide.SampleGames.Companion.ended
import cz.homm3guide.SampleGames.Companion.started
import cz.homm3guide.content.ContentRepository
import cz.homm3guide.data.LegalText
import cz.homm3guide.data.TextSize
import cz.homm3guide.engine.EndWay
import cz.homm3guide.engine.GameSession
import cz.homm3guide.engine.Side
import cz.homm3guide.engine.Stage
import cz.homm3guide.pictures.PicturesOnDevice
import cz.homm3guide.ui.GuideApp
import cz.homm3guide.ui.nav.Route
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * Opens every page of the app, more than 1200, with large letters and reads it. The window is so high that nothing has to be
 * scrolled. [mayCutTitles] is for looks in which so little fits into a line that a long title cannot be read to the end.
 */
abstract class EveryPageTest(private val size: TextSize = TextSize.LARGEST, private val fontScale: Float = 1f, private val mayCutTitles: Boolean = false) : AppTest() {

    private lateinit var controller: NavHostController

    @Before
    fun startInThisLook() {
        RuntimeEnvironment.setFontScale(fontScale)
        runBlocking { guide.settings.update { it.copy(textSize = size) } }
        compose.runOnUiThread {
            compose.activity.setContent {
                controller = rememberNavController()
                GuideApp(guide, controller)
            }
        }
        compose.waitForIdle()
    }

    private fun go(route: Route) {
        compose.runOnUiThread { controller.navigate(route) { popUpTo(Route.Play) } }
        compose.waitForIdle()
    }

    @Test
    fun `every page opens, has only finished texts and shows them whole`() {
        val problems = mutableSetOf<String>()
        for (route in everyRoute(guide.content)) {
            go(route)
            problemsHere(route).mapTo(problems) { "$route: $it" }
        }
        assertEquals("", problems.joinToString("\n"))
    }

    /** The pages that need a game, each with everything on it that can be opened. */
    @Test
    fun `the pages of a running game show their texts whole too`() {
        val problems = mutableSetOf<String>()
        fun visit(name: String, game: GameSession, route: Route, player: String? = null) {
            compose.runOnUiThread { guide.sessions.start(game) }
            go(route)
            if (player != null) compose.onNode(hasText(player) and isSelectable()).performClick()
            compose.waitForIdle()
            val opened = mutableSetOf<String>()
            do {
                problemsHere(route).mapTo(problems) { "$name: $it" }
                val next = compose.onAllNodes(isClosed()).fetchSemanticsNodes().indexOfFirst { opened.add(read(it).joinToString()) }
                if (next >= 0) compose.onAllNodes(isClosed())[next].performClick()
                compose.waitForIdle()
            } while (next >= 0)
            // The steps of the setup and the panels of a page that were read.
            if (route == Route.Setup) assertTrue("$name: ${opened.size}", opened.size > 10)
        }
        val games = SampleGames(guide.content)
        visit("setup of a campaign", games.game("mb-rampart/final-peace", EVA, stage = Stage.SETUP), Route.Setup)
        visit("setup of a Clash", games.game("mb-stronghold/dwarven-tunnels", stage = Stage.SETUP), Route.Setup)
        visit("setup for the Battlefield", games.game("battlefield/bf-adventure-small", stage = Stage.SETUP), Route.Setup)
        for ((name, game) in mapOf("first round" to games.game(), "round 6" to games.later(), "round 7" to games.later().copy(round = 7), "Adventure" to games.game("battlefield/bf-adventure-small"))) {
            visit(name, game, Route.Game)
            for (player in game.players) visit("$name, ${player.name}", game, Route.Game, player.name)
        }
        val campaign = games.guarded(games.game("mb-core/steadwicks-liberation", ANNA))
        val siege = games.siege()
        val hexes = games.siege(battlefieldBoard = true)
        val fights = mapOf(
            "guards" to games.guarded(), "guards in a campaign" to campaign, "siege" to siege, "siege on hexes" to hexes, "round" to games.guarded().started(), "round of a campaign" to campaign.started(),
            "round of a siege" to siege.started(), "round on hexes" to hexes.started(), "shooter" to games.guarded(games.game(), "medusas").started(),
            "victory" to games.guarded().ended(EndWay.DEFEAT, Side.ATTACKER), "defeat" to campaign.ended(EndWay.DEFEAT, Side.DEFENDER), "retreat" to campaign.ended(EndWay.RETREAT, Side.DEFENDER),
            "surrender" to siege.ended(EndWay.SURRENDER, Side.DEFENDER), "final battle" to games.game("battlefield/bf-skirmish-large"),
        )
        for ((name, game) in fights) visit(name, game, Route.Combat)
        val tournament = games.game("tournament/the-great-race")
        for (route in listOf(Route.Trade, Route.Guards, Route.Score)) visit("$route", tournament, route)
        visit("putting away", games.later().copy(stage = Stage.PUT_AWAY), Route.PutAway)
        assertEquals("", problems.joinToString("\n"))
    }

    private fun isClosed() = SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, compose.activity.getString(R.string.collapsed))

    /** What is wrong on the page that is open now. */
    private fun problemsHere(route: Route): List<String> {
        val texts = compose.onAllNodes(hasTestTag("list")).fetchSemanticsNodes().flatMap(::read)
        // The licences and the names of the libraries may look like anything.
        val unfinished = if (route is Route.Licence) emptyList() else texts.filter { !ADDRESS.containsMatchIn(it) && UNFINISHED.containsMatchIn(it) }.map { "unfinished: $it" }
        val cut = if (route == Route.Libraries) emptyList() else compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().flatMap(::cutTexts)
        val nameless = compose.onAllNodes(isRoot()).fetchSemanticsNodes().flatMap(::namelessButtons)
        return listOfNotNull("empty".takeIf { texts.isEmpty() }) + unfinished + cut + nameless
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
