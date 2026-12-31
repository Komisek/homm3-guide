// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.pictures

import android.graphics.Bitmap
import android.graphics.Color
import androidx.test.core.app.ApplicationProvider
import cz.homm3guide.GuideApplication
import java.io.ByteArrayOutputStream
import java.io.File
import org.junit.rules.ExternalResource

/** Puts a small grey picture for every entry of the crop map on the simulated device, as after a complete download. It has to run before the app starts. */
class PicturesOnDevice : ExternalResource() {
    override fun before() {
        val app = ApplicationProvider.getApplicationContext<GuideApplication>()
        val book = app.guide.pictures.book
        val picture = ByteArrayOutputStream().use { out ->
            Bitmap.createBitmap(24, 32, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.GRAY) }.compress(Bitmap.CompressFormat.JPEG, 80, out)
            out.toByteArray()
        }
        val store = PictureStore(File(app.noBackupFilesDir, "pictures/shown"), book)
        for (id in book.pictures.keys) store.save(id) { it.write(picture) }
        for (id in book.web.keys) store.save(id) { it.write(SmallBook.webFile) }
    }
}
