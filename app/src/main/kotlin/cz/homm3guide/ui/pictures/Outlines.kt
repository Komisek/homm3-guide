// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.pictures

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import cz.homm3guide.content.PictureShape
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/** Half the width of a hexagon that stands on its point, for a radius of one. */
const val HALF_HEX = 0.8660254f

/** The middles of the seven fields of a map tile in field radii: the middle field first, then clockwise from the upper right. */
val TILE_FIELDS: List<Offset> = listOf(
    Offset.Zero,
    Offset(HALF_HEX, -1.5f), Offset(2 * HALF_HEX, 0f), Offset(HALF_HEX, 1.5f),
    Offset(-HALF_HEX, 1.5f), Offset(-2 * HALF_HEX, 0f), Offset(-HALF_HEX, -1.5f),
)

/** Width and height of a tile in field radii. */
val TILE_SIZE = Size(3 * sqrt(3f), 5f)

/** The 18 corners of a tile in field radii, clockwise. Each of the six outer fields adds three of them. */
val TILE_BORDER: List<Offset> = (0..5).flatMap { index ->
    val direction = index * 60 - 60
    listOf(-90, -30, 30).map { TILE_FIELDS[index + 1] + corner(direction + it) }
}

private fun corner(degrees: Int): Offset = Math.toRadians(degrees.toDouble()).let { Offset(cos(it).toFloat(), sin(it).toFloat()) }

/** Adds a hexagon that stands on its point. [rx] and [ry] are its radius across and down, which only differ in a squeezed picture. */
fun Path.addHexagon(center: Offset, rx: Float, ry: Float = rx) {
    val half = rx * HALF_HEX
    moveTo(center.x, center.y - ry)
    lineTo(center.x + half, center.y - ry / 2)
    lineTo(center.x + half, center.y + ry / 2)
    lineTo(center.x, center.y + ry)
    lineTo(center.x - half, center.y + ry / 2)
    lineTo(center.x - half, center.y - ry / 2)
    close()
}

/** A hair smaller than the tile itself, so that no white edge of the page is seen. */
private const val INSET = 0.985f

private val TileOutline = GenericShape { size, _ ->
    val rx = size.width / TILE_SIZE.width * INSET
    val ry = size.height / TILE_SIZE.height * INSET
    TILE_BORDER.forEachIndexed { index, corner ->
        val x = size.width / 2 + corner.x * rx
        val y = size.height / 2 + corner.y * ry
        if (index == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

private val PointedHexOutline = GenericShape { size, _ -> addHexagon(Offset(size.width / 2, size.height / 2), size.width / 2 / HALF_HEX, size.height / 2) }

private val FlatHexOutline = GenericShape { size, _ ->
    moveTo(0f, size.height / 2)
    lineTo(size.width / 4, 0f)
    lineTo(size.width * 3 / 4, 0f)
    lineTo(size.width, size.height / 2)
    lineTo(size.width * 3 / 4, size.height)
    lineTo(size.width / 4, size.height)
    close()
}

/** The outline of a cut-out part. [ratio] is its width divided by its height. */
fun PictureShape.outline(ratio: Float): Shape = when (this) {
    PictureShape.RECT -> RoundedCornerShape(4)
    PictureShape.FREE -> RoundedCornerShape(6)
    PictureShape.CIRCLE -> CircleShape
    PictureShape.TILE -> TileOutline
    PictureShape.HEX -> if (ratio < 1) PointedHexOutline else FlatHexOutline
}
