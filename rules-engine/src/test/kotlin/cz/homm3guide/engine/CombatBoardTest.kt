// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.engine

import cz.homm3guide.content.UnitType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CombatBoardTest {
    private val content = TestContent.repository
    private val start = Space(3, 1)

    private fun guards(vararg names: String) =
        CombatBoard.guards(names.map { content.unit("core/neutral/$it")!! }).map { (space, unit) -> space to unit.id.substringAfterLast('/') }.toMap()

    @Test
    fun `only the spaces above, below, left and right are neighbours`() {
        assertEquals(setOf(Space(2, 1), Space(4, 1), Space(3, 0), Space(3, 2)), start.neighbours.toSet())
        assertEquals(setOf(Space(1, 0), Space(0, 1)), Space(0, 0).neighbours.toSet())
        assertFalse(Space(5, 0).isOnBoard || Space(0, 4).isOnBoard || Space(-1, 0).isOnBoard)
    }

    @Test
    fun `an empty board lets a unit go up to three spaces`() {
        val reach = CombatBoard.reach(start, emptySet(), flies = false)
        assertEquals(reach, CombatBoard.reach(start, emptySet(), flies = true))
        assertEquals(3, reach[Space(0, 1)])
        assertEquals(3, reach[Space(2, 3)])
        assertFalse(start in reach || Space(0, 0) in reach)
        assertTrue(reach.all { (space, steps) -> steps == kotlin.math.abs(space.row - start.row) + kotlin.math.abs(space.column - start.column) })
    }

    @Test
    fun `Ground units go around other cards and Flying units over them`() {
        val cards = setOf(Space(2, 0), Space(2, 1), Space(2, 2))
        val ground = CombatBoard.reach(start, cards, flies = false)
        val flying = CombatBoard.reach(start, cards, flies = true)
        assertEquals(3, ground[Space(2, 3)])
        assertFalse(ground.keys.any { it.row < 2 })
        assertEquals(2, flying[Space(1, 1)])
        assertEquals(3, flying[Space(0, 1)])
        assertTrue((ground.keys + flying.keys).none { it in cards })
    }

    @Test
    fun `the guards stand as in the Rulebook`() {
        // The highest Initiative first, from the left, and on a tie the higher tier.
        assertEquals(
            mapOf(Space(1, 0) to "griffins", Space(1, 1) to "trolls", Space(1, 2) to "nomads", Space(0, 0) to "medusas"),
            guards("nomads", "medusas", "trolls", "griffins"),
        )
        assertEquals(mapOf(Space(0, 0) to "sharpshooters", Space(0, 1) to "liches"), guards("liches", "sharpshooters"))
    }

    @Test
    fun `a full front row goes on in the backline`() {
        assertEquals(
            mapOf(Space(1, 0) to "azure-dragons", Space(1, 1) to "archangels", Space(1, 2) to "champions", Space(1, 3) to "trolls", Space(0, 0) to "peasants"),
            guards("peasants", "trolls", "archangels", "azure-dragons", "champions"),
        )
        assertEquals("peasants", guards("peasants", "trolls", "archangels", "azure-dragons", "champions", "marksmen")[Space(0, 1)])
    }

    @Test
    fun `all guards of the table find a space, whatever types they are`() {
        val tables = RuleTables(content.engine)
        val most = (1..7).maxOf { level -> Difficulty.entries.maxOf { tables.guards(level, it).values.sum() } }
        val (ranged, others) = content.units.filter { it.id.startsWith("core/neutral/") }.partition { it.type == UnitType.RANGED }
        for (count in 0..minOf(most, CombatBoard.COLUMNS)) {
            val units = ranged.take(count) + others.take(most - count)
            assertEquals(units.toSet(), CombatBoard.guards(units).values.toSet())
        }
    }
}
