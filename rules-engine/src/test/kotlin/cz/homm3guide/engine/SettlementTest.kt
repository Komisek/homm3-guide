// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.engine

import cz.homm3guide.content.Tier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SettlementTest {
    private val session = GameSession(
        id = "test",
        startedAt = 0,
        title = "Test",
        config = SetupConfig(seats = listOf(Seat("A"), Seat("B"))),
        players = listOf(player("A", level = 2, gold = 12), player("B", level = 4, gold = 3)),
    )

    private fun player(name: String, level: Int, gold: Int) =
        PlayerState(name, experience = Experience.stepsFor(level), pool = Purse(gold = gold)).withUnit("Pikemen", null).withUnit("Griffins", null, pack = true)

    /** The armies of both players as they are in the trackers. */
    private fun combat(opponent: Opponent, change: CombatState.() -> CombatState = { this }): CombatState {
        val defender = if (opponent == Opponent.HERO) 1 else null
        val start = CombatState(opponent, attacker = 0, defender = defender, fieldLevel = 3, started = true)
        val armies = listOfNotNull(Side.ATTACKER to 0, defender?.let { Side.DEFENDER to it })
        return armies.fold(start) { state, (side, seat) ->
            session.players[seat].army.fold(state) { now, unit -> now.with(Fighter(0, side, unit.name, armyKey = unit.key, tier = Tier.BRONZE, pack = unit.pack)) }
        }.change()
    }

    private fun CombatState.ended(way: EndWay, winner: Side? = null) = copy(ending = CombatEnding(way, winner))

    @Test
    fun `nothing is settled before the end`() {
        assertTrue(Settlement.of(session, combat(Opponent.NEUTRAL)).isEmpty())
    }

    @Test
    fun `guards give experience by their level and further rounds cost movement`() {
        val won = combat(Opponent.NEUTRAL) { copy(round = 3) }.ended(EndWay.DEFEAT, Side.ATTACKER)
        val result = Settlement.of(session, won).single()
        assertEquals(2, result.experience)
        assertEquals(2, result.moves)
        val after = session.settled(result, Leader.MAIN).players[0]
        assertEquals(3, after.level)
        assertEquals(1, after.moves)
        assertEquals("equal level", 1, Settlement.of(session, won.copy(fieldLevel = 2)).single().experience)
        assertEquals("a Secondary Hero gains nothing", 0, Settlement.of(session, won.copy(attackerLeader = Leader.SECONDARY)).single().experience)
        assertEquals("lost against guards", 0, Settlement.of(session, won.ended(EndWay.DEFEAT, Side.DEFENDER)).single().gold)
    }

    @Test
    fun `Azure guards lead to level 7, as far as the scenario allows`() {
        val won = combat(Opponent.NEUTRAL) { with(Fighter(0, Side.DEFENDER, "Azure Dragons", tier = Tier.AZURE)) }.ended(EndWay.DEFEAT, Side.ATTACKER)
        val result = Settlement.of(session, won).single()
        assertTrue(result.straightToLevel7)
        assertEquals(7, session.settled(result, Leader.MAIN).players[0].level)
        assertEquals(5, session.copy(maxLevel = 5).settled(result, Leader.MAIN).players[0].level)
    }

    @Test
    fun `a beaten Main Hero pays the winner and gets Negative Morale`() {
        val lost = combat(Opponent.HERO).ended(EndWay.DEFEAT, Side.ATTACKER)
        val (winner, loser) = Settlement.of(session, lost)
        assertEquals("the enemy has a higher level", 2, winner.experience)
        assertEquals("nobody pays more than there is", 3, winner.gold)
        assertEquals(-3, loser.gold)
        assertTrue(loser.negativeMorale)
        val after = session.settled(winner, Leader.MAIN).settled(loser, Leader.MAIN)
        assertEquals(listOf(15, 0), after.players.map { it.pool.gold })
        assertEquals(Morale.NEGATIVE, after.players[1].morale)
    }

    @Test
    fun `an army without its Main Hero is worth nothing`() {
        for (leader in listOf(Leader.SECONDARY, Leader.NOBODY)) {
            val (winner, loser) = Settlement.of(session, combat(Opponent.HERO) { copy(siege = true, defenderLeader = leader) }.ended(EndWay.DEFEAT, Side.ATTACKER))
            assertTrue(winner.changesNothing)
            assertEquals("a beaten Secondary Hero is lost", leader == Leader.SECONDARY, loser.secondaryHeroLeaves)
            assertTrue("nothing else", loser.copy(secondaryHeroLeaves = false).changesNothing)
        }
    }

    @Test
    fun `a surrender costs 10 Gold and is no victory`() {
        val (loser, winner) = Settlement.of(session, combat(Opponent.HERO).ended(EndWay.SURRENDER, Side.DEFENDER))
        assertEquals(-10, loser.gold)
        assertEquals(10, winner.gold)
        assertEquals(0, winner.experience)
        assertTrue(!loser.negativeMorale)
    }

    @Test
    fun `a retreat from guards only costs what was paid before`() {
        val retreat = combat(Opponent.NEUTRAL) { copy(round = 2) }.ended(EndWay.RETREAT)
        val result = Settlement.of(session, retreat).single()
        assertEquals(1, result.moves)
        assertEquals(0, result.experience)
        val second = session.player(0) { it.withSecondaryHero(true) }
        val after = second.settled(result, Leader.SECONDARY).players[0]
        assertEquals("the points of the Hero who fought", listOf(3, 1), listOf(after.moves, after.secondaryMoves))
    }

    @Test
    fun `losses go into the army tracker`() {
        val ended = combat(Opponent.NEUTRAL).let { fight ->
            fight.changed(1) { it.copy(defeated = true) }.changed(2) { it.copy(pack = false) }
        }.ended(EndWay.DEFEAT, Side.ATTACKER)
        val result = Settlement.of(session, ended).single()
        assertEquals(setOf(1), result.lost)
        assertEquals(setOf(2), result.flipped)
        assertEquals(listOf("Griffins" to false), session.settled(result, Leader.MAIN).players[0].army.map { it.name to it.pack })
    }

    @Test
    fun `an AI Hero gives what the scenario says`() {
        val result = Settlement.of(session, combat(Opponent.AI_HERO).ended(EndWay.DEFEAT, Side.ATTACKER)).single()
        assertEquals(0, result.experience)
        assertTrue(result.rewardFromScenario)
    }

    @Test
    fun `a beaten Secondary Hero leaves the map, but not after losing to guards`() {
        val lost = combat(Opponent.HERO) { copy(defenderLeader = Leader.SECONDARY) }.ended(EndWay.DEFEAT, Side.ATTACKER)
        val result = Settlement.of(session, lost).last()
        assertTrue(result.secondaryHeroLeaves)
        assertEquals("nothing is paid for a Secondary Hero", 0, result.gold)
        val before = session.player(1) { it.withSecondaryHero(true) }
        assertEquals(false, before.settled(result, Leader.SECONDARY).players[1].secondaryHero)
        val guards = combat(Opponent.NEUTRAL) { copy(attackerLeader = Leader.SECONDARY) }.ended(EndWay.DEFEAT, Side.DEFENDER)
        assertEquals("the books do not say so", false, Settlement.of(session, guards).single().secondaryHeroLeaves)
    }
}
