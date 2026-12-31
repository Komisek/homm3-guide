// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide

import android.content.ClipboardManager
import android.net.Uri
import androidx.compose.ui.test.hasText
import cz.homm3guide.content.Lang
import cz.homm3guide.content.UserPlace
import cz.homm3guide.data.AppLanguage
import cz.homm3guide.data.Backup
import cz.homm3guide.data.LegalText
import cz.homm3guide.data.Settings
import cz.homm3guide.data.TextSize
import cz.homm3guide.data.ThemeMode
import cz.homm3guide.engine.Difficulty
import cz.homm3guide.engine.RulingChoice
import cz.homm3guide.ui.nav.Tab
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowToast
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

class MoreScreensTest : AppTest() {

    private val settings: Settings get() = guide.data.value!!.settings

    @Test
    fun `settings change the app at once`() {
        open(Tab.MORE)
        picture("more-home")
        tap("Nastavení")
        picture("settings")
        tap("Obtížná")
        waitFor { settings.difficulty == Difficulty.HARD }
        tap("Tmavé")
        waitFor { settings.theme == ThemeMode.DARK }
        picture("settings-dark")
        tap("Největší")
        waitFor { settings.textSize == TextSize.LARGEST }
        picture("settings-largest")
        // The second "English" is the one for the texts; the first belongs to the app itself.
        find("Jazyk pravidel")
        press("English")
        waitFor { settings.contentLanguage == Lang.EN }
        open(Tab.RULES)
        find("Combat").assertExists()
        picture("rules-dark-largest")
    }

    @Test
    fun `the app can speak another language than the system`() {
        open(Tab.MORE)
        tap("Nastavení")
        tap("English")
        assertEquals("en", AppLanguage.current(compose.activity))
        // On a real device the system now starts the activity again in the other language.
        RuntimeEnvironment.setQualifiers(ENGLISH)
        compose.activityRule.scenario.recreate()
        waitFor { count("Settings") > 0 }
        picture("settings-english")
        find("Language of the app").assertExists()
    }

    @Test
    fun `products are chosen one by one or with one tap`() {
        open(Tab.MORE)
        find("Zatím nevybráno").assertExists()
        tap("Vaše produkty")
        picture("products")
        tap("Obě kampaně")
        waitFor { settings.owned.size == 11 }
        assertEquals(setOf("naval-battles"), settings.unconfirmed)
        tap("Conflux")
        waitFor { "conflux" !in settings.owned }
        tap("Nemám")
        waitFor { settings.unconfirmed.isEmpty() }
        picture("products-end")
        back()
        find("10 z 12").assertExists()
    }

    @Test
    fun `sources open in the browser`() {
        open(Tab.MORE)
        tap("Zdroje")
        picture("sources")
        find("Adresy dokumentů ověřeny 30. prosince 2026").assertExists()
        for (document in guide.content.sources.documents) find(document.title[Lang.CS]).assertExists()
        find("Neoficiální – další čtení").assertExists()
        picture("sources-end")
        tap("Hra na webu BoardGameGeek")
        assertEquals("https://boardgamegeek.com/boardgame/355326/heroes-of-might-and-magic-iii-the-board-game", openedLink())
    }

    @Test
    fun `a link can be copied, and a missing browser is reported`() {
        open(Tab.MORE)
        tap("O aplikaci")
        tap("Kopírovat odkaz")
        val clipboard = compose.activity.getSystemService(ClipboardManager::class.java)
        assertEquals("https://github.com/Komisek/homm3-guide/issues", clipboard.primaryClip?.getItemAt(0)?.text?.toString())
        // Android 13 and newer confirm it themselves.
        assertEquals(0, ShadowToast.shownToastCount())
        shadowOf(compose.activity.application).checkActivities(true)
        tap("Otevřít v prohlížeči")
        assertEquals("V tomto zařízení není aplikace, která by odkaz otevřela.", ShadowToast.getTextOfLatestToast())
    }

    @Test
    fun `the About page has the required texts`() {
        open(Tab.MORE)
        tap("O aplikaci")
        picture("about")
        find(BuildConfig.VERSION_NAME).assertExists()
        find("Neoficiální fanouškovský průvodce.").assertExists()
        find(ATTRIBUTION).assertExists()
        find("licence MIT, Copyright (c) 2026 Pavel Rypien.").assertExists()
        find("Obrázky karet, žetonů, dílků, desek a figurek: © Archon Studio. Nejsou součástí aplikace.").assertExists()
        for (site in guide.content.pictures.sites) {
            find(site.name).assertExists()
            find(site.note[Lang.CS]).assertExists()
        }
        find("naše vlastní kresby").assertExists()
        find("nejsou to oficiální pravidla").assertExists()
        tap("Celý text licence MIT")
        find("Permission is hereby granted, free of charge, to any person").assertExists()
        find("Scope: this license applies to the source code").assertExists()
        picture("licence")
        back()
        tap("Celý text upozornění")
        find(ATTRIBUTION).assertExists()
        find("belongs to Archon Studio and its licensors").assertExists()
        back()
        tap("Otevřít v prohlížeči")
        assertEquals("https://github.com/Komisek/homm3-guide/issues", openedLink())
        tap("Všechny mají licenci")
        picture("libraries")
        find("androidx.room").assertExists()
        tap("Text licence Apache 2.0")
        find("Apache License Version 2.0, January 2004").assertExists()
    }

    @Test
    @Config(qualifiers = ENGLISH)
    fun `the About page in English`() {
        open(Tab.MORE)
        tap("About the app")
        find(ATTRIBUTION).assertExists()
        assertEquals(1, count(ATTRIBUTION))
        find("App code: MIT License, Copyright (c) 2026 Pavel Rypien.").assertExists()
        find("Game content: all game content, names and material belong to Archon Studio.").assertExists()
        picture("about-english")
    }

    @Test
    fun `every library has the licence that the app names`() {
        val libraries = guide.legal.libraries()
        assertTrue("${libraries.size}", libraries.size > 50)
        // All checked in their published descriptions. A new group needs a look before it is added here.
        val apache = listOf("androidx.", "org.jetbrains", "com.squareup.okio", "com.google.guava")
        assertEquals(emptyList<Any>(), libraries.filter { library -> apache.none { library.group.startsWith(it) } })
        assertEquals(listOf("listenablefuture"), libraries.filter { it.group == "com.google.guava" }.map { it.module })
        for (text in LegalText.entries) assertTrue(text.name, guide.legal.paragraphs(text).size > 5)
    }

    @Test
    fun `everything goes into a file, is deleted and comes back`() {
        guide.launch {
            user.save(UserPlace("dice", "Krabice", "nahoře"))
            user.save("R-02", RulingChoice(text = "u nás jinak"))
            settings.update { it.copy(difficulty = Difficulty.EASY, owned = setOf("core")) }
        }
        waitFor { settings.owned.isNotEmpty() && guide.data.value!!.rulings.isNotEmpty() }
        open(Tab.MORE)
        find("Rozhodnuto u stolu: 1").assertExists()
        tap("Nastavení")
        find("Smazat všechna data")
        picture("settings-data")

        val file = Uri.parse("content://test/data.json")
        val written = ByteArrayOutputStream()
        shadowOf(compose.activity.contentResolver).registerOutputStream(file, written)
        press("Uložit vše do souboru")
        chooseFile(file)
        waitFor { written.size() > 0 }
        assertNotNull(Backup.parse(written.toString()))
        waitFor { count("Uloženo") > 0 }
        compose.mainClock.advanceTimeBy(10_000)

        press("Smazat všechna data")
        picture("reset-ask")
        press("Smazat")
        waitFor { settings == Settings() && guide.data.value!!.places.isEmpty() && guide.data.value!!.rulings.isEmpty() }

        shadowOf(compose.activity.contentResolver).registerInputStream(file, ByteArrayInputStream(written.toByteArray()))
        press("Načíst vše ze souboru")
        chooseFile(file)
        waitFor { count("Nahradit vaše data?") > 0 }
        press("Nahradit")
        waitFor { settings.difficulty == Difficulty.EASY && guide.data.value!!.places.isNotEmpty() }
        assertEquals("u nás jinak", guide.data.value!!.rulings.getValue("R-02").text)
        waitFor { count("Vaše data jsou načtená") > 0 }
    }

    @Test
    fun `all decisions of the table can be dropped at once`() {
        guide.launch { user.save("R-02", RulingChoice(text = "u nás jinak")) }
        waitFor { guide.data.value!!.rulings.isNotEmpty() }
        open(Tab.MORE)
        tap("Sporná místa pravidel")
        tap("Všude zpět k návrhům")
        press("Všude zpět k návrhům")
        waitFor { guide.data.value!!.rulings.isEmpty() }
    }

    private companion object {
        const val ATTRIBUTION = "Unofficial fan-made guide. Heroes of Might & Magic III: The Board Game © Archon Studio; " +
            "Heroes of Might and Magic is a trademark of Ubisoft. Not affiliated."
    }
}
