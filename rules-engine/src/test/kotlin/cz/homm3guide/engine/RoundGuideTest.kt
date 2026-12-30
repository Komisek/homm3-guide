// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RoundGuideTest {
    private val content = TestContent.repository
    private val factory = GameFactory(content)

    private fun session(scenario: String?) = factory.create("id", 0, "Test", SetupConfig(scenario, listOf(Seat("A", team = 0), Seat("B", team = 1))))

    private fun guide(scenario: String?) = RoundGuide(GameKind.of(scenario?.let(content::scenarioHead)), scenario?.let(content::scenario))

    private fun kinds(scenario: String?, round: Int) = guide(scenario).tasks(session(scenario).copy(round = round)).map { it.kind }

    @Test
    fun `round 1 has nothing to do, later rounds alternate`() {
        assertEquals(emptyList<RoundTaskKind>(), kinds(null, 1))
        assertEquals(listOf(RoundTaskKind.TRACKER, RoundTaskKind.REFRESH, RoundTaskKind.ASTROLOGERS), kinds(null, 2))
        assertEquals(listOf(RoundTaskKind.TRACKER, RoundTaskKind.REFRESH, RoundTaskKind.INCOME), kinds(null, 3))
    }

    @Test
    fun `every event with a round is due exactly once`() {
        for (head in content.scenarioHeads) {
            val scenario = content.scenario(head.id) ?: continue
            val guide = RoundGuide(GameKind.of(head), scenario)
            val rounds = scenario.events.mapNotNull { it.round }
            val start = session(head.id)
            val shown = (1..(rounds.maxOrNull() ?: 1)).sumOf { round -> guide.tasks(start.copy(round = round)).count { it.kind == RoundTaskKind.EVENT } }
            assertEquals(head.id, rounds.size, shown)
            assertEquals(head.id, scenario.events.size, rounds.size + guide.waiting.size)
            assertEquals(head.id, rounds.filter { it > 1 }.minOrNull(), guide.nextEvent(1))
        }
    }

    @Test
    fun `Adventure shares out cards in every round but the last`() {
        val adventure = "battlefield/bf-adventure-small"
        assertEquals(listOf(RoundTaskKind.ADVENTURE_CARDS), kinds(adventure, 1))
        assertEquals(listOf(RoundTaskKind.TRACKER, RoundTaskKind.REFRESH, RoundTaskKind.RAISE_INCOME, RoundTaskKind.ADVENTURE_CARDS), kinds(adventure, 2))
        assertEquals(RoundTaskKind.LAST_PURCHASES, kinds(adventure, 9).last())
        assertTrue(RoundTaskKind.ADVENTURE_CARDS !in kinds(adventure, 9))
        assertEquals("a Skirmish has no rounds", emptyList<RoundTaskKind>(), kinds("battlefield/bf-skirmish-large", 1))
    }

    @Test
    fun `in Adventure the players take turns in starting a round`() {
        val first = session("battlefield/bf-adventure-small")
        assertEquals(listOf(0, 1), first.turnOrder())
        val second = first.nextRound()
        assertEquals(listOf(1, 0), second.turnOrder())
        assertEquals("the starting player is up", 1, second.active)
        assertEquals(0, second.nextRound().active)
    }
}
