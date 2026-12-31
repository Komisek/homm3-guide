// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.pictures

import android.graphics.Bitmap
import android.graphics.Matrix
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import java.io.Closeable
import java.io.File
import java.io.IOException

/** A PDF file that can be drawn. Only one thread may use it at a time. */
interface PageDrawer : Closeable {
    val pages: Int

    /** Width and height of a page in points, after the rotation that the page asks for. */
    fun size(page: Int): Pair<Int, Int>

    /** Draws a page with [scale] pixels per point. Its pixel [left], [top] comes to the upper left corner of [into]. */
    fun draw(page: Int, scale: Float, left: Int, top: Int, into: Bitmap)
}

/** Draws with the PDF engine of Android. Pages count from zero. */
class PdfPages(file: File) : PageDrawer {
    private val descriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
    private val renderer = try {
        PdfRenderer(descriptor)
    } catch (error: SecurityException) {
        descriptor.close()
        throw IOException("The document is protected by a password", error)
    } catch (error: IOException) {
        descriptor.close()
        throw error
    }

    // The engine allows only one open page at a time.
    private var open: PdfRenderer.Page? = null

    override val pages: Int get() = renderer.pageCount

    override fun size(page: Int): Pair<Int, Int> = readable { page(page).let { it.width to it.height } }

    override fun draw(page: Int, scale: Float, left: Int, top: Int, into: Bitmap) {
        val place = Matrix().apply {
            setScale(scale, scale)
            postTranslate(-left.toFloat(), -top.toFloat())
        }
        readable { page(page).render(into, null, place, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY) }
    }

    /** The engine reports a damaged page as if the app had used it in a wrong way. */
    private fun <T> readable(use: () -> T): T = try {
        use()
    } catch (error: IllegalStateException) {
        throw IOException("A page cannot be drawn", error)
    } catch (error: IllegalArgumentException) {
        throw IOException("A page cannot be drawn", error)
    }

    private fun page(index: Int): PdfRenderer.Page {
        open?.takeIf { it.index == index }?.let { return it }
        open?.close()
        open = null
        return renderer.openPage(index).also { open = it }
    }

    /** Closes the file as well. */
    override fun close() {
        open?.close()
        open = null
        renderer.close()
    }
}
