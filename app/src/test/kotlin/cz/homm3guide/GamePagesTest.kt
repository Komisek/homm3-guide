// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import cz.homm3guide.SampleGames.Companion.ANNA
import cz.homm3guide.SampleGames.Companion.started
import cz.homm3guide.content.Lang
import cz.homm3guide.data.ProfileChoice
import cz.homm3guide.engine.GameSession
import cz.homm3guide.engine.TownAction
import cz.homm3guide.pictures.PicturesOnDevice
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/** The pages of a running game show how the table should look at this moment. */
abstract class GamePagesTest : AppTest() {
    protected val games by lazy { SampleGames(guide.content) }
    protected val session: GameSession get() = guide.sessions.session.value!!

    /** Opens this game, and the page of a player in it. */
    protected fun play(game: GameSession, player: String? = null) {
        become(game)
        tap("Pokračovat")
        if (player != null) turnTo(player)
    }

    /** The open page goes on with another game. */
    protected fun become(game: GameSession) {
        compose.runOnUiThread { guide.sessions.start(game) }
        compose.waitForIdle()
    }

    protected fun turnTo(page: String) {
        compose.onNode(hasText(page) and isSelectable()).performClick()
        compose.waitForIdle()
    }

    /** Opens a game in the middle of a Combat. */
    protected fun fight(game: GameSession) {
        play(game, "Anna")
        tap("Zpět k souboji")
    }

    protected fun pictures(description: String): Int = compose.onAllNodes(hasContentDescription(description, substring = true)).fetchSemanticsNodes().size
}

class GameDrawingsTest : GamePagesTest() {
    @Test
    fun `the tracker, the Town Board and the level follow the game`() {
        play(games.game())
        findPicture("Černá kostička leží na poli 1 počítadla kol.")
        turnTo("Anna")
        findPicture("Deska města: Hrad. Stojí: bronzový příbytek. Příjem: zlato 10, stavební materiály 2, cennosti 1.")
        assertEquals("all tokens are ready", 0, pictures("Použité žetony"))
        find("Populace").performClick()
        findPicture("Příjem: zlato 10, stavební materiály 2, cennosti 1. Použité žetony: Populace.")
        assertEquals(setOf(TownAction.POPULATION), session.players[0].usedActions)
        picture("game-town-board")

        findPicture("Catherine: kostička leží na úrovni I.")
        compose.onNodeWithContentDescription("Více: Úroveň").performClick()
        findPicture("Catherine: kostička leží v dolní řadě, mezi úrovněmi I a II.")
        assertEquals(1, session.players[0].experience)
        picture("game-level")

        compose.runOnUiThread { guide.sessions.change { it.copy(round = 6) } }
        turnTo("6. kolo")
        findPicture("Černá kostička leží na poli 6 počítadla kol.")
        // The tracker has 16 spaces. A game that goes on after them has no cube on it.
        compose.runOnUiThread { guide.sessions.change { it.copy(round = 17) } }
        compose.waitForIdle()
        assertEquals(0, pictures("Černá kostička"))
    }

    @Test
    fun `an action without a token or a Movement Point says so and still leads to its rule`() {
        play(games.later(), "Anna")
        tap("Co můžete udělat")
        find("Žeton je v tomto kole použitý").assertExists()
        assertEquals("only the Build token is used", 1, count("Žeton je v tomto kole použitý"))
        assertEquals("one Movement Point is left", 0, count("Body pohybu došly"))
        picture("game-actions")
        compose.runOnUiThread { guide.sessions.change { game -> game.player(0) { it.copy(moves = 0, secondaryMoves = 0) } } }
        waitFor { count("Body pohybu došly") > 0 }
        tap("Postavit jednu budovu")
        assertEquals(1, count(guide.content.article("rules/town/build")!!.title[Lang.CS]))
    }

    @Test
    fun `a tile with two buildings is built in two steps and lies with the right side up`() {
        play(games.game(), "Anna")
        tap("Budovy")
        find("postaveno 1 z 8").assertExists()
        find("dokud stojí sama, leží dílek rubem nahoru").assertExists()
        find("na stejném dílku; nejdřív musí stát bronzový příbytek").assertExists()
        // The second building of the tile: the front of the tile shows both.
        compose.onNodeWithContentDescription("Blacksmith").performClick()
        compose.waitForIdle()
        assertEquals(setOf("bronze", "Blacksmith"), session.players[0].buildings)
        find("postaveno 2 z 8").assertExists()
        picture("game-buildings")
        findPicture("Stojí: bronzový příbytek, Blacksmith.")
        findPicture("Bronzový příbytek").performClick()
        compose.waitForIdle()
        assertEquals("without the first one the second one cannot stand", emptySet<String>(), session.players[0].buildings)
    }

    @Test
    fun `every Combat shows the board that it is fought on`() {
        fight(games.guarded())
        find("Rozmístění na desce")
        findPicture(text(R.string.diagram_combat_board))
        // In a campaign nobody chooses the places of the guards: the rules do.
        become(games.guarded(games.game("mb-core/steadwicks-liberation", ANNA)))
        findPicture("Přední řada zleva: gryfové (iniciativa 8), Trolls (iniciativa 7), Nomads (iniciativa 7). Zadní linie zleva: medúzy (iniciativa 6).")
        picture("combat-guards-placed")
        become(games.siege())
        findPicture(text(R.string.diagram_siege))
        become(games.siege(battlefieldBoard = true))
        findPicture(text(R.string.diagram_hex_siege))
    }

    @Test
    fun `a siege names what has to be fetched and its place in the box`() {
        guide.launch { settings.update { it.copy(profile = ProfileChoice.EXAMPLE) } }
        waitFor { guide.data.value!!.settings.profile == ProfileChoice.EXAMPLE }
        fight(games.guarded())
        assertEquals("a Combat on the Combat board needs nothing more", 0, count("Hradba 1", substring = true))
        become(games.siege())
        find("3 hradby, 1 brána a 1 střílna").assertExists()
        find("Hradba 1").assertExists()
        find("Krabice 1").assertExists()
        picture("combat-siege-parts")
        become(games.siege(battlefieldBoard = true))
        find("4 hradby a 1 brána, jsou to strany žetonů překážek").assertExists()
        find("žeton iniciativy").assertExists()
        assertEquals("the board of the expansion has no cards for the Walls", 0, count("Hradba 1", substring = true))
    }

    @Test
    fun `the unit whose turn it is shows where it may go`() {
        fight(games.guarded().started())
        // Griffins fly and have the highest Initiative.
        findPicture(text(R.string.diagram_unit_moves))
        tap("Kam smí a na koho útočí")
        assertEquals("closed once, it stays closed", 0, pictures(text(R.string.diagram_unit_moves)))
        press("Ukončit aktivaci")
        assertEquals(0, pictures(text(R.string.diagram_unit_moves)))
    }

    private fun text(id: Int): String = compose.activity.getString(id)
}

class GamePicturesTest : GamePagesTest() {
    @get:Rule(order = -5)
    val pictures = PicturesOnDevice()

    private fun enlarge(description: String) {
        findPicture(description).performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("viewer").assertIsDisplayed()
    }

    @Test
    fun `cards can be enlarged where their numbers are needed`() {
        play(games.later(), "Anna")
        enlarge("Catherine: kostička leží v dolní řadě, mezi úrovněmi III a IV.")
        picture("game-hero-large")
        back()

        become(games.siege().started())
        tap("Zpět k souboji")
        tap("Anna · Tlupa")
        compose.onAllNodes(hasContentDescription("Halapartníci", substring = true, ignoreCase = true) and !hasAnyAncestor(hasTestTag("list"))).onFirst().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("viewer").assertIsDisplayed()
        picture("combat-card-large")
        // The picture closes first, then the sheet below it.
        back()
        compose.onNodeWithTag("viewer").assertDoesNotExist()
        assertEquals(1, count("Hodnoty v tomto souboji"))
        back()
        assertEquals(0, count("Hodnoty v tomto souboji"))
    }

    @Test
    fun `the values of a card are typed in with the card in view`() {
        fight(games.siege().started())
        tap("Anna · Tlupa")
        // Without a site for the Pack sides there is only the front, and its name says so.
        val side = if (guide.pictures.book.sites.isEmpty()) "Hrstka" else "Tlupa"
        fun cards() = compose.onAllNodes(hasContentDescription("Halapartníci · $side", ignoreCase = true) and !hasAnyAncestor(hasTestTag("list"))).fetchSemanticsNodes().size
        assertEquals(1, cards())
        press("Zadat hodnoty z karty")
        assertEquals("the sheet for the numbers shows it again", 2, cards())
        picture("card-values-picture")
    }
}
