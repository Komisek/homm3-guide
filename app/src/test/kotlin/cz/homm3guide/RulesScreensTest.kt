// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import cz.homm3guide.ui.nav.Tab
import org.junit.Assert.assertTrue
import org.junit.Test

class RulesScreensTest : AppTest() {

    @Test
    fun `an article leads to the official page and to an open ruling`() {
        open(Tab.RULES)
        picture("rules-home")
        tap("Souboj")
        picture("rules-group")
        tap("Ochromení")
        picture("rules-article")
        // A page reference opens the sheet, the button opens the PDF at the right page in another app.
        tap("Pravidla s. 30")
        picture("cite-sheet")
        compose.onNodeWithText("Otevřít oficiální PDF").performClick()
        compose.waitForIdle()
        val opened = openedLink()
        assertTrue(opened, opened.startsWith("https://") && opened.endsWith("#page=30"))
        back()
        tap("R-01")
        find("Jen když jednotka utrpí").assertExists()
        picture("ruling")
    }

    @Test
    fun `a choice of the table is kept and marked as not official`() {
        open(Tab.RULES)
        tap("Sporná místa pravidel")
        picture("rulings")
        tap("R-03")
        find("Jak to budete hrát?")
        compose.onNode(isSelectable() and hasText("Hrdina jde vždy do vlastního města", substring = true)).performClick()
        waitFor { guide.data.value!!.rulings["R-03"]?.option == "faq-literal" }
        find("Domácí pravidlo - neoficiální").assertExists()
        picture("ruling-choice")
        tap("Zpět k návrhu")
        waitFor { guide.data.value!!.rulings.isEmpty() }
    }

    @Test
    fun `lists of cards and places`() {
        open(Tab.RULES)
        tap("Jednotky")
        picture("units")
        // Czech names work without diacritics, and so do the English ones.
        compose.onNode(hasSetTextAction()).performTextInput("elitni strelci")
        find("Elitní střelci").assertExists()
        compose.onNode(hasSetTextAction()).performTextReplacement("Marksmen")
        tap("Elitní střelci")
        picture("unit")
        back()
        back()
        tap("Hrdinové")
        picture("heroes")
        tap("Catherine")
        picture("hero")
        back()
        back()
        tap("Města a budovy")
        tap("Hrad")
        picture("town")
        back()
        back()
        tap("Lokace na mapě")
        picture("locations")
        back()
        tap("Dílky mapy")
        picture("tiles")
        back()
        tap("Symboly")
        picture("symbols")
        back()
        tap("Slovníček")
        picture("glossary")
        back()
        tap("Oficiální odpovědi")
        picture("faq")
    }

    @Test
    fun `the search does not need diacritics`() {
        compose.onNodeWithTag("search").performClick()
        compose.waitForIdle()
        picture("search-start")
        compose.onNode(hasSetTextAction()).performTextInput("odvetny utok")
        waitFor { compose.onAllNodes(hasText("Odvetný útok")).fetchSemanticsNodes().isNotEmpty() }
        picture("search")
        compose.onAllNodes(hasText("Odvetný útok"))[0].performClick()
        compose.waitForIdle()
        find("Odvetný útok").assertIsDisplayed()
    }
}
