// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.engine

import cz.homm3guide.content.GameUnit
import cz.homm3guide.content.Tier
import cz.homm3guide.content.UnitType

/** A space of the Combat board, seen from your side: row 0 is the backline of the enemy, row 4 your own. Columns count from the left. */
data class Space(val row: Int, val column: Int) {
    val neighbours: List<Space> get() = listOf(Space(row - 1, column), Space(row, column + 1), Space(row + 1, column), Space(row, column - 1)).filter { it.isOnBoard }

    val isOnBoard: Boolean get() = row in 0 until CombatBoard.ROWS && column in 0 until CombatBoard.COLUMNS
}

/** Who may stand and go where on the board of four columns and five rows. */
object CombatBoard {
    const val ROWS = 5
    const val COLUMNS = 4

    /** Ground and Flying units move this far. */
    const val STEPS = 3

    /**
     * The steps from [start] to every space where a unit may end its move. [cards] are the spaces that other cards take: Ground units go
     * around them, Flying units over them, and nobody stops there.
     */
    fun reach(start: Space, cards: Set<Space>, flies: Boolean): Map<Space, Int> {
        val steps = linkedMapOf(start to 0)
        var edge = listOf(start)
        for (step in 1..STEPS) {
            edge = edge.flatMap { it.neighbours }.distinct().filter { it !in steps && (flies || it !in cards) }
            for (space in edge) steps[space] = step
        }
        return steps - start - cards
    }

    /**
     * The places of Neutral Units in solo and cooperative games (Rulebook page 29): Ranged units in the backline and all others in the front
     * row, each from the left of the player who controls them, by falling Initiative and then by falling tier. Whoever finds no space in the
     * front row goes to the backline. No rule tells where a fifth Ranged unit goes, so it gets no place.
     */
    fun guards(units: List<GameUnit>): Map<Space, GameUnit> {
        val (ranged, others) = units.sortedWith(compareByDescending<GameUnit> { it.initiative ?: 0 }.thenByDescending { it.tier ?: Tier.BRONZE }).partition { it.type == UnitType.RANGED }
        val back = ranged + others.drop(COLUMNS)
        return others.take(COLUMNS).withIndex().associate { (column, unit) -> Space(1, column) to unit } +
            back.take(COLUMNS).withIndex().associate { (column, unit) -> Space(0, column) to unit }
    }
}
