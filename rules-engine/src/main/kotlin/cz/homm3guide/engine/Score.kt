// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.engine

import cz.homm3guide.content.VictoryPoint
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Victory Points by the printed table: how often each row counts, times its points. */
class ScoreTable(private val rows: List<VictoryPoint>) {

    fun points(row: Int, count: Int): Int {
        val entry = rows[row]
        val times = count.coerceAtLeast(0) / entry.per
        return entry.points * if (entry.once) times.coerceAtMost(1) else times
    }

    fun total(counts: Map<Int, Int>): Int = counts.entries.sumOf { (row, count) -> points(row, count) }

    /** The best players. More than one means a tie, for which no tie-breaker is printed (ruling R-37). */
    fun leaders(score: List<Map<Int, Int>>): List<Int> {
        val totals = score.map(::total)
        val best = totals.maxOrNull() ?: return emptyList()
        return totals.indices.filter { totals[it] == best }
    }
}

@Serializable
enum class ScenarioOutcome {
    @SerialName("won") WON,
    @SerialName("lost") LOST,
}

@Serializable
data class CampaignEntry(
    val outcome: ScenarioOutcome,
    val difficulty: Difficulty? = null,
    val heroId: String? = null,
    /** What the book says to keep: cards, resources, anything the players write down. */
    val notes: String = "",
    val date: Long? = null,
)

/** The log of one solo campaign: scenario id to its result. */
@Serializable
data class CampaignProgress(val campaignId: String, val entries: Map<String, CampaignEntry> = emptyMap()) {

    fun with(scenarioId: String, entry: CampaignEntry?): CampaignProgress =
        copy(entries = if (entry == null) entries - scenarioId else entries + (scenarioId to entry))

    /** The first scenario of [order] that is not won yet, or null when the campaign is finished. */
    fun next(order: List<String>): String? = order.firstOrNull { entries[it]?.outcome != ScenarioOutcome.WON }

    fun wonCount(order: List<String>): Int = order.count { entries[it]?.outcome == ScenarioOutcome.WON }
}
