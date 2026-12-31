// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.pictures

import android.graphics.Bitmap
import kotlin.math.abs

/**
 * The coarse look of a picture: the mean brightness of 8 x 8 parts, one hexadecimal digit for each. tools/h3g/look.py calculates the
 * fingerprints of the crop map in the same way. See docs/pictures.md for the measured differences.
 */
object Look {
    private const val CELLS = 8

    /** Two PDF engines draw the same picture with a mean difference of at most 0.45, two different pictures usually differ by about 2. */
    private const val MEAN_LIMIT = 0.6
    private const val CELL_LIMIT = 3

    fun of(bitmap: Bitmap): String {
        val pixels = IntArray(bitmap.width * bitmap.height)
        bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
        return of(pixels, bitmap.width, bitmap.height)
    }

    /** Transparent pixels count as white, the colour of the paper. */
    fun of(pixels: IntArray, width: Int, height: Int): String = buildString {
        for (row in 0 until CELLS) for (column in 0 until CELLS) {
            val rows = part(row, height)
            val columns = part(column, width)
            var sum = 0.0
            for (y in rows) for (x in columns) sum += brightness(pixels[y * width + x])
            append((sum / (rows.count() * columns.count()) / 16).toInt().coerceAtMost(15).digitToChar(16))
        }
    }

    /** The pixels of one of the eight parts of a length, at least one. */
    private fun part(index: Int, length: Int): IntRange {
        val start = length * index / CELLS
        return start until maxOf(start + 1, length * (index + 1) / CELLS)
    }

    private fun brightness(color: Int): Double {
        val alpha = color ushr 24
        fun part(shift: Int) = ((color ushr shift and 0xFF) * alpha + 255 * (255 - alpha)) / 255.0
        return 0.299 * part(16) + 0.587 * part(8) + 0.114 * part(0)
    }

    /** True when both fingerprints can belong to the same picture, although two programs have drawn it. */
    fun isSame(one: String, other: String): Boolean {
        if (one.length != other.length) return false
        val differences = one.zip(other) { a, b -> abs(a.digitToInt(16) - b.digitToInt(16)) }
        return differences.average() <= MEAN_LIMIT && differences.max() <= CELL_LIMIT
    }

    /** One colour only. A picture of a component never looks like that, a page that could not be drawn does. */
    fun isBlank(print: String): Boolean = print.all { it == print.first() }
}
