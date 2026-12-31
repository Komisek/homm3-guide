// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.drawings

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import cz.homm3guide.R
import cz.homm3guide.content.Cite
import cz.homm3guide.ui.icons.GuideIcons

// Schematic drawings of our own. They show positions and names, not the look of the official components.

/** What a diagram works with: the canvas, its words in the language of the app, and its pictograms. */
internal class DiagramTools(val scope: DrawScope, val measurer: TextMeasurer, val scheme: ColorScheme, val names: List<String>, val icons: Map<String, Painter>)

/** One diagram: the words that say the same as the picture, the ratio of width to height, the page it follows, the words and pictograms in it. */
internal class DiagramKind(
    val caption: Int, val ratio: Float, val source: Cite, val names: List<Int> = emptyList(), val icons: List<String> = emptyList(), val draw: DiagramTools.() -> Unit,
)

private val ROWS_FROM_YOU = listOf(R.string.enemy_backline, R.string.enemy_frontline, R.string.middle_row, R.string.your_frontline, R.string.your_backline)

/** The signs on the cards of both sides. */
private val CARDS = listOf("boot", "swords", "people", "bow", "shield")

/** The diagrams by their names. Texts in content/ use them in a line "D name", everything else as "diagram/<name>". */
internal val DIAGRAMS: Map<String, DiagramKind> = mapOf(
    // The game and the map
    "round-track" to DiagramKind(R.string.diagram_round_track, 2.7f, Cite("rulebook", 9), listOf(R.string.round_resource, R.string.round_astrologers, R.string.diagram_no_income)) { RulePen(this).roundTrack() },
    "team-order" to DiagramKind(R.string.diagram_team_order, 4.2f, Cite("astrologers-answer", 3)) { RulePen(this).teamOrder() },
    "tile-anatomy" to DiagramKind(
        R.string.diagram_tile_anatomy, 1.9f, Cite("rulebook", 18),
        listOf(R.string.diagram_difficulty, R.string.diagram_reward, R.string.diagram_blocked, R.string.diagram_barrier, R.string.diagram_code),
    ) { RulePen(this).tileAnatomy() },
    "tile-backs" to DiagramKind(R.string.diagram_tile_backs, 3.3f, Cite("rulebook", 18), listOf(R.string.tile_starting, R.string.tile_far, R.string.tile_near, R.string.tile_center)) { RulePen(this).tileBacks() },
    "placement" to DiagramKind(
        R.string.diagram_placement, 1.9f, Cite("rulebook", 19),
        listOf(R.string.diagram_allowed, R.string.diagram_not_allowed, R.string.diagram_new, R.string.diagram_hero),
    ) { RulePen(this).placement() },
    "movement" to DiagramKind(
        R.string.diagram_movement, 1.9f, Cite("intro-scenario", 11),
        listOf(R.string.diagram_one_point, R.string.diagram_thick_line, R.string.diagram_blocked_field), listOf("helmet", "blocked"),
    ) { RulePen(this).movement() },
    "field-kinds" to DiagramKind(
        R.string.diagram_field_kinds, 2.3f, Cite("rulebook", 19),
        listOf(
            R.string.location_visitable, R.string.diagram_once, R.string.location_flaggable, R.string.diagram_until_taken,
            R.string.location_revisitable, R.string.diagram_every_time,
        ),
        listOf("loop"),
    ) { RulePen(this).fieldKinds() },
    "experience" to DiagramKind(
        R.string.diagram_experience, 1.95f, Cite("rulebook", 32),
        listOf(R.string.diagram_hero_level, R.string.diagram_lower, R.string.diagram_equal, R.string.diagram_higher),
    ) { RulePen(this).experience() },
    // Units and Combat
    "unit-card" to DiagramKind(
        R.string.diagram_unit_card, 1.25f, Cite("rulebook", 26),
        listOf(
            R.string.diagram_type, R.string.diagram_name, R.string.diagram_tier, R.string.attack, R.string.defense, R.string.hp, R.string.initiative,
            R.string.recruitment, R.string.reinforcement, R.string.ability,
        ),
    ) { RulePen(this).unitCard() },
    "combat-board" to DiagramKind(R.string.diagram_combat_board, 1.35f, Cite("rulebook", 29), ROWS_FROM_YOU) { BattlePen(this).combatBoard() },
    "neighbours" to DiagramKind(R.string.diagram_neighbours, 2.4f, Cite("rulebook", 30), listOf(R.string.diagram_adjacent, R.string.diagram_not_adjacent), CARDS + "check") { BattlePen(this).neighbours() },
    "unit-moves" to DiagramKind(R.string.diagram_unit_moves, 1.55f, Cite("rulebook", 27), listOf(R.string.type_ground, R.string.type_flying), CARDS + "wing") { BattlePen(this).unitMoves() },
    "ranged" to DiagramKind(R.string.diagram_ranged, 1.55f, Cite("rulebook", 27), listOf(R.string.diagram_enemy_adjacent, R.string.diagram_nobody_adjacent), CARDS + "attack-die") { BattlePen(this).ranged() },
    "attack" to DiagramKind(
        R.string.diagram_attack, 3.6f, Cite("rulebook", 31),
        listOf(R.string.attack, R.string.diagram_die_result, R.string.defense, R.string.damage), listOf("sword", "attack-die", "shield", "drop"),
    ) { BattlePen(this).attack() },
    "siege" to DiagramKind(
        R.string.diagram_siege, 1.35f, Cite("intro-scenario", 25),
        listOf(
            R.string.attacker_backline, R.string.attacker_frontline, R.string.middle_row, R.string.defender_frontline, R.string.defender_backline,
            R.string.wall, R.string.gate, R.string.arrow_tower,
        ),
        listOf("tower"),
    ) { BattlePen(this).siege() },
    "cover" to DiagramKind(
        R.string.diagram_cover, 1.35f, Cite("intro-scenario", 26),
        listOf(
            R.string.combat_attacker, R.string.combat_defender, R.string.wall, R.string.gate, R.string.diagram_destroyed, R.string.diagram_covered, R.string.diagram_no_cover,
        ),
        CARDS,
    ) { BattlePen(this).cover() },
    "naval-board" to DiagramKind(R.string.diagram_naval_board, 1.35f, Cite("mb-naval", 3), ROWS_FROM_YOU + R.string.diagram_gap, CARDS + "wing") { BattlePen(this).navalBoard() },
    "bank-board" to DiagramKind(R.string.diagram_bank_board, 1.35f, Cite("mb-naval", 6), listOf(R.string.diagram_the_guards, R.string.diagram_your_units), CARDS) { BattlePen(this).bankBoard() },
    "hex-board" to DiagramKind(R.string.diagram_hex_board, 1.49f, Cite("battlefield-rulebook", 8), listOf(R.string.diagram_zone, R.string.diagram_obstacles)) { BattlePen(this).hexBoard() },
    "hex-siege" to DiagramKind(R.string.diagram_hex_siege, 1f, Cite("battlefield-rulebook", 13), listOf(R.string.wall, R.string.gate, R.string.diagram_defender_zone)) { BattlePen(this).hexSiege() },
)

/** The id of a drawing that a text names. The diagrams go by their bare name. */
fun drawingOf(name: String): String = if (name in DIAGRAMS) "diagram/$name" else name

@Composable
internal fun DiagramCanvas(name: String, modifier: Modifier = Modifier) {
    val diagram = DIAGRAMS[name] ?: return
    val names = diagram.names.map { stringResource(it) }
    val icons = diagram.icons.distinct().associateWith { rememberVectorPainter(GuideIcons[it]) }
    val scheme = MaterialTheme.colorScheme
    val measurer = rememberTextMeasurer(cacheSize = 32)
    Canvas(modifier.padding(10.dp)) { diagram.draw(DiagramTools(this, measurer, scheme, names, icons)) }
}

/** The pen of the diagrams. [u] is a hundredth of the width. */
internal open class DiagramPen(tools: DiagramTools) : Pen(tools.scope, tools.measurer, tools.scheme) {
    protected val names = tools.names
    private val icons = tools.icons
    protected val u = width / 100f

    protected fun sign(name: String, center: Offset, size: Float, tint: Color) = icon(icons.getValue(name), center, size, tint)
}

private class RulePen(tools: DiagramTools) : DiagramPen(tools) {

    fun roundTrack() {
        val cell = minOf(width / 8.4f, height / 3.6f)
        val left = (width - cell * 8) / 2
        val top = height / 2 - cell
        words(names[0], Offset(width / 2, top - cell * 0.38f), 13f, scheme.primary, maxHeight = cell * 0.76f, bold = true)
        words(names[1], Offset(width / 2, top + cell * 2.38f), 13f, scheme.tertiary, maxHeight = cell * 0.76f, bold = true)
        val number = common(listOf("16"), 14f, cell * 0.8f, cell * 0.5f, bold = true)
        for (round in 1..16) {
            val x = left + (round - 1) / 2 * cell
            val upper = round % 2 == 1
            val fill = if (round == 1) scheme.surfaceContainerHighest else if (upper) scheme.primaryContainer else scheme.tertiaryContainer
            val y = if (upper) top else top + cell
            box(x + cell * 0.05f, y + cell * 0.05f, cell * 0.9f, cell * 0.9f, fill, corner = 4f)
            words("$round", Offset(x + cell / 2, y + cell * if (round == 1) 0.3f else 0.5f), number, if (upper) scheme.onPrimaryContainer else scheme.onTertiaryContainer, bold = true)
            if (round == 1) words(names[2], Offset(x + cell / 2, y + cell * 0.69f), 7.5f, scheme.onSurfaceVariant, cell * 0.84f, cell * 0.48f)
        }
    }

    fun tileAnatomy() {
        val r = height / 5.6f
        val center = Offset(width / 2, height / 2)
        val all = fields(center, r)
        tile(center, r, scheme.surfaceContainerHighest)
        words("IV", all[6], 14f, maxWidth = r, bold = true)
        words("+", all[1] + Offset(-r * 0.36f, 0f), 15f, maxWidth = r * 0.7f, bold = true)
        scope.drawCircle(scheme.secondary, r * 0.3f, all[1] + Offset(r * 0.26f, 0f))
        words("N7", all[4], 11f, scheme.onSurfaceVariant, r)
        // A Blocked field has a thick border, a barrier is one thick side between two fields.
        scope.drawPath(hexagon(all[2], r * 0.93f), scheme.secondary, style = Stroke(thick, join = StrokeJoin.Round))
        scope.drawLine(scheme.error, center + Offset(0f, r), center + Offset(SQRT3 / 2 * r, r / 2), thick * 1.2f)

        val side = width / 2 - r * 3.1f
        val room = side * 0.92f
        val size = common(names, 12f, room, height * 0.24f)
        words(names[0], Offset(room / 2, height * 0.12f), size, maxWidth = room)
        pointer(Offset(side * 0.95f, height * 0.12f), all[6] + Offset(-r * 0.4f, -r * 0.1f))
        words(names[4], Offset(room / 2, height * 0.86f), size, maxWidth = room)
        pointer(Offset(side * 0.95f, height * 0.86f), all[4] + Offset(-r * 0.45f, 0f))
        val right = width - room / 2
        words(names[1], Offset(right, height * 0.12f), size, maxWidth = room)
        pointer(Offset(width - side * 0.95f, height * 0.12f), all[1] + Offset(r * 0.5f, -r * 0.1f))
        words(names[2], Offset(right, height * 0.5f), size, maxWidth = room)
        pointer(Offset(width - side * 0.95f, height * 0.5f), all[2] + Offset(r * 0.55f, 0f))
        words(names[3], Offset(right, height * 0.88f), size, maxWidth = room)
        pointer(Offset(width - side * 0.95f, height * 0.88f), center + Offset(r * 0.5f, r * 0.82f))
    }

    fun tileBacks() {
        val numerals = listOf("I", "II-III", "IV-V", "VI-VII")
        val fills = listOf(scheme.primaryContainer, scheme.surfaceContainerHighest, scheme.tertiaryContainer, scheme.secondaryContainer)
        val r = minOf(height / 6.6f, width / 4 / 5.6f)
        val number = common(numerals, 13f, r * 2.5f, r * 1.4f, bold = true)
        val size = common(names, 12f, width * 0.24f, height * 0.16f)
        for (i in 0..3) {
            val center = Offset(width * (i + 0.5f) / 4, height * 0.42f)
            tile(center, r, fills[i])
            box(center.x - r * 1.35f, center.y - r * 0.75f, r * 2.7f, r * 1.5f, scheme.surface, corner = 4f)
            words(numerals[i], center, number, maxWidth = r * 2.5f, bold = true)
            words(names[i], Offset(center.x, height * 0.92f), size, maxWidth = width * 0.24f)
        }
    }

    fun placement() {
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
            words(names[if (allowed) 0 else 1], Offset(width * if (allowed) 0.25f else 0.75f, height * 0.95f), 13f, if (allowed) scheme.primary else scheme.error, width * 0.48f, height * 0.14f, bold = true)
        }
    }

    fun unitCard() {
        val h = height * 0.98f
        val w = h * 0.66f
        val left = (width - w) / 2
        val top = (height - h) / 2
        box(left, top, w, h, scheme.surfaceContainerHighest, corner = 10f)
        val bar = h * 0.12f
        box(left + w * 0.2f, top + h * 0.03f, w * 0.6f, bar * 0.8f, scheme.surface, corner = 4f)
        words(names[1], Offset(left + w / 2, top + h * 0.03f + bar * 0.4f), 11f, maxWidth = w * 0.56f, maxHeight = bar * 0.78f)
        scope.drawCircle(scheme.primary, w * 0.07f, Offset(left + w * 0.1f, top + h * 0.078f))
        scope.drawCircle(scheme.secondary, w * 0.07f, Offset(left + w * 0.9f, top + h * 0.078f))
        val stat = h * 0.115f
        val statTop = top + h * 0.17f
        val gap = width * 0.03f
        val room = (left - gap) * 0.96f
        // The names of the two prices are long and stand in one line: they share a size of their own.
        val size = common(names - names[1] - names.subList(7, 9).toSet(), 12f, room, stat)
        val small = common(names.subList(7, 9), 12f, room, stat)
        for (i in 0..3) {
            val y = statTop + i * (stat + h * 0.016f)
            box(left + w * 0.05f, y, w * 0.2f, stat, scheme.primaryContainer, corner = 4f)
            words("${listOf(3, 1, 4, 5)[i]}", Offset(left + w * 0.15f, y + stat / 2), 13f, scheme.onPrimaryContainer, w * 0.18f, stat * 0.96f, bold = true)
            words(names[3 + i], Offset(room / 2, y + stat / 2), size, maxWidth = room)
            scope.drawLine(scheme.outline, Offset(left - gap, y + stat / 2), Offset(left + w * 0.05f, y + stat / 2), line)
        }
        box(left + w * 0.3f, statTop, w * 0.65f, stat * 4 + h * 0.048f, scheme.surfaceContainerLow, corner = 4f)
        val costTop = statTop + stat * 4 + h * 0.07f
        box(left + w * 0.05f, costTop, w * 0.44f, h * 0.1f, scheme.surface, corner = 4f)
        box(left + w * 0.51f, costTop, w * 0.44f, h * 0.1f, scheme.surface, corner = 4f)
        box(left + w * 0.05f, costTop + h * 0.115f, w * 0.9f, h * 0.15f, scheme.surface, corner = 4f)
        val right = left + w + gap
        fun note(value: String, y: Float, from: Float, size: Float) {
            words(value, Offset(width - room / 2, y), size, maxWidth = room)
            scope.drawLine(scheme.outline, Offset(from, y), Offset(right, y), line)
        }
        words(names[0], Offset(room / 2, top + h * 0.078f), size, maxWidth = room)
        scope.drawLine(scheme.outline, Offset(left - gap, top + h * 0.078f), Offset(left + w * 0.04f, top + h * 0.078f), line)
        note(names[2], top + h * 0.078f, left + w * 0.96f, size)
        note(names[8], costTop + h * 0.05f, left + w * 0.95f, small)
        note(names[9], costTop + h * 0.19f, left + w * 0.95f, size)
        words(names[7], Offset(room / 2, costTop + h * 0.05f), small, maxWidth = room)
        scope.drawLine(scheme.outline, Offset(left - gap, costTop + h * 0.05f), Offset(left + w * 0.05f, costTop + h * 0.05f), line)
    }

    fun teamOrder() {
        val r = minOf(height * 0.36f, 9f * u)
        for (turn in 0..3) {
            val center = Offset(width * (turn + 0.5f) / 4, height / 2)
            val isFirstTeam = turn % 2 == 0
            scope.drawCircle(if (isFirstTeam) scheme.primaryContainer else scheme.tertiaryContainer, r, center)
            scope.drawCircle(if (isFirstTeam) scheme.primary else scheme.tertiary, r, center, style = Stroke(line * 1.4f))
            label(if (isFirstTeam) "A" else "B", center, r * 0.95f, if (isFirstTeam) scheme.onPrimaryContainer else scheme.onTertiaryContainer, bold = true)
            if (turn < 3) arrow(listOf(center + Offset(r + 1.5f * u, 0f), center + Offset(width / 4 - r - 1.5f * u, 0f)), scheme.outline, 0.8f * u)
        }
    }

    /** A Hero in the middle of a tile: two steps, a thick line and a Blocked field. */
    fun movement() {
        val r = height / 5.1f
        val center = Offset(r * SQRT3 * 1.55f, height / 2)
        val all = fields(center, r)
        tile(center, r, scheme.surfaceContainerHighest)
        val blocked = Stroke(thick, join = StrokeJoin.Round)
        scope.drawPath(hexagon(all[2], r * 0.92f), scheme.secondary, style = blocked)
        sign("blocked", all[2], r * 0.8f, scheme.secondary)
        // The side between the middle field and the one at the lower left.
        scope.drawLine(scheme.error, center + Offset(0f, r), center + Offset(-SQRT3 / 2 * r, r / 2), thick * 1.3f, StrokeCap.Round)
        cross((all[0] + all[4]) / 2f + Offset(-0.32f, 0.5f) * r, r * 0.42f)
        for ((from, to) in listOf(0 to 5, 5 to 6)) {
            val way = all[to] - all[from]
            arrow(listOf(all[from] + way * if (from == 0) 0.36f else 0.24f, all[from] + way * 0.8f), scheme.primary, r * 0.13f)
        }
        for (field in listOf(5, 6)) coin("1", all[field] + Offset(0f, -r * if (field == 6) 0.05f else -0.46f), r * 0.27f)
        scope.drawCircle(scheme.primary, r * 0.52f, center)
        sign("helmet", center, r * 0.72f, scheme.onPrimary)

        val left = r * SQRT3 * 3.1f + 6f * u
        val words = left + 7f * u
        fun row(index: Int) = Offset(words, height * (0.2f + 0.3f * index))
        names.forEachIndexed { index, name -> label(name, row(index), 3.7f * u, maxWidth = width - words, align = TextAlign.Start) }
        coin("1", Offset(left + 2f * u, row(0).y), 2.4f * u)
        scope.drawLine(scheme.error, Offset(left - 0.5f * u, row(1).y), Offset(left + 4.5f * u, row(1).y), thick * 1.3f, StrokeCap.Round)
        scope.drawPath(hexagon(Offset(left + 2f * u, row(2).y), 2.8f * u), scheme.secondary, style = blocked)
    }

    private fun coin(value: String, center: Offset, r: Float) {
        scope.drawCircle(scheme.primaryContainer, r, center)
        scope.drawCircle(scheme.primary, r, center, style = Stroke(line))
        label(value, center, r * 1.3f, scheme.onPrimaryContainer, bold = true)
    }

    fun fieldKinds() {
        val r = 10.5f * u
        for (kind in 0..2) {
            val center = Offset(width * (kind + 0.5f) / 3, r + 1f * u)
            val field = hexagon(center, r)
            scope.drawPath(field, scheme.surfaceContainerHighest)
            scope.drawPath(field, scheme.outline, style = Stroke(line, join = StrokeJoin.Round))
            when (kind) {
                0 -> cube(center, 8f * u, BLACK_CUBE)
                1 -> cube(center, 8f * u, factionColor("Castle"))
                else -> sign("loop", center, 10f * u, scheme.primary)
            }
            label(names[2 * kind], Offset(center.x, 29f * u), 4f * u, bold = true, maxWidth = 32f * u)
            label(names[2 * kind + 1], Offset(center.x, 35.5f * u), 3.6f * u, scheme.onSurfaceVariant, maxWidth = 32f * u)
        }
    }

    /** Three fields and what they do for the cube on the level track of a Hero of level III. */
    fun experience() {
        label(names[0], Offset(width / 2, 3f * u), 3.9f * u)
        for (index in 0..2) {
            val x = width * (index + 0.5f) / 3
            val field = Offset(x, 15.5f * u)
            scope.drawPath(hexagon(field, 8f * u), scheme.surfaceContainerHighest)
            scope.drawPath(hexagon(field, 8f * u), scheme.outline, style = Stroke(line, join = StrokeJoin.Round))
            label(listOf("II", "III", "IV")[index], field, 6.4f * u, bold = true)
            // Levels III and IV of the Hero card with the half step between them.
            val steps = listOf(Offset(x - 11f * u, 29f * u), Offset(x, 37f * u), Offset(x + 11f * u, 29f * u))
            steps.forEachIndexed { step, center ->
                val half = (if (step == 1) 2.6f else 3.4f) * u
                val isReached = step == index
                box(center.x - half, center.y - half, half * 2, half * 2, if (isReached) scheme.primaryContainer else scheme.surfaceContainerLowest, if (isReached) scheme.primary else scheme.outline, 3f)
                if (step != 1 && !isReached) label(if (step == 0) "III" else "IV", center, 3.2f * u, scheme.onSurfaceVariant)
            }
            cube(steps[index], 4f * u, factionColor("Castle"))
            for (step in 1..index) {
                val way = steps[step] - steps[step - 1]
                val length = way.getDistance()
                arrow(listOf(steps[step - 1] + way * (4.9f * u / length), steps[step] - way * ((if (step == index) 4.3f else 3.9f) * u / length)), scheme.primary, 0.75f * u)
            }
            label(names[index + 1], Offset(x, 46f * u), 4f * u, if (index == 0) scheme.onSurfaceVariant else scheme.primary, bold = true, maxWidth = 32f * u)
        }
    }
}
