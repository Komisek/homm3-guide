// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide

import android.net.Uri
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import cz.homm3guide.data.AppLanguage
import cz.homm3guide.data.ProfileChoice
import cz.homm3guide.ui.nav.Tab
import org.junit.Assert.assertEquals
import org.junit.Test
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowToast
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

/** The oldest Android that the app supports. It knows neither a language per app nor many newer functions of Java. */
@Config(sdk = [26])
class OldAndroidTest : AppTest() {

    @Test
    fun `the main screens, the search and the files work on Android 8`() {
        for (tab in Tab.entries) open(tab)
        open(Tab.RULES)
        compose.onNodeWithTag("search").performClick()
        compose.onNodeWithTag("query").performTextInput("odvetny utok")
        waitFor { count("Odvetný útok") > 0 }
        picture("old-search")

        open(Tab.BOXES)
        tap("Profil uložení")
        val file = Uri.parse("content://test/profile.json")
        val written = ByteArrayOutputStream()
        shadowOf(compose.activity.contentResolver).registerOutputStream(file, written)
        press("Uložit do souboru")
        chooseFile(file)
        waitFor { written.size() > 0 }
        shadowOf(compose.activity.contentResolver).registerInputStream(file, ByteArrayInputStream(written.toByteArray()))
        press("Načíst ze souboru")
        chooseFile(file)
        waitFor { guide.data.value!!.settings.profile == ProfileChoice.OWN }
    }

    @Test
    fun `the app confirms a copied link on Android 8`() {
        open(Tab.MORE)
        tap("O aplikaci")
        tap("Kopírovat odkaz")
        assertEquals("Zkopírováno", ShadowToast.getTextOfLatestToast())
    }

    @Test
    fun `the app keeps its own language on Android 8`() {
        open(Tab.MORE)
        tap("Nastavení")
        tap("English")
        waitFor { count("Settings") > 0 }
        assertEquals("en", AppLanguage.current(compose.activity))
        picture("old-settings")
        tap("As the system")
        waitFor { count("Nastavení") > 0 }
        assertEquals(null, AppLanguage.current(compose.activity))
    }
}
