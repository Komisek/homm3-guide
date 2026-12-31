// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cz.homm3guide.R
import kotlin.math.sqrt

// Schematic drawings of our own. They show positions and names, not the look of the official components.

private val SQRT3 = sqrt(3f)

/** The drawings by the id that content/ uses in a line "D id": the caption and the ratio of width to height. */
internal val DIAGRAMS: Map<String, Pair<Int, Float>> = mapOf(
    "round-track" to (R.string.diagram_round_track to 2.7f),
    "tile-anatomy" to (R.string.diagram_tile_anatomy to 1.9f),
    "tile-backs" to (R.string.diagram_tile_backs to 3.3f),
    "placement" to (R.string.diagram_placement to 1.9f),
    "unit-card" to (R.string.diagram_unit_card to 1.25f),
    "combat-board" to (R.string.diagram_combat_board to 1.35f),
    "siege" to (R.string.diagram_siege to 1.35f),
)

/** The drawing with this id, with a caption that says the same in words. */
@Composable
fun Diagram(id: String, modifier: Modifier = Modifier) {
    val (caption, ratio) = DIAGRAMS[id] ?: return
    val description = stringResource(caption)
    val names = labels(id)
    val scheme = MaterialTheme.colorScheme
    val measurer = rememberTextMeasurer()
    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Canvas(
            Modifier.widthIn(max = 520.dp).fillMaxWidth().clip(MaterialTheme.shapes.medium).background(scheme.surfaceContainerLow).padding(10.dp)
                .aspectRatio(ratio).semantics { contentDescription = description },
        ) {
            val pen = Pen(this, measurer, scheme)
            when (id) {
                "round-track" -> pen.roundTrack(names)
                "tile-anatomy" -> pen.tileAnatomy(names)
                "tile-backs" -> pen.tileBacks(names)
                "placement" -> pen.placement(names)
                "unit-card" -> pen.unitCard(names)
                "combat-board" -> pen.combatBoard(names, siege = false)
                "siege" -> pen.combatBoard(names, siege = true)
            }
        }
        Text(description, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant, textAlign = TextAlign.Center)
    }
}

@Composable
private fun labels(id: String): List<String> = when (id) {
    "round-track" -> listOf(R.string.round_resource, R.string.round_astrologers, R.string.diagram_no_income)
    "tile-anatomy" -> listOf(R.string.diagram_difficulty, R.string.diagram_reward, R.string.diagram_blocked, R.string.diagram_barrier, R.string.diagram_code)
    "tile-backs" -> listOf(R.string.tile_starting, R.string.tile_far, R.string.tile_near, R.string.tile_center)
    "placement" -> listOf(R.string.diagram_allowed, R.string.diagram_not_allowed, R.string.diagram_new, R.string.diagram_hero)
    "unit-card" -> listOf(
        R.string.diagram_type, R.string.diagram_name, R.string.diagram_tier, R.string.attack, R.string.defense, R.string.hp, R.string.initiative,
        R.string.recruitment, R.string.reinforcement, R.string.ability,
    )
    "combat-board" -> listOf(R.string.enemy_backline, R.string.enemy_frontline, R.string.middle_row, R.string.your_frontline, R.string.your_backline)
    "siege" -> listOf(
        R.string.attacker_backline, R.string.attacker_frontline, R.string.middle_row, R.string.defender_frontline, R.string.defender_backline,
        R.string.wall, R.string.gate, R.string.arrow_tower,
    )
    else -> emptyList()
}.map { stringResource(it) }

private class Pen(private val scope: DrawScope, private val measurer: TextMeasurer, private val scheme: ColorScheme) {
    private val width = scope.size.width
    private val height = scope.size.height
    private val line = with(scope) { 1.5.dp.toPx() }
    private val thick = with(scope) { 4.dp.toPx() }

    // ---------------------------------------------------------------------------------------- tools

    private fun words(value: String, center: Offset, size: Float = 12f, color: Color = scheme.onSurface, maxWidth: Float = width, bold: Boolean = false, align: TextAlign = TextAlign.Center) {
        val style = TextStyle(color = color, fontSize = size.sp, lineHeight = (size * 1.15f).sp, textAlign = align, fontWeight = if (bold) FontWeight.SemiBold else FontWeight.Normal)
        val result = measurer.measure(value, style, constraints = Constraints(maxWidth = maxWidth.toInt().coerceAtLeast(1)))
        val x = if (align == TextAlign.Start) center.x else center.x - result.size.width / 2f
        scope.drawText(result, topLeft = Offset(x, center.y - result.size.height / 2f))
    }

    private fun box(left: Float, top: Float, w: Float, h: Float, fill: Color, stroke: Color = scheme.outline, corner: Float = 6f) {
        val radius = CornerRadius(with(scope) { corner.dp.toPx() })
        scope.drawRoundRect(fill, Offset(left, top), Size(w, h), radius)
        scope.drawRoundRect(stroke, Offset(left, top), Size(w, h), radius, style = Stroke(line))
    }

    /** A hexagon that stands on its point. */
    private fun hexagon(center: Offset, r: Float): Path = Path().apply {
        val half = r * SQRT3 / 2
        moveTo(center.x, center.y - r)
        lineTo(center.x + half, center.y - r / 2)
        lineTo(center.x + half, center.y + r / 2)
        lineTo(center.x, center.y + r)
        lineTo(center.x - half, center.y + r / 2)
        lineTo(center.x - half, center.y - r / 2)
        close()
    }

    /** The seven fields of a tile: the middle one first, then clockwise from the upper right. */
    private fun fields(center: Offset, r: Float): List<Offset> = listOf(
        center,
        center + Offset(SQRT3 / 2 * r, -1.5f * r),
        center + Offset(SQRT3 * r, 0f),
        center + Offset(SQRT3 / 2 * r, 1.5f * r),
        center + Offset(-SQRT3 / 2 * r, 1.5f * r),
        center + Offset(-SQRT3 * r, 0f),
        center + Offset(-SQRT3 / 2 * r, -1.5f * r),
    )

    private fun tile(center: Offset, r: Float, fill: Color, dashed: Boolean = false) {
        for (field in fields(center, r)) {
            val path = hexagon(field, r)
            scope.drawPath(path, fill)
            val effect = if (dashed) PathEffect.dashPathEffect(floatArrayOf(r / 4, r / 6)) else null
            scope.drawPath(path, scheme.outline, style = Stroke(line, join = StrokeJoin.Round, pathEffect = effect))
        }
    }

    private fun pointer(from: Offset, to: Offset) {
        scope.drawLine(scheme.primary, from, to, line)
        scope.drawCircle(scheme.primary, line * 1.8f, to)
    }

    // ---------------------------------------------------------------------------------------- drawings

    fun roundTrack(names: List<String>) {
        val cell = minOf(width / 8.4f, height / 3.6f)
        val left = (width - cell * 8) / 2
        val top = height / 2 - cell
        words(names[0], Offset(width / 2, top - cell * 0.38f), 13f, scheme.primary, bold = true)
        words(names[1], Offset(width / 2, top + cell * 2.38f), 13f, scheme.tertiary, bold = true)
        for (round in 1..16) {
            val x = left + (round - 1) / 2 * cell
            val upper = round % 2 == 1
            val fill = if (round == 1) scheme.surfaceContainerHighest else if (upper) scheme.primaryContainer else scheme.tertiaryContainer
            val y = if (upper) top else top + cell
            box(x + cell * 0.05f, y + cell * 0.05f, cell * 0.9f, cell * 0.9f, fill, corner = 4f)
            words("$round", Offset(x + cell / 2, y + cell * if (round == 1) 0.34f else 0.5f), 14f, if (upper) scheme.onPrimaryContainer else scheme.onTertiaryContainer, bold = true)
            if (round == 1) words(names[2], Offset(x + cell / 2, y + cell * 0.7f), 7.5f, scheme.onSurfaceVariant, cell * 0.88f)
        }
    }

    fun tileAnatomy(names: List<String>) {
        val r = height / 5.6f
        val center = Offset(width / 2, height / 2)
        val all = fields(center, r)
        tile(center, r, scheme.surfaceContainerHighest)
        words("IV", all[6], 14f, bold = true)
        words("+", all[1] + Offset(-r * 0.36f, 0f), 15f, bold = true)
        scope.drawCircle(scheme.secondary, r * 0.3f, all[1] + Offset(r * 0.26f, 0f))
        words("N7", all[4], 11f, scheme.onSurfaceVariant)
        // A Blocked field has a thick border, a barrier is one thick side between two fields.
        scope.drawPath(hexagon(all[2], r * 0.93f), scheme.secondary, style = Stroke(thick, join = StrokeJoin.Round))
        scope.drawLine(scheme.error, center + Offset(0f, r), center + Offset(SQRT3 / 2 * r, r / 2), thick * 1.2f)

        val side = width / 2 - r * 3.1f
        words(names[0], Offset(side / 2, height * 0.12f), 12f, maxWidth = side)
        pointer(Offset(side * 0.95f, height * 0.12f), all[6] + Offset(-r * 0.4f, -r * 0.1f))
        words(names[4], Offset(side / 2, height * 0.86f), 12f, maxWidth = side)
        pointer(Offset(side * 0.95f, height * 0.86f), all[4] + Offset(-r * 0.45f, 0f))
        val right = width - side / 2
        words(names[1], Offset(right, height * 0.12f), 12f, maxWidth = side)
        pointer(Offset(width - side * 0.95f, height * 0.12f), all[1] + Offset(r * 0.5f, -r * 0.1f))
        words(names[2], Offset(right, height * 0.5f), 12f, maxWidth = side)
        pointer(Offset(width - side * 0.95f, height * 0.5f), all[2] + Offset(r * 0.55f, 0f))
        words(names[3], Offset(right, height * 0.88f), 12f, maxWidth = side)
        pointer(Offset(width - side * 0.95f, height * 0.88f), center + Offset(r * 0.5f, r * 0.82f))
    }

    fun tileBacks(names: List<String>) {
        val numerals = listOf("I", "II-III", "IV-V", "VI-VII")
        val fills = listOf(scheme.primaryContainer, scheme.surfaceContainerHighest, scheme.tertiaryContainer, scheme.secondaryContainer)
        val r = minOf(height / 6.6f, width / 4 / 5.6f)
        for (i in 0..3) {
            val center = Offset(width * (i + 0.5f) / 4, height * 0.42f)
            tile(center, r, fills[i])
            box(center.x - r * 1.35f, center.y - r * 0.75f, r * 2.7f, r * 1.5f, scheme.surface, corner = 4f)
            words(numerals[i], center, 13f, bold = true)
            words(names[i], Offset(center.x, height * 0.93f), 12f, maxWidth = width / 4)
        }
    }

    fun placement(names: List<String>) {
        val r = minOf(width / 2 / 9.6f, height / 10.8f)
        val a = Offset(2.5f * SQRT3, 1.5f) * r
        val b = Offset(0.5f * SQRT3, 4.5f) * r
        for (allowed in listOf(true, false)) {
            val hero = Offset(width * if (allowed) 0.14f else 0.69f, height * 0.5f)
            val new = if (allowed) hero + a - b else hero - b * 0.0f + (b - a) * -1f - a
            tile(hero, r, scheme.primaryContainer)
            tile(hero + a, r, scheme.surfaceContainerHighest)
            tile(new, r, if (allowed) scheme.secondaryContainer else scheme.errorContainer, dashed = true)
            words(names[3], hero, 11f, scheme.onPrimaryContainer, r * 4.6f, bold = true)
            words(names[2], new, 11f, if (allowed) scheme.onSecondaryContainer else scheme.onErrorContainer, r * 4.6f, bold = true)
            words(names[if (allowed) 0 else 1], Offset(width * if (allowed) 0.25f else 0.75f, height * 0.95f), 13f, if (allowed) scheme.primary else scheme.error, bold = true)
        }
    }

    fun unitCard(names: List<String>) {
        val h = height * 0.98f
        val w = h * 0.66f
        val left = (width - w) / 2
        val top = (height - h) / 2
        box(left, top, w, h, scheme.surfaceContainerHighest, corner = 10f)
        val bar = h * 0.12f
        box(left + w * 0.2f, top + h * 0.03f, w * 0.6f, bar * 0.8f, scheme.surface, corner = 4f)
        words(names[1], Offset(left + w / 2, top + h * 0.03f + bar * 0.4f), 11f)
        scope.drawCircle(scheme.primary, w * 0.07f, Offset(left + w * 0.1f, top + h * 0.078f))
        scope.drawCircle(scheme.secondary, w * 0.07f, Offset(left + w * 0.9f, top + h * 0.078f))
        val stat = h * 0.115f
        val statTop = top + h * 0.17f
        val gap = width * 0.03f
        for (i in 0..3) {
            val y = statTop + i * (stat + h * 0.016f)
            box(left + w * 0.05f, y, w * 0.2f, stat, scheme.primaryContainer, corner = 4f)
            words("${listOf(3, 1, 4, 5)[i]}", Offset(left + w * 0.15f, y + stat / 2), 13f, scheme.onPrimaryContainer, bold = true)
            words(names[3 + i], Offset((left - gap) / 2, y + stat / 2), 12f, maxWidth = left - gap)
            scope.drawLine(scheme.outline, Offset(left - gap, y + stat / 2), Offset(left + w * 0.05f, y + stat / 2), line)
        }
        box(left + w * 0.3f, statTop, w * 0.65f, stat * 4 + h * 0.048f, scheme.surfaceContainerLow, corner = 4f)
        val costTop = statTop + stat * 4 + h * 0.07f
        box(left + w * 0.05f, costTop, w * 0.44f, h * 0.1f, scheme.surface, corner = 4f)
        box(left + w * 0.51f, costTop, w * 0.44f, h * 0.1f, scheme.surface, corner = 4f)
        box(left + w * 0.05f, costTop + h * 0.115f, w * 0.9f, h * 0.15f, scheme.surface, corner = 4f)
        val right = left + w + gap
        val room = width - right
        fun note(value: String, y: Float, from: Float) {
            words(value, Offset(right + room / 2, y), 12f, maxWidth = room)
            scope.drawLine(scheme.outline, Offset(from, y), Offset(right, y), line)
        }
        words(names[0], Offset((left - gap) / 2, top + h * 0.078f), 12f, maxWidth = left - gap)
        scope.drawLine(scheme.outline, Offset(left - gap, top + h * 0.078f), Offset(left + w * 0.04f, top + h * 0.078f), line)
        note(names[2], top + h * 0.078f, left + w * 0.96f)
        note(names[8], costTop + h * 0.05f, left + w * 0.95f)
        note(names[9], costTop + h * 0.19f, left + w * 0.95f)
        words(names[7], Offset((left - gap) / 2, costTop + h * 0.05f), 12f, maxWidth = left - gap)
        scope.drawLine(scheme.outline, Offset(left - gap, costTop + h * 0.05f), Offset(left + w * 0.05f, costTop + h * 0.05f), line)
    }

    /** Four columns, five rows. In a siege the middle row holds the Walls and the Gate, and the Arrow Tower lies beside it. */
    fun combatBoard(names: List<String>, siege: Boolean) {
        val cell = height / 5f
        val left = width * if (siege) 0.36f else 0.42f
        val own = scheme.primaryContainer
        val enemy = scheme.tertiaryContainer
        val fills = listOf(enemy, enemy, scheme.surfaceContainerHighest, own, own)
        for (row in 0..4) {
            for (column in 0..3) {
                val isWall = siege && row == 2
                box(left + column * cell + cell * 0.04f, row * cell + cell * 0.04f, cell * 0.92f, cell * 0.92f, if (isWall) scheme.secondaryContainer else fills[row], corner = 4f)
                if (isWall) {
                    val name = if (column == 2) names[6] else names[5]
                    words(name, Offset(left + (column + 0.5f) * cell, (row + 0.5f) * cell), 11f, scheme.onSecondaryContainer, cell * 0.9f, bold = column == 2)
                }
            }
            words(names[row], Offset(left * 0.47f, (row + 0.5f) * cell), 12f, maxWidth = left * 0.92f)
        }
        if (siege) {
            val x = left + 4 * cell + width * 0.02f
            box(x, 3 * cell + cell * 0.1f, cell * 1.02f, cell * 0.92f, scheme.tertiaryContainer, corner = 4f)
            words(names[7], Offset(x + cell * 0.51f, 3.56f * cell), 11f, scheme.onTertiaryContainer, cell * 0.98f, bold = true)
        }
    }
}
