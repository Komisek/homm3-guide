// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.engine

import cz.homm3guide.content.ContentRepository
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

    /** Another player, also when the fight is about a Town. */
    @SerialName("hero") HERO,
    @SerialName("ai-hero") AI_HERO,
}

/** Who leads the units of a side. Only a Main Hero gains Experience and is worth some to the enemy. */
@Serializable
enum class Leader {
    @SerialName("main") MAIN,
    @SerialName("secondary") SECONDARY,

    /** The army defends a Town alone, its Hero is somewhere else. */
    @SerialName("nobody") NOBODY,
}

/** A retreat is possible only from Neutral Units, a surrender only against another player. */
@Serializable
enum class EndWay {
    @SerialName("defeat") DEFEAT,
    @SerialName("retreat") RETREAT,
    @SerialName("surrender") SURRENDER,

    /** Quick Combat: the guards ran away. */
    @SerialName("quick") QUICK,
}

@Serializable
data class CombatEnding(val way: EndWay, val winner: Side? = null)

/** The values printed on one side of a unit card. Null means unknown: read it from the card. */
@Serializable
data class CardValues(val attack: Int? = null, val defense: Int? = null, val hp: Int? = null, val initiative: Int? = null) {
    val isComplete: Boolean get() = attack != null && defense != null && hp != null && initiative != null
}

/** The printed values of all units: the content has the Few sides, the players add the Pack sides of their own cards. */
class UnitBook(private val content: ContentRepository, private val packs: Map<String, CardValues> = emptyMap()) {
    fun unit(id: String?): GameUnit? = id?.let(content::unit)

    fun pack(id: String?): CardValues = id?.let(packs::get) ?: CardValues()
}

/** A unit in Combat. The app only knows the Few side of faction cards; [packValues] are typed in by the players. */
@Serializable
data class Fighter(
    val key: Int,
    val side: Side,
    val name: String,
    val unitId: String? = null,
    /** The same unit in the army tracker of its player, see [ArmyUnit.key]. */
    val armyKey: Int? = null,
    val tier: Tier? = null,
    val type: UnitType? = null,
    val few: CardValues = CardValues(),
    val packValues: CardValues = CardValues(),
    val pack: Boolean = false,
    /** The Arrow Tower of a siege. It shoots from beside the board, never strikes back and need not be beaten. */
    val tower: Boolean = false,
    val damage: Int = 0,
    /** The Initiative with which it acted in this Combat round, null before that. */
    val actedAt: Int? = null,
    val retaliated: Boolean = false,
    /** Holds a Defense token until its next activation. */
    val defending: Boolean = false,
    val paralysed: Boolean = false,
    val defeated: Boolean = false,
) {
    val values: CardValues get() = if (pack) packValues else few

    /** Initiative of the side that is up; while the Pack side is not filled in, the Few side stands in for the order. */
    val initiative: Int get() = values.initiative ?: few.initiative ?: 0

    val activated: Boolean get() = actedAt != null

    /** Changes the values of the side that is up. */
    fun withValues(values: CardValues): Fighter = if (pack) copy(packValues = values) else copy(few = values)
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
    val attackerLeader: Leader = Leader.MAIN,
    val defenderLeader: Leader = Leader.MAIN,
    /** The defender has a Town with a Citadel: Walls, Gate and Arrow Tower. */
    val siege: Boolean = false,
    val battlefieldBoard: Boolean = false,
    /** The side with the Initiative token of the Battlefield board. The attacker, or the first player, starts with it. */
    val token: Side = Side.ATTACKER,
    val round: Int = 1,
    val fighters: List<Fighter> = emptyList(),
    val spellCast: Set<Side> = emptySet(),
    val started: Boolean = false,
    val ending: CombatEnding? = null,
) {
    fun seat(side: Side): Int? = if (side == Side.ATTACKER) attacker else defender

    fun leader(side: Side): Leader = if (side == Side.ATTACKER) attackerLeader else defenderLeader

    /** Only the defender of a Town may not leave the fight; from Neutral Units you retreat instead. */
    fun maySurrender(side: Side): Boolean = opponent == Opponent.HERO && !(siege && side == Side.DEFENDER)

    /** From Azure units and from Heroes there is no retreat. */
    val mayRetreat: Boolean get() = opponent == Opponent.NEUTRAL && !hasAzure

    val hasAzure: Boolean get() = opponent == Opponent.NEUTRAL && fighters.any { it.side == Side.DEFENDER && it.tier == Tier.AZURE }

    /** Only Bronze, Silver and Gold Neutral Units limit the Combat, and only on the normal board. */
    val limitedRounds: Boolean get() = opponent == Opponent.NEUTRAL && !battlefieldBoard && !hasAzure

    /** Movement Points paid so far: one for every Combat round after the first. */
    val movementPointsPaid: Int get() = if (limitedRounds) round - 1 else 0

    /** The side with units left. Null as long as both have some, and also when the players did not list both armies. */
    val winner: Side?
        get() = when {
            !started || Side.entries.any { side -> fighters.none { it.side == side && !it.tower } } -> null
            fighters.none { it.side == Side.DEFENDER && !it.defeated && !it.tower } -> Side.ATTACKER
            fighters.none { it.side == Side.ATTACKER && !it.defeated && !it.tower } -> Side.DEFENDER
            else -> null
        }

    fun fighter(key: Int): Fighter? = fighters.firstOrNull { it.key == key }

    /** How many units of a side count towards its limit. */
    fun size(side: Side): Int = fighters.count { it.side == side && !it.tower }

    fun with(side: Side, unit: GameUnit, name: String, packValues: CardValues = CardValues(), pack: Boolean = false, armyKey: Int? = null): CombatState = with(
        Fighter(
            key = 0,
            side = side,
            name = name,
            unitId = unit.id,
            armyKey = armyKey,
            tier = unit.tier,
            type = unit.type,
            few = CardValues(unit.attack, unit.defense, unit.hp, unit.initiative),
            packValues = packValues,
            pack = pack,
        ),
    )

    /** Puts the units of a player on a side, at most [limit]. They stay linked to the army tracker. */
    fun withArmy(side: Side, army: List<ArmyUnit>, book: UnitBook, limit: Int = UNITS_PER_SIDE): CombatState =
        army.take(limit).fold(copy(fighters = fighters.filter { it.side != side || it.tower })) { state, entry -> state.with(side, entry, book) }

    fun with(side: Side, entry: ArmyUnit, book: UnitBook): CombatState {
        val unit = book.unit(entry.unitId) ?: return with(Fighter(0, side, entry.name, armyKey = entry.key, pack = entry.pack))
        return with(side, unit, entry.name, book.pack(unit.id), entry.pack, entry.key)
    }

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
     * The order of a Combat round: highest Initiative first. On a tie the attacker's unit goes first, on the Battlefield
     * board the side with the Initiative token; then the sides take turns. Units of one side keep the order of the list.
     * A unit that was beaten after it had acted keeps its place, because its side has had that turn.
     */
    fun order(): List<Fighter> {
        val first = if (battlefieldBoard) token else Side.ATTACKER
        return fighters.filter { !it.defeated || it.activated }.groupBy { it.actedAt ?: it.initiative }.toSortedMap(reverseOrder()).values.flatMap { equal ->
            val (own, others) = equal.partition { it.side == first }
            (0 until maxOf(own.size, others.size)).flatMap { listOfNotNull(own.getOrNull(it), others.getOrNull(it)) }
        }
    }

    fun next(): Fighter? = order().firstOrNull { !it.activated }

    /**
     * Ends an activation. The old Defense token goes; a new one comes when the unit [defends]. On the Battlefield board the
     * Initiative token changes sides after all units of a tie between the sides have acted.
     */
    fun activated(key: Int, defends: Boolean = false): CombatState {
        val unit = fighter(key) ?: return this
        val done = changed(key) { it.copy(actedAt = it.initiative, defending = defends && mayDefend(it), paralysed = false) }
        val equal = done.order().filter { (it.actedAt ?: it.initiative) == unit.initiative }
        val passes = battlefieldBoard && equal.all { it.activated } && equal.any { it.side != unit.side }
        return if (passes) done.copy(token = token.other) else done
    }

    /** Every unit has acted, the next Combat round can start. */
    val isRoundOver: Boolean get() = fighters.isNotEmpty() && next() == null

    /** A unit may not defend twice in a row, and Neutral Units never defend. */
    fun mayDefend(fighter: Fighter): Boolean =
        !fighter.defending && !fighter.tower && !(opponent == Opponent.NEUTRAL && fighter.side == Side.DEFENDER)

    /** A survivor strikes back once per Combat round. Whether it stands next to the attacker is seen only on the board. */
    fun mayRetaliate(fighter: Fighter): Boolean = !fighter.defeated && !fighter.retaliated && !fighter.tower

    fun retaliated(key: Int, done: Boolean = true): CombatState = changed(key) { it.copy(retaliated = done) }

    fun spell(side: Side): CombatState = copy(spellCast = if (side in spellCast) spellCast - side else spellCast + side)

    fun nextRound(): CombatState = copy(
        round = round + 1,
        fighters = fighters.map { it.copy(actedAt = null, retaliated = false) },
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

    companion object {
        const val UNITS_PER_SIDE = 5

        /** In the Battlefield modes the whole army fights. */
        const val UNITS_IN_BATTLE = 7
    }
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

        /**
         * The combat penalty: roll two Attack dice and use the lower one. [tooFar] means from backline to backline, on the
         * Battlefield board 8 or more hexes.
         */
        fun hasPenalty(type: UnitType?, adjacent: Boolean, tooFar: Boolean): Boolean = type == UnitType.RANGED && (adjacent || tooFar)
    }
}
