// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.engine

import cz.homm3guide.content.Tier
import cz.homm3guide.content.UnitType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CombatTest {
    private fun unit(side: Side, name: String, initiative: Int, hp: Int = 4, tier: Tier = Tier.BRONZE, pack: Boolean = false, packHp: Int? = null) =
        Fighter(0, side, name, tier = tier, few = CardValues(2, 1, hp, initiative), pack = pack, packValues = CardValues(hp = packHp))

    private fun combat(opponent: Opponent, vararg fighters: Fighter) =
        fighters.fold(CombatState(opponent, attacker = 0, started = true)) { state, fighter -> state.with(fighter) }

    private fun CombatState.key(name: String) = fighters.first { it.name == name }.key

    /** Lets the named units act one after the other. */
    private fun CombatState.acted(vararg names: String) = names.fold(this) { state, name -> state.activated(state.key(name)) }

    private val content = TestContent.repository

    @Test
    fun `highest initiative first, on a tie the sides alternate beginning with the attacker`() {
        val combat = combat(
            Opponent.HERO,
            unit(Side.DEFENDER, "d1", 6), unit(Side.DEFENDER, "d2", 6), unit(Side.DEFENDER, "fast", 9),
            unit(Side.ATTACKER, "a1", 6), unit(Side.ATTACKER, "a2", 6), unit(Side.ATTACKER, "a3", 6), unit(Side.ATTACKER, "slow", 3),
        )
        assertEquals(listOf("fast", "a1", "d1", "a2", "d2", "a3", "slow"), combat.order().map { it.name })
        assertEquals("a1", combat.activated(combat.key("fast")).next()?.name)
        assertEquals("the owner decides between equal units", listOf("fast", "a2", "d1", "a1"), combat.movedUp(combat.key("a2")).order().map { it.name }.take(4))
    }

    @Test
    fun `a unit that is beaten after it acted has used up the turn of its side`() {
        val start = combat(Opponent.HERO, unit(Side.ATTACKER, "a1", 6), unit(Side.ATTACKER, "a2", 6), unit(Side.DEFENDER, "d1", 6), unit(Side.DEFENDER, "d2", 6))
        val struckBack = start.acted("a1").hit(start.key("a1"), 9).first
        assertEquals("d1", struckBack.next()?.name)
        val beatenEarly = start.hit(start.key("a1"), 9).first
        assertEquals("a unit that never acted leaves its turn to the next one", "a2", beatenEarly.next()?.name)
        assertEquals("a1", struckBack.nextRound().fighters.first { it.defeated }.name)
        assertEquals(listOf("a2", "d1", "d2"), struckBack.nextRound().order().map { it.name })
    }

    @Test
    fun `a change of Initiative does not move a unit that has acted`() {
        val start = combat(Opponent.HERO, unit(Side.ATTACKER, "a", 6, pack = true, packHp = 1), unit(Side.ATTACKER, "b", 5), unit(Side.DEFENDER, "d", 5))
            .let { state -> state.changed(state.key("a")) { it.copy(packValues = CardValues(hp = 1, initiative = 9), few = it.few.copy(initiative = 5)) } }
        val flipped = start.acted("a").hit(start.key("a"), 1).first
        assertFalse(flipped.fighter(start.key("a"))!!.pack)
        assertEquals("it acted at 9 and takes no turn away at 5", listOf("a", "b", "d"), flipped.order().map { it.name })
    }

    @Test
    fun `on the Battlefield board the holder of the Initiative token goes first and passes it on after a tie`() {
        val start = combat(
            Opponent.HERO,
            unit(Side.ATTACKER, "a7", 7), unit(Side.DEFENDER, "d7", 7), unit(Side.ATTACKER, "a6", 6), unit(Side.ATTACKER, "a5", 5), unit(Side.DEFENDER, "d5", 5),
        ).copy(battlefieldBoard = true)
        assertEquals(Side.ATTACKER, start.acted("a7").token)
        val tie = start.acted("a7", "d7")
        assertEquals("the tie is over", Side.DEFENDER, tie.token)
        assertEquals("only one side has a unit with 6, so the token stays", Side.DEFENDER, tie.acted("a6").token)
        assertEquals("d5", tie.acted("a6").next()?.name)
        assertEquals(Side.ATTACKER, tie.acted("a6", "d5", "a5").token)
        assertEquals("the normal board has no token", Side.ATTACKER, start.copy(battlefieldBoard = false).acted("a7", "d7").token)
    }

    @Test
    fun `the Arrow Tower shoots but need not be beaten`() {
        val start = combat(Opponent.HERO, unit(Side.ATTACKER, "a", 6), unit(Side.DEFENDER, "d", 5), unit(Side.DEFENDER, "tower", 7).copy(tower = true))
        val tower = start.fighter(start.key("tower"))!!
        assertEquals("tower", start.next()?.name)
        assertFalse(start.mayRetaliate(tower) || start.mayDefend(tower))
        assertEquals(1, start.size(Side.DEFENDER))
        assertEquals(Side.ATTACKER, start.hit(start.key("d"), 9).first.winner)
    }

    @Test
    fun `values of a Pack side come from the players`() {
        val army = listOf(ArmyUnit(1, "Griffins", "core/castle/griffins", pack = true), ArmyUnit(2, "Something"))
        val typed = CardValues(attack = 4, defense = 2, hp = 6, initiative = 9)
        val combat = CombatState(Opponent.HERO).withArmy(Side.ATTACKER, army, UnitBook(content, mapOf("core/castle/griffins" to typed)))
        assertEquals(typed, combat.fighters.first().values)
        assertTrue(typed.isComplete)
        assertEquals("the printed Few side", content.unit("core/castle/griffins")?.attack, combat.fighters.first().few.attack)
        assertFalse("nothing is made up", CombatState(Opponent.HERO).withArmy(Side.ATTACKER, army, UnitBook(content)).fighters.first().values.isComplete)
        assertEquals(CardValues(), combat.fighters.last().values)
    }

    @Test
    fun `a Pack flips to Few and keeps the rest of the damage`() {
        val combat = combat(Opponent.HERO, unit(Side.ATTACKER, "Griffins", 6, hp = 4, pack = true, packHp = 5))
        val key = combat.key("Griffins")
        val (flipped, result) = combat.hit(key, 7)
        assertEquals(HitResult.FLIPPED, result)
        assertFalse(flipped.fighter(key)!!.pack)
        assertEquals(2, flipped.fighter(key)!!.damage)
        val (gone, last) = flipped.hit(key, 2)
        assertEquals(HitResult.DEFEATED, last)
        assertTrue(gone.fighter(key)!!.defeated)
        assertEquals("enough damage for both sides", HitResult.DEFEATED, combat.hit(key, 9).second)
    }

    @Test
    fun `without a known HP damage is only counted`() {
        val combat = combat(Opponent.HERO, unit(Side.ATTACKER, "Griffins", 6, pack = true))
        val (after, result) = combat.hit(combat.key("Griffins"), 9)
        assertEquals(HitResult.DAMAGED, result)
        assertTrue(after.fighters.single().pack)
        assertEquals(9, after.fighters.single().damage)
    }

    @Test
    fun `one damage frees a paralysed unit, no damage does not`() {
        val start = combat(Opponent.HERO, unit(Side.ATTACKER, "a", 6)).let { it.changed(it.key("a")) { f -> f.copy(paralysed = true) } }
        val key = start.key("a")
        assertTrue(start.hit(key, 0).first.fighter(key)!!.paralysed)
        assertFalse(start.hit(key, 1).first.fighter(key)!!.paralysed)
        assertFalse("its activation is used up by removing the token", start.activated(key).fighter(key)!!.paralysed)
    }

    @Test
    fun `a unit cannot defend twice in a row and Neutral Units never defend`() {
        val hero = combat(Opponent.HERO, unit(Side.ATTACKER, "a", 6), unit(Side.DEFENDER, "d", 5))
        val key = hero.key("a")
        val defended = hero.activated(key, defends = true)
        assertTrue(defended.fighter(key)!!.defending)
        assertFalse(defended.nextRound().activated(key, defends = true).fighter(key)!!.defending)
        val guards = combat(Opponent.NEUTRAL, unit(Side.ATTACKER, "a", 6), unit(Side.DEFENDER, "d", 5))
        assertFalse(guards.activated(guards.key("d"), defends = true).fighter(guards.key("d"))!!.defending)
    }

    @Test
    fun `a new Combat round clears the marks but not the damage`() {
        val start = combat(Opponent.NEUTRAL, unit(Side.ATTACKER, "a", 6), unit(Side.DEFENDER, "d", 5))
        val key = start.key("a")
        val next = start.hit(key, 1).first.activated(key).retaliated(key).spell(Side.ATTACKER).nextRound()
        val unit = next.fighter(key)!!
        assertFalse(unit.activated || unit.retaliated)
        assertEquals(1, unit.damage)
        assertTrue(next.spellCast.isEmpty())
        assertEquals("each round after the first costs a Movement Point", 1, next.movementPointsPaid)
    }

    @Test
    fun `only normal guards on the normal board limit the Combat`() {
        val guards = combat(Opponent.NEUTRAL, unit(Side.ATTACKER, "a", 6), unit(Side.DEFENDER, "d", 5))
        assertTrue(guards.limitedRounds)
        assertFalse(guards.copy(battlefieldBoard = true).limitedRounds)
        assertFalse(combat(Opponent.NEUTRAL, unit(Side.DEFENDER, "Azure Dragons", 19, tier = Tier.AZURE)).limitedRounds)
        assertFalse(combat(Opponent.HERO, unit(Side.DEFENDER, "d", 5)).limitedRounds)
        assertEquals(0, combat(Opponent.HERO, unit(Side.DEFENDER, "d", 5)).nextRound().movementPointsPaid)
    }

    @Test
    fun `damage is attack plus die minus defense and never negative`() {
        assertEquals(3, AttackRoll(attack = 4, defense = 1).damage)
        assertEquals(4, AttackRoll(attack = 4, defense = 1, die = 1).damage)
        assertEquals(0, AttackRoll(attack = 1, defense = 3, die = -1).damage)
        assertEquals("a Defense token helps on +1", 2, AttackRoll(4, 1, defendDie = 1).damage)
        assertEquals(3, AttackRoll(4, 1, defendDie = 0).damage)
        assertEquals(3, AttackRoll(4, 1, defendDie = -1).damage)
        assertEquals(listOf(1, 2, 3), AttackRoll.preview(4, 2))
    }

    @Test
    fun `the combat penalty concerns Ranged units next to the target or between backlines`() {
        assertTrue(AttackRoll.hasPenalty(UnitType.RANGED, adjacent = true, tooFar = false))
        assertTrue(AttackRoll.hasPenalty(UnitType.RANGED, adjacent = false, tooFar = true))
        assertFalse(AttackRoll.hasPenalty(UnitType.RANGED, adjacent = false, tooFar = false))
        assertFalse(AttackRoll.hasPenalty(UnitType.GROUND, adjacent = true, tooFar = false))
    }

    @Test
    fun `the winner is the side with units left`() {
        val start = combat(Opponent.HERO, unit(Side.ATTACKER, "a", 6, hp = 2), unit(Side.DEFENDER, "d", 5, hp = 2))
        assertNull(start.winner)
        assertEquals(Side.ATTACKER, start.hit(start.key("d"), 2).first.winner)
        assertEquals(Side.DEFENDER, start.hit(start.key("a"), 2).first.winner)
        assertNull("without a list of the enemies nobody has won yet", start.without(start.key("d")).winner)
    }

    @Test
    fun `an army is taken over from the tracker, at most five units`() {
        val army = (1..6).map { ArmyUnit(it, "u$it", pack = it == 2) }
        val combat = CombatState(Opponent.HERO).withArmy(Side.ATTACKER, army, UnitBook(content))
        assertEquals(listOf(1, 2, 3, 4, 5), combat.fighters.map { it.armyKey })
        assertTrue(combat.fighters[1].pack)
        val again = combat.withArmy(Side.ATTACKER, army.takeLast(1), UnitBook(content)).withArmy(Side.DEFENDER, army, UnitBook(content), limit = CombatState.UNITS_IN_BATTLE)
        assertEquals("a new army takes the place of the old one", listOf(1, 6), Side.entries.map { side -> again.fighters.count { it.side == side } })
    }

    @Test
    fun `who may leave a Combat`() {
        val town = CombatState(Opponent.HERO, siege = true)
        assertTrue(town.maySurrender(Side.ATTACKER))
        assertFalse("not while defending a Town", town.maySurrender(Side.DEFENDER))
        assertFalse(CombatState(Opponent.AI_HERO).maySurrender(Side.ATTACKER))
        assertTrue(CombatState(Opponent.NEUTRAL).mayRetreat)
        assertFalse(combat(Opponent.NEUTRAL, unit(Side.DEFENDER, "Azure Dragons", 19, tier = Tier.AZURE)).mayRetreat)
        assertFalse(town.mayRetreat)
    }
}
