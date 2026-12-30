// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide

import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import cz.homm3guide.engine.ScenarioOutcome
import cz.homm3guide.ui.nav.Tab
import org.junit.Assert.assertEquals
import org.junit.Test

class ScenarioScreensTest : AppTest() {

    @Test
    fun `the list can be narrowed down to one scenario`() {
        open(Tab.SCENARIOS)
        picture("scenarios")
        compose.onNode(hasSetTextAction()).performTextInput("brave new")
        find("1 scénář").assertExists()
        tap("Brave New World")
        picture("scenario")
        find("Mapa").assertExists()
        picture("scenario-map")
        find("Začátek hry").assertExists()
        picture("scenario-start")
    }

    @Test
    fun `a campaign remembers its results`() {
        open(Tab.SCENARIOS)
        tap("Kampaně")
        picture("campaigns")
        compose.onAllNodes(hasText("vyhráno 0 z 3", substring = true))[0].performClick()
        compose.waitForIdle()
        compose.onAllNodes(hasText("Zapsat výsledek"))[0].performClick()
        compose.waitForIdle()
        picture("campaign-result")
        compose.onNodeWithText("Vyhráno").performClick()
        compose.onNodeWithText("Uložit").performClick()
        waitFor { guide.data.value!!.campaigns.isNotEmpty() }
        assertEquals(ScenarioOutcome.WON, guide.data.value!!.campaigns.values.single().entries.values.single().outcome)
        find("vyhráno 1 z 3").assertExists()
        picture("campaign")
    }

    @Test
    fun `the special modes have their own pages`() {
        open(Tab.SCENARIOS)
        tap("Úvodní scénář")
        picture("tutorial")
        find("První kolo").assertExists()
        picture("tutorial-round")
        back()
        tap("Battlefield")
        picture("battlefield")
        back()
        tap("Turnaj")
        picture("tournament")
    }
}
