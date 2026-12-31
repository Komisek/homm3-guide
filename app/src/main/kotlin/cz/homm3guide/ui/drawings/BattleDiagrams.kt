// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.drawings

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import cz.homm3guide.engine.CombatBoard
import cz.homm3guide.engine.Space

// The diagrams of Combat. The side at the bottom is yours, the side at the top the enemy; in a siege the attacker is at the top. The places
// follow the Rulebook (pages 27 to 31), the Introduction Scenario (pages 12 and 23 to 26), Naval Battles (pages 3 and 6) and the Battlefield
// Rulebook (pages 8, 12 and 13).

internal class BattlePen(tools: DiagramTools) : DiagramPen(tools) {
    /** The colours of a card on the board: the card and the sign on it. */
    private val own = scheme.primary to scheme.onPrimary
    private val enemy = scheme.tertiary to scheme.onTertiary
    private val friend = scheme.secondary to scheme.onSecondary

    /** The Combat board of four columns and five rows. [cell] is the length of a space. */
    private inner class Board(val left: Float, val top: Float, val cell: Float) {
        fun at(space: Space) = Offset(left + (space.column + 0.5f) * cell, top + (space.row + 0.5f) * cell)

        fun space(space: Space, fill: Color, edge: Color = scheme.outline) =
            box(left + (space.column + 0.04f) * cell, top + (space.row + 0.04f) * cell, cell * 0.92f, cell * 0.92f, fill, edge, corner = 4f)

        /** A card stands upright on its space. */
        fun card(space: Space, icon: String, colors: Pair<Color, Color>) {
            val size = Size(cell * 0.6f, cell * 0.8f)
            val center = at(space)
            scope.drawRoundRect(colors.first, center - Offset(size.width / 2, size.height / 2), size, CornerRadius(cell * 0.07f))
            sign(icon, center, cell * 0.46f, colors.second)
        }

        /** A space that is not there, or no longer. */
        fun hole(space: Space, columns: Int = 1) {
            val dashes = PathEffect.dashPathEffect(floatArrayOf(cell * 0.12f, cell * 0.1f))
            scope.drawRoundRect(
                scheme.outline, Offset(left + (space.column + 0.06f) * cell, top + (space.row + 0.06f) * cell), Size(cell * (columns - 0.12f), cell * 0.88f),
                CornerRadius(cell * 0.08f), style = Stroke(line, pathEffect = dashes),
            )
        }
    }

    private val spaces = (0 until CombatBoard.ROWS).flatMap { row -> (0 until CombatBoard.COLUMNS).map { Space(row, it) } }

    /** The rows of the enemy, the middle row and your own rows. */
    private fun rowColor(row: Int) = if (row < 2) scheme.tertiaryContainer else if (row == 2) scheme.surfaceContainerHighest else scheme.primaryContainer

    /** A board as high as the drawing, with the names of its rows on the left. */
    private fun namedBoard(left: Float, isThere: (Space) -> Boolean = { true }): Board {
        val board = Board(left, 0f, height / CombatBoard.ROWS)
        for (space in spaces) if (isThere(space)) board.space(space, rowColor(space.row))
        val size = common(names.take(CombatBoard.ROWS), 12f, left * 0.92f, board.cell * 0.98f)
        for (row in 0 until CombatBoard.ROWS) words(names[row], Offset(left * 0.47f, board.at(Space(row, 0)).y), size, maxWidth = left * 0.92f)
        return board
    }

    fun combatBoard() {
        namedBoard(width * 0.42f)
    }

    /** In a siege the middle row holds the Walls and the Gate, and the Arrow Tower lies beside the board. */
    fun siege() {
        val board = namedBoard(width * 0.3f)
        val size = common(names.subList(5, 7), 11f, board.cell * 0.82f, bold = true)
        for (column in 0 until CombatBoard.COLUMNS) {
            val space = Space(2, column)
            val isGate = column == 2
            board.space(space, scheme.secondaryContainer)
            words(names[if (isGate) 6 else 5], board.at(space), size, scheme.onSecondaryContainer, board.cell * 0.9f, bold = isGate)
        }
        val x = board.left + (CombatBoard.COLUMNS + 0.12f) * board.cell
        val room = minOf(board.cell, width - x)
        box(x, board.cell * 2.04f, room, board.cell * 0.92f, scheme.primaryContainer, scheme.primary, corner = 4f)
        sign("tower", Offset(x + room / 2, board.cell * 2.32f), board.cell * 0.36f, scheme.onPrimaryContainer)
        words(names[7], Offset(x + room / 2, board.cell * 2.7f), 9.5f, scheme.onPrimaryContainer, room * 0.92f, board.cell * 0.46f, bold = true)
    }

    /** One unit, its four neighbours and the four spaces across the corners. */
    fun neighbours() {
        val board = Board(6f * u, 0f, height / 3)
        val middle = Space(1, 1)
        for (row in 0..2) for (column in 0..2) {
            val space = Space(row, column)
            if (space in middle.neighbours) {
                board.space(space, scheme.primaryContainer, scheme.primary)
                sign("check", board.at(space), board.cell * 0.55f, scheme.primary)
            } else {
                board.space(space, scheme.surfaceContainerLowest, scheme.outlineVariant)
                if (space != middle) cross(board.at(space), board.cell * 0.28f)
            }
        }
        board.card(middle, "people", own)
        val x = board.left + 3 * board.cell + 9f * u
        val legend = Board(x, height * 0.2f, 9f * u)
        for (row in 0..1) {
            val center = legend.at(Space(row * 2, 0))
            legend.space(Space(row * 2, 0), if (row == 0) scheme.primaryContainer else scheme.surfaceContainerLowest, if (row == 0) scheme.primary else scheme.outlineVariant)
            if (row == 0) sign("check", center, 5f * u, scheme.primary) else cross(center, 2.6f * u)
            label(names[row], center + Offset(7f * u, 0f), 4.4f * u, maxWidth = width - x - 12f * u, align = TextAlign.Start)
        }
    }

    /** Two boards side by side, each with its [names] above it. */
    private fun pair(): List<Board> {
        val title = height * 0.13f
        val cell = (height - title) / CombatBoard.ROWS
        return listOf(0f, width - CombatBoard.COLUMNS * cell).mapIndexed { index, left ->
            label(names[index], Offset(left + CombatBoard.COLUMNS * cell / 2, title * 0.42f), 4.2f * u, bold = true, maxWidth = CombatBoard.COLUMNS * cell)
            Board(left, title, cell)
        }
    }

    /** The same start for a Ground and a Flying unit, with other cards in their way, and the steps to every space where they may stop. */
    fun unitMoves() {
        val start = Space(3, 1)
        val cards = mapOf(Space(2, 1) to enemy, Space(2, 2) to enemy, Space(3, 2) to friend)
        pair().forEachIndexed { index, board ->
            val flies = index == 1
            val reach = CombatBoard.reach(start, cards.keys, flies)
            for (space in spaces) {
                val steps = reach[space]
                board.space(space, if (steps == null) scheme.surfaceContainerLowest else scheme.primaryContainer, if (steps == null) scheme.outlineVariant else scheme.primary)
                if (steps != null) label("$steps", board.at(space), board.cell * 0.5f, scheme.onPrimaryContainer, bold = true)
            }
            for ((space, colors) in cards) board.card(space, if (colors == enemy) "swords" else "people", colors)
            board.card(start, if (flies) "wing" else "boot", own)
        }
    }

    /** The dice of an attack on a plate: two of them mean the penalty. */
    private fun dice(center: Offset, count: Int, size: Float) {
        val room = Size(size * (count * 1.05f + 0.35f), size * 1.35f)
        box(center.x - room.width / 2, center.y - room.height / 2, room.width, room.height, scheme.surfaceContainerLowest, scheme.error, 4f)
        for (n in 0 until count) sign("attack-die", center + Offset((n - (count - 1) / 2f) * size * 1.05f, 0f), size, scheme.error)
    }

    /** Left: an enemy is adjacent, so all others are out of reach. Right: nobody is, and only the shot from backline to backline is hard. */
    fun ranged() {
        val (near, far) = pair()
        for (board in listOf(near, far)) for (space in spaces) board.space(space, rowColor(space.row).copy(alpha = 0.55f), scheme.outlineVariant)
        val size = near.cell * 0.44f

        val shooter = Space(3, 1)
        val target = Space(3, 2)
        for (space in listOf(target, Space(1, 3), Space(0, 0))) near.card(space, "swords", enemy)
        near.card(shooter, "bow", own)
        for (space in listOf(Space(1, 3), Space(0, 0))) cross(near.at(space), near.cell * 0.62f)
        arrow(listOf(near.at(shooter) + Offset(near.cell * 0.36f, 0f), near.at(target) - Offset(near.cell * 0.28f, 0f)), scheme.error, near.cell * 0.09f)
        dice((near.at(shooter) + near.at(target)) / 2f - Offset(0f, near.cell * 0.82f), 2, size)

        val back = Space(4, 1)
        val targets = listOf(Space(1, 0) to 1, Space(0, 2) to 2)
        for ((space, _) in targets) far.card(space, "swords", enemy)
        for ((space, count) in targets) {
            val way = far.at(space) - far.at(back)
            val length = way.getDistance()
            arrow(listOf(far.at(back) + way * (far.cell * 0.46f / length), far.at(space) - way * (far.cell * 0.5f / length)), scheme.error, far.cell * 0.09f)
            dice(far.at(back) + way * 0.56f, count, size)
        }
        far.card(back, "bow", own)
    }

    /** The parts of an attack as a sum, with the numbers of an example. */
    fun attack() {
        val room = 19f * u
        val gap = (width - 4 * room) / 3
        val values = listOf("3", "+1", "2", "2")
        val signs = listOf("sword", "attack-die", "shield", "drop")
        for (part in 0..3) {
            val isResult = part == 3
            val x = part * (room + gap)
            box(x, 0.5f * u, room, height - u, if (isResult) scheme.errorContainer else scheme.surfaceContainerHighest, if (isResult) scheme.error else scheme.outline)
            val color = if (isResult) scheme.onErrorContainer else scheme.onSurface
            sign(signs[part], Offset(x + room * 0.27f, height * 0.36f), 7.2f * u, if (isResult) scheme.error else scheme.primary)
            label(values[part], Offset(x + room * 0.71f, height * 0.36f), 6.8f * u, color, bold = true)
            label(names[part], Offset(x + room / 2, height * 0.77f), 3.4f * u, color, maxWidth = room)
            if (!isResult) label(listOf("+", "−", "=")[part], Offset(x + room + gap / 2, height / 2), 7f * u, bold = true)
        }
    }

    /** Two shots down two columns. An intact Wall covers the unit behind it. */
    fun cover() {
        val board = Board((width - CombatBoard.COLUMNS * height / CombatBoard.ROWS) / 2, 0f, height / CombatBoard.ROWS)
        for (space in spaces) if (space.row != 2) board.space(space, rowColor(space.row).copy(alpha = 0.55f), scheme.outlineVariant)
        val destroyed = Space(2, 3)
        for (column in 0..2) board.space(Space(2, column), scheme.secondaryContainer)
        board.hole(destroyed)
        for (column in listOf(1, 3)) {
            val color = if (column == 1) scheme.outline else scheme.error
            arrow(listOf(board.at(Space(0, column)) + Offset(0f, board.cell * 0.44f), board.at(Space(3, column)) - Offset(0f, board.cell * 0.44f)), color, board.cell * 0.08f)
            board.card(Space(0, column), "bow", enemy)
            board.card(Space(3, column), "shield", own)
        }
        for (column in 0..3) {
            val isGate = column == 2
            val name = names[if (column == 3) 4 else if (isGate) 3 else 2]
            val back = if (column == 3) scheme.surfaceContainerLow else scheme.secondaryContainer
            label(name, board.at(Space(2, column)), 3.3f * u, if (column == 3) scheme.onSurfaceVariant else scheme.onSecondaryContainer, maxWidth = board.cell * 0.94f, bold = isGate, back = back)
        }
        label(names[5], board.at(Space(4, 1)), 4f * u, scheme.primary, maxWidth = 28f * u, bold = true, back = scheme.surfaceContainerLowest)
        label(names[6], board.at(Space(4, 3)), 4f * u, scheme.error, maxWidth = 28f * u, bold = true, back = scheme.surfaceContainerLowest)
        label(names[0], Offset(board.left * 0.48f, board.cell), 3.8f * u, maxWidth = board.left * 0.94f)
        label(names[1], Offset(board.left * 0.48f, board.cell * 4), 3.8f * u, maxWidth = board.left * 0.94f)
    }

    /** The board without the two spaces in its middle. */
    fun navalBoard() {
        val board = namedBoard(width * 0.42f) { it.row != 2 || it.column !in 1..2 }
        board.hole(Space(2, 1), columns = 2)
        label(names[5], board.at(Space(2, 1)), board.cell * 0.24f, scheme.onSurfaceVariant)
        val walk = listOf(Space(3, 1), Space(3, 0), Space(2, 0), Space(1, 0)).map(board::at)
        arrow(walk.dropLast(1) + (walk.last() + Offset(0f, board.cell * 0.2f)), scheme.primary, board.cell * 0.08f)
        arrow(listOf(board.at(Space(3, 2)), board.at(Space(1, 2)) + Offset(0f, board.cell * 0.2f)), scheme.primary, board.cell * 0.08f)
        board.card(Space(3, 1), "boot", own)
        board.card(Space(3, 2), "wing", own)
    }

    /** A Creature Bank: guards in the corners, your units in the middle. */
    fun bankBoard() {
        val board = Board(width * 0.42f, 0f, height / CombatBoard.ROWS)
        for (space in spaces) {
            val isCorner = space.row % 4 == 0 && space.column % 3 == 0
            val isCentral = space.row in 1..3 && space.column in 1..2
            board.space(space, if (isCorner) scheme.tertiaryContainer else if (isCentral) scheme.primaryContainer else scheme.surfaceContainerLowest, if (isCorner || isCentral) scheme.outline else scheme.outlineVariant)
            if (isCorner) board.card(space, "swords", enemy)
            // At most five units: one of the six spaces stays free.
            if (isCentral && space != Space(3, 2)) board.card(space, "people", own)
        }
        for ((row, colors) in listOf(1 to enemy, 3 to own)) {
            val y = board.cell * (row + 0.5f)
            box(0f, y - 2.6f * u, 5.2f * u, 5.2f * u, colors.first, colors.first, 3f)
            label(names[row / 2], Offset(7.5f * u, y), 4f * u, maxWidth = board.left - 9f * u, align = TextAlign.Start)
        }
    }

    // ---------------------------------------------------------------------------------------- the Battlefield board

    private fun hexField(center: Offset, r: Float, fill: Color, edge: Color = scheme.outlineVariant) {
        val path = hexagon(center, r)
        scope.drawPath(path, fill)
        scope.drawPath(path, edge, style = Stroke(line * 0.7f, join = StrokeJoin.Round))
    }

    /** The whole board. The obstacles keep away from each other and from the zones. */
    fun hexBoard() {
        val r = width / (SQRT3 * (HEX_COLUMNS + 0.5f)) * 0.995f
        for (row in 0 until HEX_ROWS) for (column in 0 until HEX_COLUMNS) {
            val isZone = column < ZONE || column >= HEX_COLUMNS - ZONE
            hexField(hex(Offset.Zero, r, row, column), r, if (isZone) scheme.outlineVariant else scheme.surfaceContainerLowest, if (isZone) scheme.outline else scheme.outlineVariant)
        }
        for (obstacle in OBSTACLES) {
            val centers = obstacle.map { (row, column) -> hex(Offset.Zero, r, row, column) }
            for (center in centers) hexField(center, r, scheme.secondaryContainer, scheme.secondary)
            around(centers, r, scheme.secondary, line * 1.6f)
        }
        val y = height - 2.2f * u
        label(names[0], Offset(17f * u, y), 3.7f * u, maxWidth = 36f * u)
        label(names[1], Offset(width / 2, y), 3.7f * u, scheme.secondary, bold = true, maxWidth = 28f * u)
        label(names[0], Offset(width - 17f * u, y), 3.7f * u, maxWidth = 36f * u)
    }

    /** The side of the defender: the tokens of the two outer Walls cover two hexes, those of the inner Walls one and the Gate four. */
    fun hexSiege() {
        val shown = 8
        val first = HEX_COLUMNS - shown
        val r = width / (SQRT3 * (shown + 0.5f)) * 0.995f
        fun center(row: Int, column: Int) = hex(Offset.Zero, r, row, column - first)
        for (row in 0 until HEX_ROWS) for (column in first until HEX_COLUMNS) {
            val isZone = column >= HEX_COLUMNS - ZONE
            hexField(center(row, column), r, if (isZone) scheme.primaryContainer else scheme.surfaceContainerLowest, if (isZone) scheme.primary else scheme.outlineVariant)
        }
        val front = HEX_COLUMNS - ZONE - 1
        val tokens = listOf(
            listOf(0 to front, 1 to front), listOf(2 to front), listOf(3 to front, 4 to front, 4 to front - 1, 5 to front), listOf(6 to front), listOf(7 to front, 8 to front),
        )
        tokens.forEachIndexed { index, token ->
            val isGate = index == 2
            val centers = token.map { (row, column) -> center(row, column) }
            for (place in centers) hexField(place, r, if (isGate) scheme.tertiaryContainer else scheme.secondaryContainer, scheme.outlineVariant)
            around(centers, r, if (isGate) scheme.tertiary else scheme.secondary, line * 1.8f)
            // In the middle of the Gate, and in one hex of a Wall: the outer one, where there are two.
            val place = if (isGate) centers.reduce { sum, place -> sum + place } / centers.size.toFloat() else centers[if (index == tokens.lastIndex) 1 else 0]
            label(names[if (isGate) 1 else 0], place, 3.1f * u, if (isGate) scheme.onTertiaryContainer else scheme.onSecondaryContainer, bold = isGate)
        }
        label(names[2], Offset(width - 17f * u, height - 2.6f * u), 3.7f * u, scheme.primary, maxWidth = 36f * u, bold = true)
    }

    private companion object {
        /** Obstacle tokens cover one to five hexes. Rows and columns count from 0. */
        val OBSTACLES = listOf(listOf(1 to 4, 1 to 5), listOf(4 to 7, 4 to 8, 5 to 8), listOf(7 to 4), listOf(1 to 9))
    }
}

/** The Battlefield board, and how many hexes at both ends of a row belong to a deployment zone. */
internal const val HEX_ROWS = 9
internal const val HEX_COLUMNS = 13
internal const val ZONE = 2
