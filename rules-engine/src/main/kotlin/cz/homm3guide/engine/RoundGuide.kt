// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.engine

import cz.homm3guide.content.Scenario
import cz.homm3guide.content.ScenarioEvent

/** The lines that a start-of-round checklist can have, in the order in which they are done. */
enum class RoundTaskKind {
    /** Move the cube on the Round tracker. */
    TRACKER,

    /** Movement Points, Town action tokens and Expert uses are back. */
    REFRESH,
    INCOME,

    /** Draw and resolve one Astrologers Proclaim card. */
    ASTROLOGERS,

    /** Battlefield Adventure: an income goes up instead of the Astrologers' card. */
    RAISE_INCOME,
    EVENT,

    /** Battlefield Adventure: share out three cards. */
    ADVENTURE_CARDS,

    /** Battlefield Adventure, last round: no cards, spend what is left, then the battle. */
    LAST_PURCHASES,
}

data class RoundTask(val id: String, val kind: RoundTaskKind, val event: ScenarioEvent? = null)

/** What happens when in a running game. */
class RoundGuide(private val kind: GameKind, private val scenario: Scenario?) {

    /** The start of the current round. A Skirmish has no rounds before its battle. */
    fun tasks(session: GameSession): List<RoundTask> {
        if (kind == GameKind.SKIRMISH) return emptyList()
        val kinds = buildList {
            if (session.round > 1) add(RoundTaskKind.TRACKER)
            if (session.round > 1) add(RoundTaskKind.REFRESH)
            when (session.roundType) {
                RoundType.NO_INCOME -> Unit
                RoundType.RESOURCE -> add(RoundTaskKind.INCOME)
                RoundType.ASTROLOGERS -> add(if (kind == GameKind.ADVENTURE) RoundTaskKind.RAISE_INCOME else RoundTaskKind.ASTROLOGERS)
            }
            if (kind == GameKind.ADVENTURE) add(if (session.isLastRound) RoundTaskKind.LAST_PURCHASES else RoundTaskKind.ADVENTURE_CARDS)
        }
        val events = scenario?.events.orEmpty().withIndex().filter { it.value.round == session.round }
            .map { (index, event) -> RoundTask("event/$index", RoundTaskKind.EVENT, event) }
        val (before, after) = kinds.map { RoundTask(it.name.lowercase(), it) }.partition { it.kind < RoundTaskKind.EVENT }
        return before + events + after
    }

    /** Events that wait for something else than a round, with their place in the list of the scenario. */
    val waiting: List<IndexedValue<ScenarioEvent>> get() = scenario?.events.orEmpty().withIndex().filter { it.value.round == null }

    /** The next round after [round] in which an event is due. */
    fun nextEvent(round: Int): Int? = scenario?.events.orEmpty().mapNotNull { it.round }.filter { it > round }.minOrNull()
}
