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
        assertTrue(AttackRoll.hasPenalty(UnitType.RANGED, adjacent = true, backlineToBackline = false))
        assertTrue(AttackRoll.hasPenalty(UnitType.RANGED, adjacent = false, backlineToBackline = true))
        assertFalse(AttackRoll.hasPenalty(UnitType.RANGED, adjacent = false, backlineToBackline = false))
        assertFalse(AttackRoll.hasPenalty(UnitType.GROUND, adjacent = true, backlineToBackline = false))
    }

    @Test
    fun `the winner is the side with units left`() {
        val start = combat(Opponent.HERO, unit(Side.ATTACKER, "a", 6, hp = 2), unit(Side.DEFENDER, "d", 5, hp = 2))
        assertNull(start.winner)
        assertEquals(Side.ATTACKER, start.hit(start.key("d"), 2).first.winner)
        assertEquals(Side.DEFENDER, start.hit(start.key("a"), 2).first.winner)
    }

    @Test
    fun `experience after a Combat`() {
        val guards = combat(Opponent.NEUTRAL, unit(Side.ATTACKER, "a", 6), unit(Side.DEFENDER, "d", 5)).copy(fieldLevel = 3)
        assertEquals(1, CombatResult.of(guards, Side.ATTACKER, ownLevel = 3, opponentLevel = 3).experience)
        assertEquals(2, CombatResult.of(guards, Side.ATTACKER, ownLevel = 2, opponentLevel = 3).experience)
        assertEquals("Neutral Units gain nothing", 0, CombatResult.of(guards, Side.DEFENDER, 1, 3).experience)
        assertEquals("a Secondary Hero gains nothing", 0, CombatResult.of(guards.copy(secondaryHero = true), Side.ATTACKER, 2, 3).experience)
        val azure = combat(Opponent.NEUTRAL, unit(Side.ATTACKER, "a", 6), unit(Side.DEFENDER, "Azure Dragons", 19, tier = Tier.AZURE))
        assertTrue(CombatResult.of(azure, Side.ATTACKER, 5, 7).straightToLevel7)
        val hero = combat(Opponent.HERO, unit(Side.ATTACKER, "a", 6), unit(Side.DEFENDER, "d", 5))
        assertEquals(2, CombatResult.of(hero, Side.DEFENDER, ownLevel = 2, opponentLevel = 4).experience)
        assertEquals("beating a Secondary Hero", 0, CombatResult.of(hero, Side.ATTACKER, 2, 4, loserIsSecondary = true).experience)
        val ai = combat(Opponent.AI_HERO, unit(Side.ATTACKER, "a", 6), unit(Side.DEFENDER, "d", 5))
        val result = CombatResult.of(ai, Side.ATTACKER, 2, 4)
        assertEquals(0, result.experience)
        assertTrue(result.experienceFromScenario)
    }
}
