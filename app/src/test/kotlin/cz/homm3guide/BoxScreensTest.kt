// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide

import android.net.Uri
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import cz.homm3guide.content.StorageProfile
import cz.homm3guide.content.UserPlace
import cz.homm3guide.data.ProfileChoice
import cz.homm3guide.data.ProfileFile
import cz.homm3guide.data.Settings
import cz.homm3guide.ui.nav.Tab
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowToast
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

class BoxScreensTest : AppTest() {

    private val settings: Settings get() = guide.data.value!!.settings
    private val places: List<UserPlace> get() = guide.data.value!!.places

    private fun useExample() {
        guide.launch { settings.update { it.copy(profile = ProfileChoice.EXAMPLE, owned = content.products.filter { product -> product.exampleBox != null }.map { product -> product.id }.toSet()) } }
        waitFor { settings.profile == ProfileChoice.EXAMPLE }
    }

    private fun type(label: String, text: String) {
        compose.onNode(hasText(label) and hasSetTextAction()).performTextReplacement(text)
        compose.waitForIdle()
    }

    @Test
    fun `from a box to a tray and the card of a unit`() {
        useExample()
        open(Tab.BOXES)
        picture("boxes-home")
        tap("Krabice 1")
        picture("box-1")
        tap("Jak krabici zabalit")
        picture("box-1-packing")
        tap("Tác s figurkami TM1")
        picture("box-place")
        tap("Ukázat tác s kódy")
        picture("tray")
        tap("F1")
        picture("tray-sheet")
        press("Karta jednotky")
        assertEquals(1, count("Gnolls"))
        back()
        find("Seznam pod ním je seřazený podle kódů").assertExists()
        back()
        back()
        back()
        tap("Krabice 2")
        picture("box-2")
    }

    @Test
    fun `finding a model by its code and a component by its name`() {
        useExample()
        open(Tab.BOXES)
        tap("Najít komponentu")
        picture("find-start")
        compose.onNodeWithTag("query").performTextInput("n8")
        waitFor { count("Nekropole: hrdina I") > 0 }
        picture("find-code")
        press("Nekropole: hrdina I")
        picture("tray-marked")
        find("N8").assertExists()
        back()

        compose.onNodeWithTag("query").performTextReplacement("kostky")
        waitFor { count("Kostky") > 0 }
        picture("find-dice")
        // The place below the name is a link of its own.
        compose.onNode(hasText("Kostky"), useUnmergedTree = true).performClick()
        compose.waitForIdle()
        picture("component-dice")
        find("podle fotky").assertExists()
        tap("3 druhy")
        picture("catalogue-dice")
        find("Attack Dice").assertExists()
        back()
        back()

        compose.onNodeWithTag("query").performTextReplacement("qwertz")
        waitFor { count("Nic se nenašlo", substring = true) > 0 }
    }

    @Test
    fun `places are recorded without a profile, changed and deleted`() {
        guide.launch { settings.update { it.copy(profile = ProfileChoice.NONE) } }
        waitFor { settings.profile == ProfileChoice.NONE }
        open(Tab.BOXES)
        find("Načtěte příklad").assertExists()
        picture("boxes-home-empty")
        tap("Co ještě není zapsané")
        picture("gaps-empty")
        tap("Kostky")
        find("Nikdo nezapsal").assertExists()
        press("Zapsat, kde to je")
        type("Krabice", "Krabice od bot")
        type("Místo v krabici, třeba „malý sáček ve víku“", "sáček nahoře")
        picture("record-place")
        press("Uložit")
        waitFor { places.isNotEmpty() }
        assertEquals(UserPlace("dice", "Krabice od bot", "sáček nahoře"), places.single())
        find("Sáček nahoře").assertExists()
        find("váš záznam").assertExists()
        back()
        back()
        find("Krabice od bot").assertExists()
        tap("Krabice od bot")
        picture("box-recorded")
        tap("Sáček nahoře")
        tap("Změnit váš záznam")
        press("Smazat")
        waitFor { places.isEmpty() }
    }

    @Test
    fun `a place that is typed for one component never gets to another one`() {
        val dice = UserPlace("dice", "Krabice od bot", "sáček nahoře")
        val tokens = UserPlace("tokens", "Zásuvka", "vlevo")
        guide.launch { user.save(dice); user.save(tokens) }
        waitFor { places.size == 2 }
        open(Tab.MORE)
        tap("Profil uložení")
        tap("Krabice od bot › sáček nahoře")
        type("Krabice", "Skříň")
        // Two quick taps: the page still takes the second one, because the sheet is only just opening.
        tap("Zásuvka › vlevo")
        assertEquals("the sheet of the second component starts with its own place", 1, compose.onAllNodes(hasSetTextAction() and hasText("Zásuvka")).fetchSemanticsNodes().size)
        type("Místo v krabici, třeba „malý sáček ve víku“", "vpravo")
        press("Uložit")
        waitFor { places.first { it.family == "tokens" } != tokens }
        assertEquals(setOf(dice, tokens.copy(place = "vpravo")), places.toSet())
    }

    @Test
    fun `the catalogue shows counts, pages and slips`() {
        open(Tab.BOXES)
        tap("Komponenty")
        picture("catalogue")
        press("Inferno")
        picture("catalogue-inferno")
        find("Chyby v průvodci").assertExists()
        find("S. 20").assertExists()
        find("deset figurek").assertExists()
        tap("9 kusů · 10 druhů")
        picture("catalogue-section")
        find("Natištěný počet nesouhlasí").assertExists()
    }

    @Test
    fun `open points and the choice of a profile`() {
        useExample()
        open(Tab.BOXES)
        tap("Co ještě není zapsané")
        picture("gaps")
        find("Kde je počítadlo kol").assertExists()
        back()
        tap("Profil uložení")
        picture("profile")
        compose.onNode(hasText("Načtený profil", substring = true)).assertIsNotEnabled()
        press("Bez profilu")
        waitFor { settings.profile == ProfileChoice.NONE }
    }

    @Test
    fun `a profile goes into a file and comes back`() {
        useExample()
        guide.launch { user.save(UserPlace("dice", "Krabice 1", "sáček nahoře")) }
        waitFor { places.isNotEmpty() }
        open(Tab.BOXES)
        tap("Profil uložení")

        val file = Uri.parse("content://test/profile.json")
        val written = ByteArrayOutputStream()
        shadowOf(compose.activity.contentResolver).registerOutputStream(file, written)
        press("Uložit do souboru")
        chooseFile(file)
        waitFor { written.size() > 0 }
        waitFor { count("Uloženo") > 0 }
        val saved = ProfileFile.parse(written.toString())
        assertNotNull(saved)
        assertEquals("Moje krabice", saved!!.title.cs)
        assertEquals("sáček nahoře", saved.unit(saved.family("dice").single().units.single())!!.title.cs)

        val source = Uri.parse("content://test/other.json")
        shadowOf(compose.activity.contentResolver).registerInputStream(source, ByteArrayInputStream(written.toByteArray()))
        press("Načíst ze souboru")
        chooseFile(source)
        waitFor { settings.profile == ProfileChoice.OWN }
        assertEquals(StorageProfile.PUBLISHED, guide.data.value!!.ownProfile!!.id)
        waitFor { count("Profil načten") > 0 }
        picture("profile-loaded")

        val nonsense = Uri.parse("content://test/nonsense.json")
        shadowOf(compose.activity.contentResolver).registerInputStream(nonsense, ByteArrayInputStream("not a profile".toByteArray()))
        guide.launch { user.save(null as StorageProfile?) }
        waitFor { guide.data.value!!.ownProfile == null }
        press("Načíst ze souboru")
        chooseFile(nonsense)
        waitFor { count("není profil uložení", substring = true) > 0 }
        assertNull(guide.data.value!!.ownProfile)

        guide.fillUp("userDatabase")
        shadowOf(compose.activity.contentResolver).registerInputStream(source, ByteArrayInputStream(written.toByteArray()))
        press("Načíst ze souboru")
        chooseFile(source)
        waitFor { ShadowToast.getTextOfLatestToast().orEmpty().contains("nepodařilo uložit") }
        assertNull(guide.data.value!!.ownProfile)
    }
}
