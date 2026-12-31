// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.drawings

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cz.homm3guide.ui.pictures.TILE_BORDER
import cz.homm3guide.ui.pictures.TILE_FIELDS
import cz.homm3guide.ui.pictures.addHexagon
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/** The tools that all our drawings share. Lengths are pixels of the drawing. */
internal open class Pen(protected val scope: DrawScope, private val measurer: TextMeasurer, protected val scheme: ColorScheme) {
    protected val width = scope.size.width
    protected val height = scope.size.height
    protected val line = with(scope) { 1.5.dp.toPx() }
    protected val thick = with(scope) { 4.dp.toPx() }

    // ---------------------------------------------------------------------------------------- words

    private fun measured(value: String, size: TextUnit, color: Color, maxWidth: Float, bold: Boolean, align: TextAlign): TextLayoutResult {
        val style = TextStyle(color = color, fontSize = size, lineHeight = size * 1.15f, textAlign = align, fontWeight = if (bold) FontWeight.SemiBold else FontWeight.Normal)
        return measurer.measure(value, style, constraints = Constraints(maxWidth = maxWidth.toInt().coerceAtLeast(1)))
    }

    private fun put(result: TextLayoutResult, center: Offset, align: TextAlign) {
        val x = if (align == TextAlign.Start) center.x else center.x - result.size.width / 2f
        scope.drawText(result, topLeft = Offset(x, center.y - result.size.height / 2f))
    }

    /** Words in a size that follows the text size of the app. */
    fun words(value: String, center: Offset, size: Float = 12f, color: Color = scheme.onSurface, maxWidth: Float = width, bold: Boolean = false, align: TextAlign = TextAlign.Center) =
        put(measured(value, size.sp, color, maxWidth, bold, align), center, align)

    /** Words of a fixed [size] in pixels. They belong to the drawing and grow only with it. */
    fun label(value: String, center: Offset, size: Float, color: Color = scheme.onSurface, maxWidth: Float = width, bold: Boolean = false, align: TextAlign = TextAlign.Center, back: Color? = null) {
        val result = measured(value, with(scope) { size.toSp() }, color, maxWidth, bold, align)
        if (back != null) {
            val room = Size(result.size.width + size * 0.6f, result.size.height + size * 0.16f)
            scope.drawRoundRect(back, center - Offset(room.width / 2, room.height / 2), room, CornerRadius(size * 0.35f))
        }
        put(result, center, align)
    }

    // ---------------------------------------------------------------------------------------- shapes

    fun box(left: Float, top: Float, w: Float, h: Float, fill: Color, stroke: Color = scheme.outline, corner: Float = 6f) {
        val radius = CornerRadius(with(scope) { corner.dp.toPx() })
        scope.drawRoundRect(fill, Offset(left, top), Size(w, h), radius)
        scope.drawRoundRect(stroke, Offset(left, top), Size(w, h), radius, style = Stroke(line))
    }

    /** A hexagon that stands on its point. */
    fun hexagon(center: Offset, r: Float): Path = Path().apply { addHexagon(center, r) }

    /** The seven fields of a tile: the middle one first, then clockwise from the upper right. */
    fun fields(center: Offset, r: Float): List<Offset> = TILE_FIELDS.map { center + it * r }

    /** The middle of a hex of the Battlefield board. The first row and every second one after it are half a hex further right. */
    fun hex(origin: Offset, r: Float, row: Int, column: Int) = origin + Offset((column + if (row % 2 == 0) 1f else 0.5f) * SQRT3 * r, (1f + 1.5f * row) * r)

    /** The border around neighbouring hexagons that belong together. */
    fun around(centers: List<Offset>, r: Float, color: Color, stroke: Float) {
        for (center in centers) for (side in 0..5) {
            val way = Offset(cos(side * PI / 3).toFloat(), sin(side * PI / 3).toFloat())
            if (centers.any { (it - center - way * (SQRT3 * r)).getDistance() < r / 4 }) continue
            val middle = center + way * (SQRT3 / 2 * r)
            val along = Offset(-way.y, way.x) * (r / 2)
            scope.drawLine(color, middle - along, middle + along, stroke, StrokeCap.Round)
        }
    }

    /** The outline of a whole tile. */
    fun border(center: Offset, r: Float): Path = Path().apply {
        TILE_BORDER.forEachIndexed { index, corner -> (center + corner * r).let { if (index == 0) moveTo(it.x, it.y) else lineTo(it.x, it.y) } }
        close()
    }

    fun tile(center: Offset, r: Float, fill: Color, dashed: Boolean = false) {
        for (field in fields(center, r)) {
            val path = hexagon(field, r)
            scope.drawPath(path, fill)
            val effect = if (dashed) PathEffect.dashPathEffect(floatArrayOf(r / 4, r / 6)) else null
            scope.drawPath(path, scheme.outline, style = Stroke(line, join = StrokeJoin.Round, pathEffect = effect))
        }
    }

    fun pointer(from: Offset, to: Offset) {
        scope.drawLine(scheme.primary, from, to, line)
        scope.drawCircle(scheme.primary, line * 1.8f, to)
    }

    /** An arrow through all [points]. Its tip touches the last one. */
    fun arrow(points: List<Offset>, color: Color, stroke: Float) {
        val end = points.last()
        val way = (end - points[points.size - 2]).let { it / it.getDistance() }
        val neck = end - way * (stroke * 2.6f)
        val side = Offset(-way.y, way.x) * (stroke * 1.9f)
        val shaft = Path().apply { (points.dropLast(1) + neck).forEachIndexed { index, point -> if (index == 0) moveTo(point.x, point.y) else lineTo(point.x, point.y) } }
        scope.drawPath(shaft, color, style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
        val tip = Path().apply {
            moveTo(end.x, end.y)
            for (corner in listOf(neck + side, neck - side)) lineTo(corner.x, corner.y)
            close()
        }
        scope.drawPath(tip, color)
        scope.drawPath(tip, color, style = Stroke(stroke * 0.4f, join = StrokeJoin.Round))
    }

    /** "Not here": a cross over something. */
    fun cross(center: Offset, size: Float, color: Color = scheme.error) {
        val half = size / 2
        scope.drawLine(color, center - Offset(half, half), center + Offset(half, half), size * 0.2f, StrokeCap.Round)
        scope.drawLine(color, center + Offset(-half, half), center + Offset(half, -half), size * 0.2f, StrokeCap.Round)
    }

    /** A cube as seen from above and in front, on a light ring, so that it is found at once on a dark board. */
    fun cube(center: Offset, size: Float, color: Color) {
        scope.drawCircle(Color.White, size * 0.92f, center)
        scope.drawCircle(scheme.primary, size * 0.92f, center, style = Stroke(size * 0.16f))
        val half = size * 0.56f
        fun face(shade: Color, corners: List<Offset>) {
            val path = Path().apply {
                corners.forEachIndexed { index, corner -> (center + corner * half).let { if (index == 0) moveTo(it.x, it.y) else lineTo(it.x, it.y) } }
                close()
            }
            scope.drawPath(path, shade)
            scope.drawPath(path, lerp(color, Color.Black, 0.6f), style = Stroke(size * 0.045f))
        }
        val top = Offset(0f, -1f)
        val right = Offset(0.9f, -0.55f)
        val left = Offset(-0.9f, -0.55f)
        val middle = Offset(0f, -0.1f)
        val down = Offset(0f, 0.98f)
        face(lerp(color, Color.White, 0.35f), listOf(top, right, middle, left))
        face(color, listOf(left, middle, middle + down, left + down))
        face(lerp(color, Color.Black, 0.28f), listOf(middle, right, right + down, middle + down))
    }

    fun image(picture: ImageBitmap, place: Rect) = scope.drawImage(
        picture,
        dstOffset = IntOffset(place.left.roundToInt(), place.top.roundToInt()),
        dstSize = IntSize(place.width.roundToInt(), place.height.roundToInt()),
        filterQuality = FilterQuality.Medium,
    )

    /** One of our pictograms with its middle at [center]. */
    fun icon(painter: Painter, center: Offset, size: Float, tint: Color) = scope.translate(center.x - size / 2, center.y - size / 2) {
        with(painter) { draw(Size(size, size), colorFilter = ColorFilter.tint(tint)) }
    }

    protected companion object {
        const val SQRT3 = 1.7320508f
    }
}

internal val BLACK_CUBE = Color(0xFF2A2A2C)
