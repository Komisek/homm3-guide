// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide

import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import cz.homm3guide.data.ProfileChoice
import cz.homm3guide.pictures.PicturesOnDevice
import cz.homm3guide.ui.nav.Tab
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

private const val HINT = "Obrázky nejsou stažené."

/** The reference pages, the boxes and the scenarios show how everything looks. */
class ReferencePicturesTest : AppTest() {
    @get:Rule(order = -5)
    val pictures = PicturesOnDevice()

    private fun isInSheet(description: String) = compose.onAllNodes(hasContentDescription(description, substring = true) and !hasAnyAncestor(hasTestTag("list"))).fetchSemanticsNodes().isNotEmpty()

    private fun useExample() {
        guide.launch { settings.update { it.copy(profile = ProfileChoice.EXAMPLE) } }
        waitFor { guide.data.value!!.settings.profile == ProfileChoice.EXAMPLE }
    }

    @Test
    fun `cards are shown from both sides`() {
        open(Tab.RULES)
        tap("Jednotky")
        assertEquals(0, count(HINT))
        picture("units-pictures")
        tap("Gryfové")
        findPicture("Strana hrstka")
        if (guide.pictures.book.sites.isNotEmpty()) {
            findPicture("Tlupa").performClick()
            compose.waitForIdle()
            // The enlarged picture names the web site that it comes from.
            compose.onNode(hasText("wiki", substring = true) and hasAnyAncestor(hasTestTag("viewer"))).assertExists()
            picture("unit-pack-large")
            back()
        }
        back()
        back()

        tap("Hrdinové")
        tap("Catherine")
        findPicture("Druhá strana: Rion")
        // The nine cards of the first deck, one picture for each kind.
        for (card in listOf("2× Útok", "2× Obrana", "Moc", "Vědomosti", "Magický šíp", "Leadership", "Crusaders I")) findPicture(card)
        picture("hero-pictures")
        back()
        back()

        tap("Města a budovy")
        tap("Hrad")
        findPicture("Deska města: Hrad.")
        find("jeden dílek pro dvě budovy").assertExists()
        picture("town-pictures")
        back()
        back()

        tap("Dílky mapy")
        press("S3")
        assertTrue(isInSheet("Dílek S3, líc"))
        assertTrue(isInSheet("Dílek S3, rub"))
        picture("tile-pictures")
    }

    @Test
    fun `after two quick taps the enlarged picture is the one of the second tap`() {
        open(Tab.RULES)
        tap("Hrdinové")
        tap("Catherine")
        findPicture("Magický šíp").performClick()
        compose.waitForIdle()
        val large = { title: String -> compose.onAllNodes(hasText(title, substring = true) and hasAnyAncestor(hasTestTag("viewer"))).fetchSemanticsNodes().size }
        assertEquals(1, large("Magický šíp"))
        // Until the enlarged view lies over the page, the page still takes taps. This card has fewer pictures than the deck.
        findPicture("Druhá strana: Rion").performClick()
        compose.waitForIdle()
        assertEquals(1, large("Druhá strana: Rion"))
        assertEquals(0, large("Magický šíp"))
        back()
        compose.onNodeWithTag("viewer").assertDoesNotExist()
    }

    @Test
    fun `a compartment of a tray is marked on its map and shows the model`() {
        useExample()
        open(Tab.BOXES)
        assertEquals(0, count(HINT))
        picture("boxes-pictures")
        tap("Najít komponentu")
        compose.onNodeWithTag("query").performTextInput("n8")
        waitFor { count("Nekropole: hrdina I") > 0 }
        press("Nekropole: hrdina I")
        findPicture("Tác shora. Vyznačeno: N8.")
        picture("tray-pictures")
        press("N8")
        // The guides do not say which of the two models stands there, so there are both, and it is said.
        assertTrue(isInSheet("Nekropole: hrdina I"))
        assertEquals(1, count("Průvodce tácy neříká, která ze dvou figurek této frakce sem patří."))
        picture("tray-sheet-pictures")
    }

    @Test
    fun `a scenario shows its extra parts with numbers and places`() {
        useExample()
        open(Tab.SCENARIOS)
        tap("Final Peace")
        tap("Zvláštní komponenty: obrázky, počty a místa")
        find("1 × figurka hrdiny pro nepřítele: Nekropole").assertExists()
        find("přihrádka N8, N9").assertExists()
        findPicture("Tác shora. Vyznačeno: N8, N9.")
        for (part in listOf("kostlivci", "zombie", "upíři", "lichové", "děsiví rytíři")) findPicture(part)
        find("2× Stone Skin").assertExists()
        assertEquals(0, count(HINT))
        picture("scenario-parts")
    }

    @Test
    fun `an article shows the figures of the books after its short answer`() {
        open(Tab.RULES)
        tap("Souboj")
        tap("Obléhání")
        assertEquals(0, count(HINT))
        findPicture("Karta střílny").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("viewer").assertExists()
        compose.onNode(hasText("Karta střílny") and hasAnyAncestor(hasTestTag("viewer"))).assertExists()
        back()
        // Our own drawing stays, because it names the rows.
        findPicture("Střílna leží vedle desky.")
        picture("article-pictures")
    }

    @Test
    fun `a list says when only some of its pictures are there`() {
        guide.pictures.delete(setOf("conflux"))
        waitFor { guide.pictures.available.value.none { it.startsWith("cg-conflux/") } }
        open(Tab.RULES)
        tap("Jednotky")
        assertEquals(1, count("Některé z těchto obrázků nejsou stažené."))
        assertEquals(0, count(HINT))
        picture("some-pictures-missing")
    }

    @Test
    fun `everything has its picture when the game is put away`() {
        useExample()
        open(Tab.BOXES)
        tap("Uklidit hru")
        find("Dílky mapy (56)").assertExists()
        assertEquals(0, count(HINT))
        picture("put-away-pictures")
        back()
        tap("Komponenty")
        tap("Karty artefaktů")
        find("Centaur’s Axe").assertExists()
        assertEquals(0, count(HINT))
        picture("catalogue-pictures")
    }
}

/** The same pages without a download: our own signs and one way to the pictures on every page. */
class ReferenceWithoutPicturesTest : AppTest() {
    @Test
    fun `every list says once how to get the pictures`() {
        for (list in listOf("Jednotky", "Hrdinové", "Města a budovy", "Dílky mapy", "Lokace na mapě", "Symboly")) {
            open(Tab.RULES)
            tap(list)
            assertEquals(list, 1, count(HINT))
        }
        press("Stáhnout obrázky")
        assertTrue("the hint leads to the download", count("Obrázky hry") > 0)
        picture("pictures-from-list")
    }

    @Test
    fun `the boxes work without pictures`() {
        open(Tab.BOXES)
        find(HINT).assertExists()
        tap("Krabice 1, tác TM1")
        findPicture("Tác shora s kódy přihrádek.")
        assertEquals(1, count(HINT))
        press("C1")
        picture("tray-sheet-plain")
    }
}
