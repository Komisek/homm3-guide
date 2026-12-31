// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide

import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import cz.homm3guide.content.Lang
import cz.homm3guide.engine.ArmyUnit
import cz.homm3guide.engine.CardValues
import cz.homm3guide.engine.CombatState
import cz.homm3guide.engine.EndWay
import cz.homm3guide.engine.GameFactory
import cz.homm3guide.engine.GameSession
import cz.homm3guide.engine.Purse
import cz.homm3guide.engine.Seat
import cz.homm3guide.engine.SetupConfig
import cz.homm3guide.engine.Side
import cz.homm3guide.engine.Stage
import cz.homm3guide.ui.nav.Tab
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CombatScreensTest : AppTest() {

    private val adam = Seat("Adam", "Castle", "castle/catherine-knight", 0)
    private val bara = Seat("Bára", "Necropolis", null, 1)

    private fun play(scenario: String?, change: (GameSession) -> GameSession = { it }) {
        val session = GameFactory(guide.content).create("test", 0, "Hra", SetupConfig(scenario, listOf(adam, bara)), Lang.CS).copy(stage = Stage.PLAYING)
        compose.runOnUiThread { guide.sessions.start(change(session)) }
        compose.waitForIdle()
        tap("Pokračovat")
    }

    private val session: GameSession get() = guide.sessions.session.value!!
    private val combat: CombatState get() = session.combat!!

    /** Taps a face of the die in the attack sheet. */
    private fun roll(face: String) {
        compose.onNodeWithContentDescription("$face: poškození", substring = true).performClick()
        compose.waitForIdle()
    }

    @Test
    fun `a Combat against guards, from the field number to the trackers`() {
        play("mb-core/brave-new-world") { game ->
            game.player(0) { it.copy(army = listOf(ArmyUnit(1, "Griffins", "core/castle/griffins", pack = true), ArmyUnit(2, "Marksmen", "core/castle/marksmen"))) }
        }
        tap("Adam")
        tap("Začít souboj")
        picture("combat-form")
        tap("II")
        tap("Vybrat strážce: Bronzový")
        picture("combat-pick")
        pick("Kostlivci")
        tap("Vybrat strážce: Bronzový")
        pick("Zombie")
        find("Začít první klání")
        picture("combat-form-2")
        tap("Jak jednotky rozmístit")
        picture("combat-deploy")
        tap("Začít první klání")
        picture("combat-round")

        // The Pack side is not in the guide: it is typed in once and kept.
        tap("Zadat hodnoty z karty")
        listOf("4", "1", "5", "9").forEachIndexed { index, value -> compose.onAllNodes(hasSetTextAction())[index].performTextInput(value) }
        picture("card-values")
        press("Uložit")
        waitFor { guide.data.value!!.packValues["core/castle/griffins"] == CardValues(4, 1, 5, 9) }
        assertEquals(CardValues(4, 1, 5, 9), combat.next()!!.values)
        tap("Adam · Tlupa")
        press("O jednotce")
        find("Strana tlupa, z vaší karty").assertExists()
        picture("unit-pack")
        back()

        tap("Zaútočit")
        press("Kostlivci")
        picture("attack")
        roll("0")
        picture("attack-beaten")
        assertTrue(combat.fighters.single { it.unitId == "core/neutral/skeletons" }.defeated)
        press("Ukončit aktivaci")

        // Marksmen next to their target: two dice, and the target strikes back.
        tap("Zaútočit")
        press("Cíl stojí vedle jednotky")
        picture("attack-ranged")
        roll("+1")
        picture("attack-result")
        press("Odvetný útok: Zombie")
        picture("retaliation")
        roll("0")
        press("Ukončit aktivaci")
        assertTrue(combat.fighters.single { it.unitId == "core/castle/marksmen" }.defeated)

        picture("combat-guard")
        tap("Ukončit aktivaci")
        picture("combat-round-over")
        tap("Začít 2. klání")
        tap("Zaútočit")
        roll("0")
        press("Ukončit aktivaci")
        find("Vítěz: Adam").assertExists()
        picture("combat-winner")
        tap("Uzavřít souboj")
        picture("combat-end")
        tap("Zapsat do počítadel")

        val player = session.players[0]
        assertNull(session.combat)
        assertEquals("two steps for a field above the own level", 2, player.level)
        assertEquals("the second Combat round was paid", 2, player.moves)
        assertEquals(listOf("Griffins"), player.army.map { it.name })
        compose.onNodeWithContentDescription("Vrátit poslední změnu").performClick()
        assertEquals("one step back takes back the whole result", 2, session.players[0].army.size)
    }

    @Test
    fun `a siege between players, with the Arrow Tower, and a surrender`() {
        play("mb-core/brave-new-world") { game -> game.player(0) { it.copy(pool = Purse(gold = 14)) } }
        tap("Adam")
        tap("Začít souboj")
        tap("Jiný hráč")
        tap("Obléhání: město má Citadelu")
        assertTrue(combat.fighters.single { it.tower }.side == Side.DEFENDER)
        assertEquals("both armies come from the trackers", session.players.map { it.army.size }, Side.entries.map(combat::size))
        picture("siege-form")
        tap("Začít první klání")
        picture("siege-round")
        find("Střílna").performClick()
        compose.waitForIdle()
        picture("fighter")
        back()
        tap("Ukončit souboj dřív")
        find("Vzdává se: Adam")
        picture("siege-leave")
        assertTrue("nobody surrenders while defending a Town", compose.onAllNodesWithText("Vzdává se: Bára").fetchSemanticsNodes().isEmpty())
        tap("Vzdává se: Adam")
        assertEquals(EndWay.SURRENDER, combat.ending!!.way)
        picture("siege-end")
        tap("Zapsat do počítadel")
        assertEquals(4, session.players[0].pool.gold)
    }

    @Test
    fun `the final battle of a Skirmish ends the game`() {
        play("battlefield/bf-skirmish-large")
        tap("Začít souboj")
        assertTrue(combatIsForTwo())
        picture("skirmish-form")
        tap("Začít první klání")
        picture("skirmish-round")
        tap("Ukončit souboj dřív")
        tap("Vítěz: Bára")
        picture("skirmish-end")
        tap("Konec hry")
        press("Ukončit bez úklidu")
        assertNull(guide.sessions.session.value)
    }

    private fun combatIsForTwo(): Boolean {
        find("Žeton iniciativy").assertExists()
        return compose.onAllNodes(hasText("Proti komu?")).fetchSemanticsNodes().isEmpty()
    }

    @Test
    fun `the combat guide works without a game`() {
        open(Tab.PLAY)
        tap("Průvodce soubojem")
        press("V")
        picture("practice-form")
        tap("AI hrdina")
        tap("Začít první klání")
        picture("practice-round")
        tap("Začít 2. klání")
        find("2. klání").assertExists()
        tap("Ukončit souboj dřív")
        tap("Vítěz: Vy")
        picture("practice-end")
        tap("Hotovo")
        find("U stolu").assertExists()
    }

    @Test
    fun `guards, trade, score and putting away`() {
        play("tournament/the-great-race") { game -> game.player(0) { it.copy(pool = Purse(gold = 14)) } }
        back()
        tap("Strážci políčka")
        tap("III")
        picture("guards")
        back()
        tap("Směna surovin")
        picture("trade")
        compose.onNodeWithContentDescription("Více: Kolikrát").performClick()
        tap("Provést směnu: Adam")
        assertEquals("14 Gold at 6 to 1, twice", Purse(gold = 2, valuables = 2), session.players[0].pool)
        back()
        tap("Vítězné body")
        compose.onNodeWithContentDescription("Více: Adam, Poražený soupeřův hlavní hrdina (jednou za scénář)").performClick()
        assertEquals(mapOf(0 to 1), session.score[0])
        picture("score")
        back()
        find("Rozehraná hra")
        tap("Uklidit hru")
        assertEquals(Stage.PUT_AWAY, session.stage)
        picture("put-away")
        find("Vše je uklizené")
        picture("put-away-end")
        tap("Vše je uklizené, ukončit hru")
        press("Vše je uklizené, ukončit hru")
        assertNull(guide.sessions.session.value)
        find("Nová hra").assertExists()
    }
}
