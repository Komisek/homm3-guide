// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide

import androidx.activity.compose.setContent
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.doubleClick
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.createFontFamilyResolver
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import cz.homm3guide.content.Lang
import cz.homm3guide.content.MarkKind
import cz.homm3guide.content.ScenarioMap
import cz.homm3guide.data.UserData
import cz.homm3guide.engine.Seat
import cz.homm3guide.engine.SetupConfig
import cz.homm3guide.engine.SetupPlanner
import cz.homm3guide.ui.GuideState
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.drawings.DIAGRAMS
import cz.homm3guide.ui.drawings.Pen
import cz.homm3guide.ui.drawings.TableKind
import cz.homm3guide.ui.drawings.drawingOf
import cz.homm3guide.ui.drawings.drawingRatio
import cz.homm3guide.ui.drawings.drawingSource
import cz.homm3guide.ui.drawings.drawingText
import cz.homm3guide.ui.drawings.guardsId
import cz.homm3guide.ui.drawings.levelId
import cz.homm3guide.ui.drawings.mapId
import cz.homm3guide.ui.drawings.tileKind
import cz.homm3guide.ui.drawings.trayId
import cz.homm3guide.ui.drawings.zoneSigns
import cz.homm3guide.ui.nav.Tab
import kotlin.math.hypot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Our own drawings: every one that the content asks for can be drawn, and the enlarged view shows it. */
class DrawingsTest : AppTest() {
    private val content get() = guide.content
    private val maps: List<Pair<String, ScenarioMap>> get() = content.maps.flatMap { (scenario, maps) -> maps.mapIndexed { index, map -> mapId(scenario, index) to map } }

    @Test
    fun `every scenario with a printed map has a drawing`() {
        val without = content.scenarioHeads.map { it.id }.filter { it !in content.maps }
        // The Battlefield modes are played on their own board, without a map.
        assertTrue("$without", without.all { it.startsWith("bf-") || "battlefield" in it || "bf-" in it })
        assertEquals(61, content.scenarioHeads.count { it.id.startsWith("mb-") && it.id in content.maps })
        for ((id, map) in maps) {
            assertEquals(id, map.page, content.drawingSource(id)!!.first)
            assertTrue(id, content.drawingRatio(id)!! in 0.2f..5f)
        }
        assertNull(content.drawingRatio("map/mb-core/no-such-scenario/0"))
        assertNull(content.drawingRatio("map/${content.maps.keys.first()}/99"))
        assertNull(content.drawingRatio("cg-core/3/reverse"))
    }

    @Test
    fun `everything on the maps has a name, a sign and a place`() {
        for ((id, map) in maps) {
            for (tile in map.tiles) {
                assertTrue("$id ${tile.back}", tileKind(content, tile.back).cs!!.isNotBlank())
                assertTrue("$id ${tile.back}", content.backPicture(tile.back)!! in content.pictures.pictures)
                assertTrue("$id ${tile.ids}", tile.ids.all { content.tile(it) != null })
                // A tile reaches 2.6 field radii to the sides and 2.5 up and down from its middle.
                assertTrue("$id ${tile.at}", tile.at[0] in 2.5f..map.width - 2.5f && tile.at[1] in 2.4f..map.height - 2.4f)
            }
            val signs = zoneSigns(map.zones)
            assertEquals("$id $signs", signs.size, signs.distinct().size)
            for (mark in map.marks) {
                assertEquals("$id ${mark.kind}", if (mark.kind == MarkKind.GATE) 2 else 1, mark.at.size)
                // The books print the Monoliths on the field right beside their tile.
                for (place in mark.at) assertTrue("$id: a ${mark.kind} lies off the map", map.tiles.any { hypot(it.at[0] - place[0], it.at[1] - place[1]) < 3.1f })
            }
        }
    }

    @Test
    fun `no two tiles of a map cover each other`() {
        for ((id, map) in maps) for (first in map.tiles) for (second in map.tiles) {
            if (first !== second) assertTrue("$id: ${first.at} and ${second.at}", hypot(first.at[0] - second.at[0], first.at[1] - second.at[1]) > 4.4f)
        }
    }

    private fun seat(faction: String) = Seat(faction, faction, content.heroes.first { it.faction == faction }.id)

    /** The drawings of the setup of every scenario, with every number of players and all factions in turns, and those of open choices. */
    private fun setupDrawings(): Set<String> {
        val planner = SetupPlanner(content, content.storage)
        val factions = content.factions.map { it.first }
        val games = content.scenarioHeads.flatMapIndexed { index, head ->
            val fewest = head.players.min ?: 1
            (fewest..(head.players.max ?: maxOf(fewest, 2))).map { players -> SetupConfig(head.id, List(players) { seat(factions[(index + it) % factions.size]) }, battlefieldBoard = index % 3 == 0) }
        }
        val open = listOf(SetupConfig(null, listOf(Seat("Anna"), Seat("Petr", "Cove"))), SetupConfig("mb-core/brave-new-world", listOf(Seat("Anna"), Seat("Petr"))))
        return (games + open).flatMap { planner.plan(it).parts }.flatMap { it.draw }.toSet() - "map"
    }

    /** The guards of one field after the other, from the lists of all Neutral Units. */
    private fun guards(): List<String> {
        val neutral = content.units.filter { it.id.startsWith("core/neutral/") }.map { it.id }
        return neutral.chunked(4).map(::guardsId) + guardsId(neutral.take(1))
    }

    @Test
    fun `every drawing can be drawn and says what it shows`() {
        val trays = content.trays.flatMap { tray -> listOf(trayId(tray.id)) + tray.cavities.map { trayId(tray.id, listOf(it.code)) } + trayId(tray.id, tray.cavities.map { it.code }) }
        val tables = TableKind.entries.flatMap { kind -> listOf(kind.id) + kind.places.keys.map { "${kind.id}/$it" } }
        val ids = setupDrawings() + trays + tables + (1..16).map { "track/$it" } + DIAGRAMS.keys.map(::drawingOf) + guards()
        for (kind in listOf("town/", "level/", "track/", "table/", "area/", "arena/", "tray/", "diagram/", "guards/")) assertTrue(kind, ids.any { it.startsWith(kind) })
        for (id in ids) {
            assertTrue(id, content.drawingRatio(id)!! in 0.5f..4.5f)
            assertTrue(id, content.document(content.drawingSource(id)!!.document) != null)
        }
        for (wrong in listOf("table/no-such-place", "town/Castle/10-0-0/9", "town/Nowhere/10-0-0/-", "level/8/-", "track/17", "arena/map", "tray/B1-TM1/X1", "tray/B9/-", "tray/B1-TM1", "diagram/nothing", "guards/", "guards/core/neutral/nobody")) assertNull(wrong, content.drawingRatio(wrong))

        val texts = mutableMapOf<String, String>()
        for (lang in Lang.entries) {
            compose.runOnUiThread {
                compose.activity.setContent {
                    CompositionLocalProvider(LocalGuide provides GuideState(content, UserData(), lang)) { for (id in ids) texts[id] = drawingText(id) }
                }
            }
            compose.waitForIdle()
            assertEquals(ids.size, texts.size)
            for ((id, text) in texts) assertTrue("$id: $text", text.length > 10 && text.endsWith(".") && "null" !in text && "  " !in text)
        }
    }

    @Test
    fun `the boards say which cubes and tokens lie where`() {
        val expected = mapOf(
            "town/Castle/20-4-1/2+3r/build+spell-book" to "Deska města: Hrad. Stojí: City Hall, bronzový příbytek. Příjem: zlato 20, stavební materiály 4, cennosti 1. Použité žetony: Výstavba, Kniha kouzel.",
            "town/Castle/20-4-1/3/-" to "Deska města: Hrad. Stojí: bronzový příbytek, Blacksmith. Příjem: zlato 20, stavební materiály 4, cennosti 1.",
            // The track for Gold has steps of 5, and that for Building Materials steps of 2.
            "town/Castle/12-4-1/-/-" to "Deska města: Hrad. Příjem: zlato 12, stavební materiály 4, cennosti 1. Číslo, které na stupnici není, kostičku nemá.",
            levelId(5, "castle/catherine-knight") to "Catherine: kostička leží v dolní řadě, mezi úrovněmi III a IV.",
            levelId(12, null) to "Kostička leží na úrovni VII karty hrdiny.",
        )
        val said = mutableMapOf<String, String>()
        compose.runOnUiThread { compose.activity.setContent { CompositionLocalProvider(LocalGuide provides GuideState(content, UserData(), Lang.CS)) { for (id in expected.keys) said[id] = drawingText(id) } } }
        compose.waitForIdle()
        assertEquals(expected, said)
        for (id in expected.keys) assertTrue(id, content.drawingRatio(id) != null)
    }

    /** Twice the usual text size and the longest names in a room of 40 x 30: the words get smaller, but they stay whole. */
    @Test
    fun `words in a drawing fit their room`() {
        val density = Density(2f, 2f)
        val measurer = TextMeasurer(createFontFamilyResolver(compose.activity), density, LayoutDirection.Ltr)
        CanvasDrawScope().draw(density, LayoutDirection.Ltr, Canvas(ImageBitmap(100, 100)), Size(100f, 100f)) {
            val pen = Pen(this, measurer, lightColorScheme())
            fun lines(value: String, size: Float) = measurer.measure(value, TextStyle(fontSize = size.toSp(), lineHeight = (size * 1.15f).toSp()), constraints = Constraints(maxWidth = 40))
            for (names in listOf(listOf("destroyed"), listOf("Zadní linie nepřítele", "Prostřední řada"), listOf("II-III", "I"))) {
                val size = pen.fitting(names, 24f, 40f, 30f)
                assertTrue("$names: $size", size in 5f..23f)
                for (name in names) with(lines(name, size)) {
                    assertTrue(name, this.size.height <= 30 && !didOverflowHeight)
                    val ends = (0 until lineCount - 1).map(::getLineEnd)
                    assertTrue("$name at $ends", ends.none { name[it - 1].isLetter() && name[it].isLetter() })
                }
            }
            assertEquals("Words with room enough keep their size", 10f, pen.fitting(listOf("I"), 10f, 40f, 30f))
        }
    }

    @Test
    fun `the words of the guards follow their places`() {
        var id by mutableStateOf(guardsId(listOf("core/neutral/nomads", "core/neutral/medusas", "core/neutral/trolls", "core/neutral/griffins")))
        var text = ""
        compose.runOnUiThread { compose.activity.setContent { CompositionLocalProvider(LocalGuide provides GuideState(content, UserData(), Lang.CS)) { text = drawingText(id) } } }
        compose.waitForIdle()
        assertTrue(text, "Přední řada zleva: gryfové (iniciativa 8), Trolls (iniciativa 7), Nomads (iniciativa 7). Zadní linie zleva: medúzy (iniciativa 6)." in text)
        // Trolls are a gold unit and Nomads a silver one, so their order is fixed. Boars and Rogues are equal in everything.
        assertTrue(text, "vyměnit" !in text)
        id = guardsId(listOf("core/neutral/boars", "core/neutral/rogues"))
        compose.waitForIdle()
        assertTrue(text, text.endsWith("si mohou místa vyměnit."))
    }

    private fun drawing() = compose.onNode(hasContentDescription("při pohledu shora", substring = true) and hasAnyAncestor(hasTestTag("list")))

    private fun openScenario(title: String) {
        open(Tab.SCENARIOS)
        tap(title)
        compose.onAllNodes(hasScrollToNodeAction() and hasTestTag("list")).onFirst().performScrollToNode(hasContentDescription("při pohledu shora", substring = true))
    }

    private fun inViewer(text: String, substring: Boolean = false) = compose.onAllNodes(hasText(text, substring) and hasAnyAncestor(hasTestTag("viewer"))).fetchSemanticsNodes().size

    @Test
    fun `the map follows the number of players and can be enlarged`() {
        openScenario("Dwarven Tunnels")
        find("4× blízký podzemní (IV-V)").assertExists()
        find("Subterranean Gate (podzemní brána), spojuje dvě políčka").assertExists()
        find("3 hráči")
        press("3 hráči")
        find("6× blízký podzemní (IV-V)").assertExists()
        picture("map-three-players")
        compose.onAllNodes(hasScrollToNodeAction() and hasTestTag("list")).onFirst().performScrollToNode(hasContentDescription("při pohledu shora", substring = true))
        drawing().performClick()
        compose.waitForIdle()
        assertEquals(1, inViewer("Dwarven Tunnels: 3 hráči"))
        assertEquals(1, inViewer("Naše vlastní schéma podle"))
        picture("viewer-map")

        val (smaller, larger) = listOf("Oddálit", "Přiblížit").map { compose.onNode(hasContentDescription(it)) }
        smaller.assertIsNotEnabled()
        repeat(5) { larger.performClick() }
        compose.waitForIdle()
        larger.assertIsNotEnabled()
        smaller.assertIsEnabled()
        picture("viewer-map-large")
        val map = compose.onNode(hasContentDescription("Dwarven Tunnels: 3 hráči") and hasAnyAncestor(hasTestTag("viewer")))
        compose.onNodeWithTag("viewer").performTouchInput { doubleClick() }
        compose.waitForIdle()
        smaller.assertIsNotEnabled()
        map.assertExists()

        // The page of the book opens above the picture, and closes first.
        compose.onNode(hasText("s. ", substring = true) and hasAnyAncestor(hasTestTag("viewer"))).performClick()
        compose.waitForIdle()
        assertTrue(count("Dwarven Tunnels", substring = true) > 0)
        picture("viewer-source")
        back()
        assertEquals(1, inViewer("Dwarven Tunnels: 3 hráči"))
        back()
        compose.onNodeWithTag("viewer").assertDoesNotExist()
        find("6× blízký podzemní (IV-V)").assertExists()
    }

    @Test
    fun `the enlarged view survives when the device is turned`() {
        openScenario("Brave New World")
        drawing().performClick()
        compose.waitForIdle()
        compose.activityRule.scenario.recreate()
        waitFor { inViewer("Brave New World", substring = true) == 1 }
        compose.onNode(hasContentDescription("Zavřít") and hasAnyAncestor(hasTestTag("viewer"))).performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("viewer").assertDoesNotExist()
    }

    @Test
    fun `the introduction scenario has its map too`() {
        open(Tab.SCENARIOS)
        tap("Úvodní scénář")
        find("Mapa").assertExists()
        tap("Jak se mapa vykládá")
        find("S1: Startovní dílek Nekropole.").assertExists()
        picture("tutorial-map")
    }
}
