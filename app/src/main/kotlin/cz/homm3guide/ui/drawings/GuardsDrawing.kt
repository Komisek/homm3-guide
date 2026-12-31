// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.drawings

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.rememberTextMeasurer
import cz.homm3guide.R
import cz.homm3guide.content.ContentRepository
import cz.homm3guide.content.GameUnit
import cz.homm3guide.content.Lang
import cz.homm3guide.content.Tier
import cz.homm3guide.content.UnitType
import cz.homm3guide.engine.CombatBoard
import cz.homm3guide.engine.Space
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.components.asTitle
import cz.homm3guide.ui.icons.GuideIcons

// The places of Neutral Units in solo and cooperative games, for the guards that were drawn. With the pictures on the device they are the
// cards themselves, without them their types and names.

fun guardsId(units: List<String>): String = "guards/" + units.joinToString("+")

/** The guards behind an id with their places, or null when the board has no place for one of them. */
internal fun ContentRepository.guardPlaces(id: String): Map<Space, GameUnit>? {
    if (!id.startsWith("guards/")) return null
    val units = id.removePrefix("guards/").split('+').map { unit(it) ?: return null }
    return CombatBoard.guards(units).takeIf { it.size == units.size }
}

internal const val GUARDS_RATIO = 1.43f
private const val CARD_RATIO = 0.716f

/** The width of a card as a part of the whole drawing. */
private const val CARD = 0.192f

@Composable
internal fun GuardsDrawing(places: Map<Space, GameUnit>, modifier: Modifier = Modifier, sharp: Boolean = false) {
    val scheme = MaterialTheme.colorScheme
    val measurer = rememberTextMeasurer(cacheSize = 32)
    val lang = LocalGuide.current.lang
    val names = listOf(R.string.diagram_backline, R.string.diagram_front_row, R.string.middle_row).map { stringResource(it) }
    val icons = listOf("boot", "wing", "bow", "feather", "star-bronze", "star-silver", "star-gold", "star-azure").associateWith { rememberVectorPainter(GuideIcons[it]) }
    BoxWithConstraints(modifier) {
        val pictures = places.mapValues { (_, unit) -> drawnPicture(unit.pics.firstOrNull(), maxWidth * CARD * if (sharp) 2f else 1f, CARD_RATIO) }
        Canvas(Modifier.fillMaxSize()) { GuardsPen(DiagramTools(this, measurer, scheme, names, icons), lang).guards(places, pictures) }
    }
}

private class GuardsPen(tools: DiagramTools, private val lang: Lang) : DiagramPen(tools) {
    private val card = Size(CARD * width, CARD * width / CARD_RATIO)

    fun guards(places: Map<Space, GameUnit>, pictures: Map<Space, ImageBitmap?>) {
        val left = 16f * u
        val step = Offset((width - left) / CombatBoard.COLUMNS, 31.6f * u)
        for (row in 0..1) {
            label(names[row], Offset(left * 0.48f, (row + 0.5f) * step.y), 3.4f * u, maxWidth = left * 0.94f)
            for (column in 0 until CombatBoard.COLUMNS) {
                val space = Space(row, column)
                val center = Offset(left + (column + 0.5f) * step.x, row * step.y + card.height / 2 + 0.4f * u)
                val place = Rect(center - Offset(card.width / 2, card.height / 2), card)
                val unit = places[space]
                if (unit == null) empty(place) else guard(unit, place, pictures[space])
            }
        }
        // What comes next towards the other side, so that nobody takes the rows the wrong way round.
        box(left + 0.6f * u, 2 * step.y + 0.6f * u, width - left - 1.2f * u, 5.6f * u, scheme.surfaceContainerHighest, scheme.outlineVariant, 3f)
        label(names[2], Offset((left + width) / 2, 2 * step.y + 3.4f * u), 3.2f * u, scheme.onSurfaceVariant)
    }

    private fun empty(place: Rect) {
        val dashes = PathEffect.dashPathEffect(floatArrayOf(1.4f * u, 1.1f * u))
        scope.drawRoundRect(scheme.outlineVariant, place.topLeft, place.size, CornerRadius(1.2f * u), style = Stroke(0.35f * u, pathEffect = dashes))
    }

    private fun guard(unit: GameUnit, place: Rect, picture: ImageBitmap?) {
        if (picture != null) image(picture, place) else sketch(unit, place)
        // The Initiative is why the unit stands where it stands.
        val plate = Size(11f * u, 5.2f * u)
        val corner = Offset(place.center.x - plate.width / 2, place.bottom - 1.3f * u)
        box(corner.x, corner.y, plate.width, plate.height, scheme.surfaceContainerLowest, scheme.primary, 6f)
        sign("feather", corner + Offset(3.1f * u, plate.height / 2), 3.8f * u, scheme.primary)
        label("${unit.initiative ?: 0}", corner + Offset(7.4f * u, plate.height / 2), 4f * u, bold = true)
    }

    private fun sketch(unit: GameUnit, place: Rect) {
        box(place.left, place.top, place.width, place.height, scheme.tertiaryContainer, scheme.tertiary, 5f)
        val type = when (unit.type) {
            UnitType.FLYING -> "wing"
            UnitType.RANGED -> "bow"
            else -> "boot"
        }
        sign(type, Offset(place.left + place.width * 0.32f, place.top + 5.2f * u), 7f * u, scheme.onTertiaryContainer)
        val (star, color) = when (unit.tier) {
            Tier.SILVER -> "star-silver" to SILVER
            Tier.GOLD -> "star-gold" to GOLD
            Tier.AZURE -> "star-azure" to AZURE
            else -> "star-bronze" to BRONZE
        }
        sign(star, Offset(place.right - place.width * 0.26f, place.top + 5.2f * u), 5.6f * u, color)
        label(unit[lang].asTitle(), Offset(place.center.x, place.top + 14f * u), 3.1f * u, scheme.onTertiaryContainer, place.width * 0.94f, 10f * u, bold = true)
    }
}
