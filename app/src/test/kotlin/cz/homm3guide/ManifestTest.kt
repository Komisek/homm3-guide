// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide

import android.app.Application
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.xmlpull.v1.XmlPullParser

@RunWith(RobolectricTestRunner::class)
class ManifestTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @Test
    fun `the app may only use the network, for the pictures, and nothing else`() {
        val info = app.packageManager.getPackageInfo(app.packageName, PackageManager.GET_PERMISSIONS)
        // AndroidX adds one app-private permission for its own receivers; it grants nothing.
        val platform = info.requestedPermissions.orEmpty().filter { it.startsWith("android.permission") }
        assertEquals(setOf("android.permission.INTERNET", "android.permission.ACCESS_NETWORK_STATE"), platform.toSet())
        assertEquals("unencrypted connections", 0, app.applicationInfo.flags and ApplicationInfo.FLAG_USES_CLEARTEXT_TRAFFIC)
    }

    @Test
    fun `a backup of the system takes the data of the user and nothing else`() {
        for (rules in listOf(R.xml.backup_rules, R.xml.data_extraction_rules)) {
            val taken = mutableSetOf<Pair<String, String>>()
            app.resources.getXml(rules).use { xml ->
                while (xml.next() != XmlPullParser.END_DOCUMENT) {
                    if (xml.eventType != XmlPullParser.START_TAG) continue
                    assertNotEquals("exclude", xml.name)
                    if (xml.name == "include") taken += xml.getAttributeValue(null, "domain") to xml.getAttributeValue(null, "path")
                }
            }
            // The pictures lie in the folder for files that belong to no backup. PictureScreensTest looks there.
            assertEquals(setOf("database" to "guide-user.db", "file" to "datastore/"), taken)
        }
    }

    @Test
    fun `the attribution sentence is exact`() {
        assertEquals(
            "Unofficial fan-made guide. Heroes of Might & Magic III: The Board Game © Archon Studio; " +
                "Heroes of Might and Magic is a trademark of Ubisoft. Not affiliated.",
            app.getString(R.string.attribution),
        )
    }

    @Test
    @Config(qualifiers = "cs")
    fun `the attribution stays English in the Czech app`() {
        assertEquals("Průvodce HoMM3 deskovkou (neoficiální)", app.getString(R.string.app_name))
        assertTrue(app.getString(R.string.attribution).startsWith("Unofficial fan-made guide."))
    }
}
