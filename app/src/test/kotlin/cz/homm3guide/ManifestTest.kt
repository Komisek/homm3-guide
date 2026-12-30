// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide

import android.app.Application
import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class ManifestTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @Test
    fun `the app asks for no permission of the platform`() {
        val info = app.packageManager.getPackageInfo(app.packageName, PackageManager.GET_PERMISSIONS)
        // AndroidX adds one app-private permission for its own receivers; it grants nothing.
        val platform = info.requestedPermissions.orEmpty().filter { it.startsWith("android.permission") }
        assertTrue("unexpected permissions: $platform", platform.isEmpty())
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
