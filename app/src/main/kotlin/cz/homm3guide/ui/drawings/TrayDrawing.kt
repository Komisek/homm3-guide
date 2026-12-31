// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.drawings

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.rememberTextMeasurer
import cz.homm3guide.content.Cavity
import cz.homm3guide.content.ContentRepository
import cz.homm3guide.content.Tray
import cz.homm3guide.ui.LocalGuide

// A tray for the models from above. The picture of the publisher has the codes of the compartments on it. Without it there are only the codes, on
// the places that were measured in that picture.

/** A tray, and the codes of the compartments that stand out. */
internal class TrayPlaces(val tray: Tray, val marked: Set<String>)

/** The id of the drawing of a [tray] in which the compartments with these [codes] stand out. */
fun trayId(tray: String, codes: Collection<String> = emptyList()): String = "tray/$tray/" + codes.joinToString("+").ifEmpty { "-" }

internal fun ContentRepository.trayPlaces(id: String): TrayPlaces? {
    val (tray, codes) = id.split('/').drop(1).takeIf { it.size == 2 } ?: return null
    val found = tray(tray) ?: return null
    val marked = if (codes == "-") emptySet() else codes.split('+').toSet()
    return if (found.cavities.map { it.code }.containsAll(marked)) TrayPlaces(found, marked) else null
}

internal fun ContentRepository.trayRatio(tray: Tray): Float = tray.pic?.let(pictures::ratio) ?: 1.6f

@Composable
internal fun TrayDrawing(places: TrayPlaces, modifier: Modifier = Modifier, sharp: Boolean = false) {
    val scheme = MaterialTheme.colorScheme
    val measurer = rememberTextMeasurer()
    val ratio = LocalGuide.current.content.trayRatio(places.tray)
    BoxWithConstraints(modifier) {
        val back = drawnPicture(places.tray.pic, maxWidth * if (sharp) 2f else 1f, ratio)
        Canvas(Modifier.fillMaxSize()) { TrayPen(this, measurer, scheme).tray(places, back) }
    }
}

private class TrayPen(scope: DrawScope, measurer: TextMeasurer, scheme: ColorScheme) : Pen(scope, measurer, scheme) {
    /** The codes are as large as in the picture. */
    private val radius = height * 0.045f

    private fun spots(cavity: Cavity) = cavity.at.map { (x, y) -> Offset(x / 10_000f * width, y / 10_000f * height) }

    fun tray(places: TrayPlaces, back: ImageBitmap?) {
        val (marked, others) = places.tray.cavities.partition { it.code in places.marked }
        if (back != null) {
            image(back, Rect(0f, 0f, width, height))
            if (marked.isNotEmpty()) shade(marked.flatMap(::spots))
        } else {
            box(line, line, width - 2 * line, height - 2 * line, scheme.surfaceContainerHigh, scheme.outline, 8f)
            for (cavity in others) for (spot in spots(cavity)) {
                val color = factionColor(cavity.group)
                scope.drawCircle(color, radius, spot)
                scope.drawCircle(scheme.outline, radius, spot, style = Stroke(line * 0.7f))
                label(cavity.code, spot, radius * 0.95f, if (color.luminance() > 0.35f) Color.Black else Color.White, bold = true)
            }
        }
        for (cavity in marked) for (spot in spots(cavity)) {
            // The large sign stays inside the drawing, also at its edge.
            val large = radius * 1.75f
            val middle = Offset(spot.x.coerceIn(large + line, width - large - line), spot.y.coerceIn(large + line, height - large - line))
            scope.drawCircle(scheme.primary, large, middle)
            scope.drawCircle(scheme.onPrimary, large, middle, style = Stroke(line * 1.6f))
            label(cavity.code, middle, large * 0.95f, scheme.onPrimary, bold = true)
        }
    }

    /** Everything is a little darker, except around the marked compartments. */
    private fun shade(spots: List<Offset>) {
        val whole = Path().apply { addRect(Rect(0f, 0f, width, height)) }
        val light = spots.fold(Path()) { sum, spot -> sum or Path().apply { addOval(Rect(spot, radius * 4.6f)) } }
        scope.drawPath(whole - light, Color.Black.copy(alpha = 0.45f))
    }
}
