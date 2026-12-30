// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.engine

import cz.homm3guide.content.GameUnit
import cz.homm3guide.content.Tier
import cz.homm3guide.content.UnitType
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class Side {
    @SerialName("attacker") ATTACKER,
    @SerialName("defender") DEFENDER;

    val other: Side get() = if (this == ATTACKER) DEFENDER else ATTACKER
}

@Serializable
enum class Opponent {
    @SerialName("neutral") NEUTRAL,
    @SerialName("hero") HERO,
    @SerialName("town") TOWN,
    @SerialName("ai-hero") AI_HERO,
}

/** The values printed on one side of a unit card. Null means unknown: read it from the card. */
@Serializable
data class CardValues(val attack: Int? = null, val defense: Int? = null, val hp: Int? = null, val initiative: Int? = null)

/** A unit in Combat. The app only knows the Few side of faction cards; [packValues] are typed in by the players. */
@Serializable
data class Fighter(
    val key: Int,
    val side: Side,
    val name: String,
    val unitId: String? = null,
    val tier: Tier? = null,
    val type: UnitType? = null,
    val few: CardValues = CardValues(),
    val packValues: CardValues = CardValues(),
    val pack: Boolean = false,
    val damage: Int = 0,
    val activated: Boolean = false,
    val retaliated: Boolean = false,
    /** Holds a Defense token until its next activation. */
    val defending: Boolean = false,
    val paralysed: Boolean = false,
    val defeated: Boolean = false,
) {
    val values: CardValues get() = if (pack) packValues else few

    /** Initiative of the side that is up; while the Pack side is not filled in, the Few side stands in for the order. */
    val initiative: Int get() = values.initiative ?: few.initiative ?: 0
}

/** What a hit did to a unit. */
enum class HitResult { NOTHING, DAMAGED, FLIPPED, DEFEATED }

@Serializable
data class CombatState(
    val opponent: Opponent,
    /** Seats of the two players; null for Neutral Units and AI Heroes. */
    val attacker: Int? = null,
    val defender: Int? = null,
    val fieldLevel: Int? = null,
    val secondaryHero: Boolean = false,
    val battlefieldBoard: Boolean = false,
    val round: Int = 1,
    val fighters: List<Fighter> = emptyList(),
    val spellCast: Set<Side> = emptySet(),
    val started: Boolean = false,
) {
    private val hasAzure: Boolean get() = fighters.any { it.side == Side.DEFENDER && it.tier == Tier.AZURE }

    /** Only Bronze, Silver and Gold Neutral Units limit the Combat, and only on the normal board. */
    val limitedRounds: Boolean get() = opponent == Opponent.NEUTRAL && !battlefieldBoard && !hasAzure

    /** Movement Points paid so far: one for every Combat round after the first. */
    val movementPointsPaid: Int get() = if (limitedRounds) round - 1 else 0

    val winner: Side?
        get() = when {
            !started -> null
            fighters.none { it.side == Side.DEFENDER && !it.defeated } -> Side.ATTACKER
            fighters.none { it.side == Side.ATTACKER && !it.defeated } -> Side.DEFENDER
            else -> null
        }

    fun fighter(key: Int): Fighter? = fighters.firstOrNull { it.key == key }

    fun with(side: Side, unit: GameUnit, name: String, pack: Boolean = false): CombatState = with(
        Fighter(
            key = 0,
            side = side,
            name = name,
            unitId = unit.id,
            tier = unit.tier,
            type = unit.type,
            few = CardValues(unit.attack, unit.defense, unit.hp, unit.initiative),
            pack = pack,
        ),
    )

    fun with(fighter: Fighter): CombatState =
        copy(fighters = fighters + fighter.copy(key = (fighters.maxOfOrNull { it.key } ?: 0) + 1))

    fun without(key: Int): CombatState = copy(fighters = fighters.filter { it.key != key })

    fun changed(key: Int, change: (Fighter) -> Fighter): CombatState =
        copy(fighters = fighters.map { if (it.key == key) change(it) else it })

    /** Moves a unit up among the units of its owner; the owner decides between equal Initiative. */
    fun movedUp(key: Int): CombatState {
        val index = fighters.indexOfFirst { it.key == key }
        val before = fighters.take(index).indexOfLast { it.side == fighters[index].side }
        if (index < 0 || before < 0) return this
        return copy(fighters = fighters.toMutableList().apply { add(before, removeAt(index)) })
    }

    /**
     * The order of a Combat round: highest Initiative first. On a tie the attacker's unit goes first, then the sides take
     * turns. Units of one side keep the order of the list.
     */
    fun order(): List<Fighter> = fighters.filterNot { it.defeated }.groupBy { it.initiative }.toSortedMap(reverseOrder()).values.flatMap { equal ->
        val (attackers, defenders) = equal.partition { it.side == Side.ATTACKER }
        (0 until maxOf(attackers.size, defenders.size)).flatMap { listOfNotNull(attackers.getOrNull(it), defenders.getOrNull(it)) }
    }

    fun next(): Fighter? = order().firstOrNull { !it.activated }

    /** Ends an activation. The old Defense token goes; a new one comes when the unit [defends]. */
    fun activated(key: Int, defends: Boolean = false): CombatState =
        changed(key) { it.copy(activated = true, defending = defends && mayDefend(it), paralysed = false) }

    /** A unit may not defend twice in a row, and Neutral Units never defend. */
    fun mayDefend(fighter: Fighter): Boolean =
        !fighter.defending && !(opponent == Opponent.NEUTRAL && fighter.side == Side.DEFENDER)

    fun retaliated(key: Int, done: Boolean = true): CombatState = changed(key) { it.copy(retaliated = done) }

    fun spell(side: Side): CombatState = copy(spellCast = if (side in spellCast) spellCast - side else spellCast + side)

    fun nextRound(): CombatState = copy(
        round = round + 1,
        fighters = fighters.map { it.copy(activated = false, retaliated = false) },
        spellCast = emptySet(),
    )

    /**
     * Puts damage on a unit. A Pack that takes its HP flips to Few and keeps the rest, a Few unit is defeated.
     * 1 or more damage also frees a paralysed unit (ruling R-01). Without a known HP the damage is only counted.
     */
    fun hit(key: Int, damage: Int): Pair<CombatState, HitResult> {
        val before = fighter(key) ?: return this to HitResult.NOTHING
        if (damage <= 0 || before.defeated) return this to HitResult.NOTHING
        var unit = before.copy(damage = before.damage + damage, paralysed = false)
        var result = HitResult.DAMAGED
        val packHp = unit.values.hp
        if (unit.pack && packHp != null && unit.damage >= packHp) {
            unit = unit.copy(pack = false, damage = unit.damage - packHp)
            result = HitResult.FLIPPED
        }
        val fewHp = unit.few.hp
        if (!unit.pack && fewHp != null && unit.damage >= fewHp) {
            unit = unit.copy(damage = fewHp, defeated = true)
            result = HitResult.DEFEATED
        }
        return changed(key) { unit } to result
    }

    fun healed(key: Int, amount: Int): CombatState = changed(key) { it.copy(damage = (it.damage - amount).coerceAtLeast(0)) }
}

/** One attack: Attack + die + bonuses - Defense. */
data class AttackRoll(
    val attack: Int,
    val defense: Int,
    val die: Int = 0,
    val attackBonus: Int = 0,
    val defenseBonus: Int = 0,
    /** The second die for a target with a Defense token; only +1 helps. Null without a token. */
    val defendDie: Int? = null,
) {
    val damage: Int get() = (attack + attackBonus + die - defense - defenseBonus - if (defendDie == 1) 1 else 0).coerceAtLeast(0)

    companion object {
        /** All results of the Attack die, for a preview: -1, 0, +1. */
        fun preview(attack: Int, defense: Int, attackBonus: Int = 0, defenseBonus: Int = 0): List<Int> =
            listOf(-1, 0, 1).map { AttackRoll(attack, defense, it, attackBonus, defenseBonus).damage }

        /** The combat penalty: roll two Attack dice and use the lower one. */
        fun hasPenalty(type: UnitType?, adjacent: Boolean, backlineToBackline: Boolean): Boolean =
            type == UnitType.RANGED && (adjacent || backlineToBackline)
    }
}

/** What to do after a Combat, before anything else happens on the field. */
data class CombatResult(
    val winner: Side?,
    val experience: Int,
    val straightToLevel7: Boolean,
    val experienceFromScenario: Boolean,
) {
    companion object {
        /**
         * Experience for the winner. [ownLevel] is the level of the winning Main Hero, [opponentLevel] the level of the beaten
         * one or of the field. Secondary Heroes give and gain nothing; AI Heroes give only what the scenario says.
         */
        fun of(combat: CombatState, winner: Side?, ownLevel: Int, opponentLevel: Int?, loserIsSecondary: Boolean = false): CombatResult {
            val fromScenario = combat.opponent == Opponent.AI_HERO
            val azure = combat.opponent == Opponent.NEUTRAL && combat.fighters.any { it.side == Side.DEFENDER && it.tier == Tier.AZURE }
            val nothing = winner == null || combat.secondaryHero || loserIsSecondary || fromScenario || opponentLevel == null ||
                (combat.opponent == Opponent.NEUTRAL && winner == Side.DEFENDER)
            return CombatResult(
                winner = winner,
                experience = if (nothing) 0 else Experience.forVictory(opponentLevel!!, ownLevel),
                straightToLevel7 = !nothing && azure,
                experienceFromScenario = fromScenario && winner == Side.ATTACKER,
            )
        }
    }
}
