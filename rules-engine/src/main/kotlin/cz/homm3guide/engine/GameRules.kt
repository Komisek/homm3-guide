// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.engine

import cz.homm3guide.content.Cost
import cz.homm3guide.content.EngineData
import cz.homm3guide.content.LevelRow
import cz.homm3guide.content.ResourceSet
import cz.homm3guide.content.Tier
import cz.homm3guide.content.TradeRate
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class Difficulty(val id: String) {
    @SerialName("easy") EASY("easy"),
    @SerialName("normal") NORMAL("normal"),
    @SerialName("hard") HARD("hard"),
    @SerialName("impossible") IMPOSSIBLE("impossible"),
}

/** [incomeStep] is what one more Mine of this kind adds to the income. */
enum class Resource(val id: String, val incomeStep: Int) {
    GOLD("Gold", 5),
    MATERIALS("Building Materials", 2),
    VALUABLES("Valuables", 1),
}

/** Resource and Astrologers' rounds alternate; round 1 pays nothing (ruling R-05). */
enum class RoundType {
    NO_INCOME,
    RESOURCE,
    ASTROLOGERS;

    companion object {
        /** [everyRoundPays] is for scenarios in which every round is a Resource round. */
        fun of(round: Int, everyRoundPays: Boolean = false): RoundType = when {
            everyRoundPays -> RESOURCE
            round <= 1 -> NO_INCOME
            round % 2 == 0 -> ASTROLOGERS
            else -> RESOURCE
        }
    }
}

/** What a player owns or earns. */
@Serializable
data class Purse(val gold: Int = 0, val materials: Int = 0, val valuables: Int = 0) {
    operator fun plus(other: Purse) = Purse(gold + other.gold, materials + other.materials, valuables + other.valuables)

    operator fun get(resource: Resource): Int = when (resource) {
        Resource.GOLD -> gold
        Resource.MATERIALS -> materials
        Resource.VALUABLES -> valuables
    }

    /** Adds to one resource. It never drops below zero. */
    fun changed(resource: Resource, by: Int): Purse {
        val value = (get(resource) + by).coerceIn(0, MAX)
        return when (resource) {
            Resource.GOLD -> copy(gold = value)
            Resource.MATERIALS -> copy(materials = value)
            Resource.VALUABLES -> copy(valuables = value)
        }
    }

    fun canPay(cost: Cost): Boolean = gold >= cost.gold && materials >= cost.materials && valuables >= cost.valuables

    fun paid(cost: Cost): Purse {
        require(canPay(cost)) { "Not enough resources" }
        return Purse(gold - cost.gold, materials - cost.materials, valuables - cost.valuables)
    }

    companion object {
        const val MAX = 999

        /** Values the book does not print count as zero. */
        fun of(printed: ResourceSet?): Purse = Purse(printed?.gold ?: 0, printed?.materials ?: 0, printed?.valuables ?: 0)
    }
}

/** The numbers of the Rulebook tables. */
class RuleTables(private val data: EngineData) {

    fun level(level: Int): LevelRow = data.levels[level.coerceIn(1, 7) - 1]

    fun handLimit(level: Int): Int = level(level).hand

    fun expertUses(level: Int): Int = level(level).expert

    /** How many cards of each tier guard a field, for example level III on Normal: 2 bronze and 1 silver. */
    fun guards(fieldLevel: Int, difficulty: Difficulty): Map<Tier, Int> {
        val row = data.fieldDifficulty.getValue(ROMAN[fieldLevel - 1]).getValue(difficulty.id)
        return Tier.entries.mapNotNull { tier -> row[tier.name.lowercase()]?.let { tier to it } }.toMap()
    }

    fun rate(sell: Resource, buy: Resource): TradeRate? = data.trade.firstOrNull { it.sell == sell.id && it.buy == buy.id }

    /** How often a trade is possible with [amount] of the sold resource. */
    fun tradesPossible(sell: Resource, buy: Resource, amount: Int): Int = rate(sell, buy)?.let { amount / it.give } ?: 0

    fun trade(purse: Purse, sell: Resource, buy: Resource, times: Int): Purse {
        val rate = requireNotNull(rate(sell, buy)) { "No rate for ${sell.id} to ${buy.id}" }
        require(times in 0..tradesPossible(sell, buy, purse[sell])) { "Not enough ${sell.id}" }
        return purse.changed(sell, -rate.give * times).changed(buy, rate.get * times)
    }

    companion object {
        val ROMAN = listOf("I", "II", "III", "IV", "V", "VI", "VII")

        fun roman(level: Int): String = ROMAN.getOrElse(level - 1) { "$level" }
    }
}

/** The level track of a Hero card. Two steps make one level. */
object Experience {
    const val MAX_LEVEL = 7

    fun level(steps: Int): Int = 1 + steps / 2

    fun isHalfway(steps: Int): Boolean = steps % 2 == 1

    fun stepsFor(level: Int): Int = (level - 1) * 2

    fun add(steps: Int, gained: Int, maxLevel: Int = MAX_LEVEL): Int = (steps + gained).coerceIn(0, maxOf(steps, stepsFor(maxLevel)))

    /** The levels reached on the way from one position to the other; each gives its card. */
    fun levelsReached(from: Int, to: Int): List<Int> = (level(from) + 1..level(to)).toList()

    /** Steps for beating a guard or an enemy Main Hero: lower than you 0, equal 1, higher 2. */
    fun forVictory(opponentLevel: Int, ownLevel: Int): Int = when {
        opponentLevel < ownLevel -> 0
        opponentLevel == ownLevel -> 1
        else -> 2
    }

    /** Neutral Units flee from a Hero whose level is higher than the level of the field. */
    fun isQuickCombat(fieldLevel: Int, heroLevel: Int): Boolean = heroLevel > fieldLevel
}

@Serializable
enum class Morale {
    @SerialName("none") NONE,
    @SerialName("positive") POSITIVE,
    @SerialName("negative") NEGATIVE,
}

/** Costs that the Rulebook fixes for everyone. */
object FixedCosts {
    val SECONDARY_HERO = Cost(gold = 10)
    val DEFEND_WITHOUT_HERO = Cost(gold = 8)
    val SURRENDER = Cost(gold = 10)
    val DEFEATED = Cost(gold = 5)
    const val MAIN_HERO_MOVES = 3
    const val SECONDARY_HERO_MOVES = 2
}
