// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import cz.homm3guide.content.Lang
import cz.homm3guide.engine.GameFactory
import cz.homm3guide.engine.Seat
import cz.homm3guide.engine.SetupConfig
import cz.homm3guide.engine.SetupPlanner
import cz.homm3guide.pictures.PicturesOnDevice
import cz.homm3guide.ui.nav.Tab
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.robolectric.annotation.Config

/** The setup shows every part with its number, its place in the box and its place on the table. */
abstract class SetupPagesTest : AppTest() {
    protected val hint = "Obrázky nejsou stažené."

    /** Opens the setup of a game in which this step is the next one. */
    protected fun openStep(id: String, scenario: String? = "mb-core/brave-new-world") {
        val config = SetupConfig(scenario, listOf(Seat("Anna", "Castle", "castle/catherine-knight"), Seat("Petr", "Dungeon", "dungeon/mutare-overlord")))
        val steps = SetupPlanner(guide.content, guide.content.storage).plan(config).steps
        val done = steps.takeWhile { it.id != id }.flatMap { step -> step.parts.map { it.id } }.toSet()
        compose.runOnUiThread { guide.sessions.start(GameFactory(guide.content).create("test", 0, "Hra", config, Lang.CS).copy(setupDone = done)) }
        compose.waitForIdle()
        tap("Pokračovat")
    }
}

class SetupPagesWithoutPicturesTest : SetupPagesTest() {
    @Test
    fun `a step names its parts and draws their places, and says how to get the pictures`() {
        openStep("kit")
        find("Shromážděte vše, co patří k frakci").assertExists()
        find("Tác na karty").assertExists()
        find("gryfové · halapartníci · elitní střelci").assertExists()
        find("20× Hrad: kostičky").assertExists()
        find("1× Crusaders I").assertExists()
        find("20× Kobky: kostičky").assertExists()
        find("Kam to patří").assertExists()
        find(hint).assertExists()
        assertEquals("one hint is enough", 1, count(hint))
        picture("setup-parts-plain")
    }

    @Test
    fun `parts for each player are not mistaken for parts of the whole table`() {
        // Both Heroes need the same Statistic cards, so they are listed only once.
        openStep("statistic-cards")
        find("2× Útok").assertExists()
        assertEquals(1, count("2× Útok"))
        assertEquals(1, count("Co si vezme každý hráč"))
        assertEquals(0, count("Co vzít"))
        picture("setup-each-player")
    }

    @Test
    fun `a pile for the whole table is not called the part of a player`() {
        openStep("resources")
        assertEquals(1, count("Společná zásoba pro všechny"))
        assertEquals(0, count("Co si vezme každý hráč"))
    }

    @Test
    fun `the map and the boards are drawn without pictures`() {
        openStep("map")
        find("1× S3: Hrad").assertExists()
        find("1× S2: Kobky").assertExists()
        find("2× blízký").assertExists()
        findPicture("Mapa (")
        picture("setup-map-plain")
        tap("Hotovo")
        tap("Hotovo")
        findPicture("Deska města: Hrad. Stojí: bronzový příbytek. Příjem: zlato 10, stavební materiály 2, cennosti 1.")
        picture("setup-income-plain")
        findPicture("Deska města: Hrad").performClick()
        compose.waitForIdle()
        assertEquals("our own drawing can be enlarged", 1, compose.onAllNodesWithTag("viewer").fetchSemanticsNodes().size)
        back()
        assertEquals(0, compose.onAllNodesWithTag("viewer").fetchSemanticsNodes().size)
    }

    @Test
    fun `without a scenario nothing is made up about the map`() {
        openStep("map", scenario = null)
        assertEquals(0, compose.onAllNodes(hasContentDescription("Mapa (", substring = true)).fetchSemanticsNodes().size)
        assertEquals(0, count("1× S3: Hrad"))
        picture("setup-map-free")
    }
}

class SetupPagesWithPicturesTest : SetupPagesTest() {
    @get:Rule(order = -5)
    val pictures = PicturesOnDevice()

    @Test
    fun `a tap on a part enlarges its picture and leads to the others of the group`() {
        openStep("kit")
        findPicture("halapartníci")
        assertEquals(0, count(hint))
        picture("setup-parts-pictures")
        findPicture("halapartníci").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("viewer").assertIsDisplayed()
        picture("setup-part-large")
        back()
        findPicture("elitní střelci")
    }

    @Test
    fun `the numbers of a pile are those of the base game until an expansion adds to it`() {
        openStep("neutral-decks")
        find("14× bronzový").assertExists()
        assertEquals(0, count("Počty jsou ze základní hry. Rozšíření přidávají další."))
        guide.launch { settings.update { it.copy(owned = setOf("core", "rampart")) } }
        waitFor { count("Počty jsou ze základní hry. Rozšíření přidávají další.") == 1 }
    }

    @Test
    fun `the finished table can be compared with ours before the game starts`() {
        openStep("scenario")
        tap("Kontrola: takhle vypadá hotový stůl")
        findPicture("Společný stůl shora.")
        findPicture("Místo jednoho hráče shora.")
        findPicture("Celý stůl; čísla odpovídají krokům přípravy v Pravidlech")
        assertEquals(0, count(hint))
        picture("setup-check")
    }

    @Test
    fun `a game on the Battlefield board has a table of its own`() {
        openStep("bf-board", scenario = "battlefield/bf-adventure-small")
        findPicture("Deska Battlefield leží mezi hráči.")
        tap("Kontrola: takhle vypadá hotový stůl")
        findPicture("Stůl pro Battlefield shora.")
        picture("setup-check-battlefield")
    }

    @Test
    fun `the introduction scenario shows the parts and the pictures of its booklet`() {
        open(Tab.SCENARIOS)
        tap("Úvodní scénář")
        findPicture("Tamika")
        assertEquals(0, count(hint))
        tap("Příprava")
        findPicture("1× S1: Nekropole")
        findPicture("1× N2")
        findPicture("Startovní balíček Tamiky: 9 karet")
        findPicture("Harpyje stojí na druhé straně")
        picture("tutorial-pictures")
        assertTrue(guide.content.figures.keys.count { it.startsWith("tutorial/") } > 40)
    }

    @Test
    @Config(qualifiers = ENGLISH)
    fun `the setup in English`() {
        openStepInEnglish()
        find("20× Castle Acrylic Cubes").assertExists()
        find("Where it goes").assertExists()
        findPicture("The area of one player from above.")
        picture("setup-parts-english")
    }

    private fun openStepInEnglish() {
        val config = SetupConfig("mb-core/brave-new-world", listOf(Seat("Anna", "Castle", "castle/catherine-knight"), Seat("Peter", "Dungeon", "dungeon/mutare-overlord")))
        compose.runOnUiThread { guide.sessions.start(GameFactory(guide.content).create("test", 0, "Game", config, Lang.EN).copy(setupDone = setOf("scenario", "factions", "hero/0", "hero/1"))) }
        compose.waitForIdle()
        tap("Continue")
    }
}
