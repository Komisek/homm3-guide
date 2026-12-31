// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import cz.homm3guide.content.Lang
import cz.homm3guide.engine.Difficulty
import cz.homm3guide.engine.GameFactory
import cz.homm3guide.engine.GameSession
import cz.homm3guide.engine.Seat
import cz.homm3guide.engine.SetupConfig
import cz.homm3guide.engine.SetupPlanner
import cz.homm3guide.engine.Stage
import cz.homm3guide.ui.nav.Tab
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.robolectric.shadows.ShadowToast

class PlayScreensTest : AppTest() {

    /** Starts a game without the form and opens it. */
    private fun play(scenario: String?, vararg seats: Seat, change: (GameSession) -> GameSession = { it }) {
        val config = SetupConfig(scenario, seats.toList())
        val title = scenario?.let { guide.content.scenarioHead(it)!!.title } ?: "Volná hra"
        val session = GameFactory(guide.content).create("test", 0, title, config, Lang.CS).copy(stage = Stage.PLAYING)
        compose.runOnUiThread { guide.sessions.start(change(session)) }
        compose.waitForIdle()
        tap("Pokračovat")
    }

    private val session: GameSession get() = guide.sessions.session.value!!

    /** The first empty choice field, for example the faction of the next player. */
    private fun choose(option: String) {
        find("zatím nevybráno")
        compose.onAllNodes(hasText("zatím nevybráno")).onFirst().performClick()
        compose.waitForIdle()
        press(option)
    }

    @Test
    fun `from the first screen to the end of the setup`() {
        picture("play-home")
        tap("Vše z první kampaně")
        waitFor { guide.data.value!!.settings.welcomeDone }
        assertEquals(setOf("core", "tower-sg", "rampart", "fortress", "inferno", "battlefield"), guide.data.value!!.settings.owned)

        tap("Připravit hru")
        tap("Volná hra bez scénáře")
        picture("scenario-picker")
        pick("Brave New World")
        find("Brave New World").assertExists()
        choose("Hrad")
        choose("Catherine")
        choose("Nekropole")
        picture("new-game")
        find("Vytvořit seznam přípravy").assertIsNotEnabled()
        tap("Normální")
        picture("new-game-end")
        tap("Vytvořit seznam přípravy")

        assertEquals("mb-core/brave-new-world", session.config.scenarioId)
        assertEquals(Difficulty.NORMAL, session.config.difficulty)
        assertEquals("castle/catherine-knight", session.config.seats[0].heroId)
        assertEquals(listOf("Hráč 1", "Hráč 2"), session.players.map { it.name })
        picture("setup-1")
        tap("Hotovo")
        assertEquals(1, session.setupDone.size)
        picture("setup-2")
        tap("Proč?")
        picture("setup-why")
        repeat(3) { tap("Hotovo") }
        picture("setup-5")
        tap("Začít hru")
        picture("setup-ask")
        press("Zrušit")
        assertEquals(Stage.SETUP, session.stage)
        back()
        find("Rozehraná hra").assertExists()
        picture("play-running")
        tap("Ukončit hru")
        press("Ukončit hru")
        assertTrue(guide.sessions.session.value == null)
    }

    @Test
    fun `whoever comes back finds the next open step`() {
        val tutorial = guide.content.tutorial
        val config = SetupConfig(tutorial.id, tutorial.sides.map { Seat(it.faction, it.faction) })
        val steps = SetupPlanner(guide.content, guide.content.storage).plan(config).steps
        val done = steps.take(15).flatMap { step -> step.parts.map { it.id } }.toSet()
        val session = GameFactory(guide.content).create("test", 0, tutorial.title[Lang.CS], config, Lang.CS).copy(setupDone = done, tutorialDone = tutorial.round.take(20).map { it.n }.toSet())
        compose.runOnUiThread { guide.sessions.start(session) }
        compose.waitForIdle()
        tap("Pokračovat")
        compose.onNodeWithText(steps[15].title[Lang.CS]).assertIsDisplayed()
        picture("setup-again")

        open(Tab.SCENARIOS)
        tap("Úvodní scénář")
        compose.onNodeWithContentDescription("Krok ${tutorial.round[20].n}").assertIsDisplayed()
        picture("tutorial-again")
    }

    @Test
    fun `rounds and turns with all trackers`() {
        play("mb-core/brave-new-world", Seat("Adam", "Castle", "castle/catherine-knight", 0), Seat("Bára", "Necropolis", null, 1))
        picture("game-round-1")
        tap("Adam")
        picture("game-player")
        find("Zbývající pokročilé efekty")
        picture("game-player-2")
        tap("Armáda")
        tap("Budovy")
        picture("game-player-3")
        tap("Ukončit tah")
        assertTrue(session.players[0].turnDone)
        assertEquals("the next player is up", 1, session.active)
        find("Nekropole morálku ignoruje").assertExists()
        press("1. kolo")
        tap("Začít 2. kolo")
        picture("game-next-ask")
        press("Začít 2. kolo")
        assertEquals(2, session.round)
        find("Lízněte jednu hvězdářskou vyhlášku").assertExists()
        picture("game-round-2")
        tap("Začít 3. kolo")
        press("Začít 3. kolo")
        tap("Přičíst příjem všem")
        assertTrue(session.players.all { it.incomeTaken })
        picture("game-round-3")
        compose.onNodeWithContentDescription("Vrátit poslední změnu").performClick()
        assertTrue(session.players.none { it.incomeTaken })
    }

    @Test
    fun `a full storage is told above everything, and the game goes on`() {
        play("mb-core/brave-new-world", Seat("Adam", "Castle", "castle/catherine-knight", 0), Seat("Bára", "Necropolis", null, 1))
        guide.fillUp("userDatabase")
        tap("Poznámky")
        compose.onNode(hasSetTextAction()).performTextInput("Dlouhý večer. ".repeat(500))
        compose.onNodeWithText("Uložit").performScrollTo().performClick()
        waitFor { ShadowToast.shownToastCount() == 1 }
        assertEquals("Tohle se nepodařilo uložit. Není úložiště zařízení plné?", ShadowToast.getTextOfLatestToast())
        find("Dlouhý večer.").assertExists()
    }
}
