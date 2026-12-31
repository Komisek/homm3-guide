// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.pictures

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import cz.homm3guide.content.PictureBook
import java.io.File
import java.io.IOException
import java.io.OutputStream
import java.io.RandomAccessFile
import java.security.MessageDigest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * The pictures on this device, each in a file of its own. The name of a file contains a hash of everything that decides what is
 * in it: the document, the page, the rectangle and the scale. So a new crop map never finds pictures of an old one.
 */
class PictureStore(private val folder: File, private val book: PictureBook) {

    private val files: Map<String, File> = buildMap {
        for ((id, area) in book.pictures) {
            val document = book.documents[area.doc]
            put(id, File(File(folder, document.id), hash(document.sha256, area.page, area.at, area.scale) + JPEG))
        }
        for ((id, picture) in book.web) {
            put(id, File(File(folder, WEB), hash(book.sites[picture.site].files, picture.file, picture.print) + WEBP))
        }
    }
    private val present = MutableStateFlow(emptySet<String>())

    /** The ids of all pictures that can be shown without a network. */
    val available: StateFlow<Set<String>> = present.asStateFlow()

    private fun hash(vararg parts: Any): String =
        MessageDigest.getInstance("SHA-1").digest((listOf(book.format) + parts).joinToString("|").toByteArray()).take(10).joinToString("") { "%02x".format(it) }

    /** Looks what is there. Files of an older crop map and the rests of an interrupted write are deleted. */
    fun refresh() {
        val expected = files.values.toHashSet()
        folder.walkBottomUp().filter { it.isFile && it !in expected }.forEach { it.delete() }
        present.value = files.filterValues { it.length() > 0 }.keys.toSet()
    }

    /** Writes a picture. Others see it only after [publish], and a file with half a picture never gets its final name. */
    fun save(id: String, write: (OutputStream) -> Unit) {
        val file = files.getValue(id)
        file.parentFile?.mkdirs()
        val part = File(file.path + ".part")
        try {
            part.outputStream().buffered().use(write)
            if (!part.renameTo(file)) throw IOException("${part.name} cannot be renamed")
        } finally {
            part.delete()
        }
    }

    fun publish(ids: Collection<String>) = present.update { it + ids }

    fun delete(ids: Collection<String>) {
        present.update { it - ids.toSet() }
        ids.forEach { files[it]?.delete() }
    }

    /** The size of all pictures on this device in bytes. */
    fun size(): Long = folder.walkTopDown().filter { it.isFile }.sumOf { it.length() }

    /**
     * Reads a picture, made smaller when it is at least twice as large as [width] x [height]. Null when it is not there. A damaged file is
     * deleted, so that the picture counts as missing and the next download brings it again.
     */
    fun read(id: String, width: Int, height: Int): Bitmap? {
        val file = files[id] ?: return null
        val bitmap = try {
            if (isWhole(file)) decode(file, width, height) else null
        } catch (_: IOException) {
            // It is not there, or it was deleted in this very moment.
            present.update { it - id }
            return null
        }
        if (bitmap == null) delete(listOf(id))
        return bitmap
    }

    private fun decode(file: File, width: Int, height: Int): Bitmap? {
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.path, options)
        if (options.outWidth <= 0 || options.outHeight <= 0) return null
        var sample = 1
        while (options.outWidth / (sample * 2) >= width && options.outHeight / (sample * 2) >= height) sample *= 2
        return BitmapFactory.decodeFile(file.path, BitmapFactory.Options().apply { inSampleSize = sample })
    }

    /** Android draws a picture that is cut off with a grey rest instead of an error, so the end of the file has to be looked at. */
    private fun isWhole(file: File): Boolean = RandomAccessFile(file, "r").use { data ->
        if (data.length() < 16) return false
        if (file.name.endsWith(WEBP)) {
            data.seek(4)
            // The size of the rest, with the lowest byte first.
            data.length() >= 8 + Integer.toUnsignedLong(Integer.reverseBytes(data.readInt()))
        } else {
            data.seek(data.length() - 2)
            data.readUnsignedShort() == END_OF_JPEG
        }
    }

    private companion object {
        const val WEB = "web"
        const val JPEG = ".jpg"
        const val WEBP = ".webp"
        const val END_OF_JPEG = 0xFFD9
    }
}
