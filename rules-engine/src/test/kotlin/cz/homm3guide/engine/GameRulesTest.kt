// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.engine

import cz.homm3guide.content.Cost
import cz.homm3guide.content.Tier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class GameRulesTest {
    private val tables = RuleTables(TestContent.repository.engine)

    @Test
    fun `round types alternate and round 1 pays nothing`() {
        assertEquals(
            listOf(RoundType.NO_INCOME, RoundType.ASTROLOGERS, RoundType.RESOURCE, RoundType.ASTROLOGERS, RoundType.RESOURCE),
            (1..5).map { RoundType.of(it) },
        )
        assertTrue((1..8).all { RoundType.of(it, everyRoundPays = true) == RoundType.RESOURCE })
    }

    @Test
    fun `hand limit and Expert uses follow the level table`() {
        assertEquals(listOf(4, 4, 5, 5, 6, 6, 7), (1..7).map(tables::handLimit))
        assertEquals(listOf(0, 1, 1, 2, 2, 3, 3), (1..7).map(tables::expertUses))
    }

    @Test
    fun `guards follow the field difficulty table`() {
        assertEquals(mapOf(Tier.BRONZE to 2, Tier.SILVER to 1), tables.guards(3, Difficulty.NORMAL))
        assertEquals(mapOf(Tier.BRONZE to 1), tables.guards(1, Difficulty.EASY))
        assertTrue(Difficulty.entries.all { Tier.AZURE in tables.guards(7, it) })
        assertTrue((1..6).all { level -> Difficulty.entries.all { Tier.AZURE !in tables.guards(level, it) } })
    }

    @Test
    fun `two steps make one level`() {
        assertEquals(listOf(1, 1, 2, 2, 3), (0..4).map(Experience::level))
        assertTrue(Experience.isHalfway(3))
        assertEquals(4, Experience.stepsFor(3))
        assertEquals(12, Experience.add(11, 5))
        assertEquals("a scenario can stop Experience at a level", 6, Experience.add(5, 2, maxLevel = 4))
        assertEquals("a Hero above the cap loses nothing", 8, Experience.add(8, 2, maxLevel = 4))
        assertEquals(listOf(2, 3), Experience.levelsReached(1, 4))
        assertEquals(emptyList<Int>(), Experience.levelsReached(2, 3))
    }

    @Test
    fun `experience compares the opponent with the own level`() {
        assertEquals(0, Experience.forVictory(opponentLevel = 2, ownLevel = 3))
        assertEquals(1, Experience.forVictory(opponentLevel = 3, ownLevel = 3))
        assertEquals(2, Experience.forVictory(opponentLevel = 4, ownLevel = 3))
        assertTrue(Experience.isQuickCombat(fieldLevel = 2, heroLevel = 3))
        assertFalse(Experience.isQuickCombat(fieldLevel = 3, heroLevel = 3))
    }

    @Test
    fun `trading uses the printed rates`() {
        val purse = Purse(gold = 13, materials = 3, valuables = 1)
        assertEquals(2, tables.tradesPossible(Resource.GOLD, Resource.VALUABLES, 13))
        assertEquals(Purse(1, 3, 3), tables.trade(purse, Resource.GOLD, Resource.VALUABLES, 2))
        assertEquals(Purse(16, 3, 0), tables.trade(purse, Resource.VALUABLES, Resource.GOLD, 1))
        assertThrows(IllegalArgumentException::class.java) { tables.trade(purse, Resource.GOLD, Resource.VALUABLES, 3) }
        assertNull(tables.rate(Resource.GOLD, Resource.GOLD))
    }

    @Test
    fun `a purse never pays more than it holds`() {
        val purse = Purse(gold = 10, materials = 2)
        assertTrue(purse.canPay(Cost(gold = 10, materials = 2)))
        assertFalse(purse.canPay(Cost(gold = 10, valuables = 1)))
        assertEquals(Purse(2, 0), purse.paid(Cost(gold = 8, materials = 2)))
        assertThrows(IllegalArgumentException::class.java) { purse.paid(Cost(gold = 11)) }
        assertEquals(0, purse.changed(Resource.GOLD, -50).gold)
    }

    @Test
    fun `victory points follow the printed table`() {
        val rows = TestContent.repository.engine.victoryPoints
        val table = ScoreTable(rows)
        val artifacts = rows.indexOfFirst { it.per == 2 }
        assertEquals("five artifacts count as two pairs", 2, table.points(artifacts, 5))
        val mainHero = rows.indexOfFirst { it.points == 4 }
        assertEquals("the enemy Main Hero counts once", 4, table.points(mainHero, 3))
        assertEquals(6, table.total(mapOf(mainHero to 1, artifacts to 4)))
        assertEquals(listOf(0, 2), table.leaders(listOf(mapOf(mainHero to 1), emptyMap(), mapOf(mainHero to 2))))
    }
}
