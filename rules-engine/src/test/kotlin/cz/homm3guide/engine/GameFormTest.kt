// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GameFormTest {
    private val rules = GameFormRules(TestContent.repository)

    @Test
    fun `the number of players follows the scenario`() {
        val free = rules.start(null, null)
        assertEquals(1..4, rules.players(free))
        assertEquals(2, free.seats.size)
        assertEquals(3, rules.withScenario(free, "mb-core/all-for-one").seats.size)
        val alliance = rules.withScenario(free, "mb-rampart/the-challenge")
        assertEquals(listOf(0, 1, 0, 1), rules.config(alliance) { "P$it" }.seats.map { it.team })
        val together = rules.withScenario(free, "mb-core/unholy-quest")
        assertEquals(setOf(0), rules.config(together) { "P$it" }.seats.map { it.team }.toSet())
    }

    @Test
    fun `every scenario can be started from the form`() {
        val content = TestContent.repository
        for (head in content.scenarioHeads) {
            val form = rules.start(head.id, Difficulty.NORMAL)
            assertTrue(head.id, rules.isComplete(form))
            assertTrue(head.id, head.players.contains(form.seats.size))
            val config = rules.config(form) { "Player ${it + 1}" }
            val session = GameFactory(content).create("id", 0, head.title, config)
            assertEquals(head.id, form.seats.size, session.players.size)
            assertTrue(head.id, SetupPlanner(content, null).plan(config).steps.isNotEmpty())
        }
    }

    @Test
    fun `a campaign brings its faction and the Heroes that the book names`() {
        val form = rules.start("mb-core/homecoming", null)
        assertEquals(listOf("Castle"), form.seats.map { it.faction })
        val named = TestContent.repository.scenario("mb-core/homecoming")!!.heroes
        val offered = rules.heroes(form, form.seats[0]).map { it.name }
        assertTrue(offered.toString(), offered.isNotEmpty() && (named.isEmpty() || offered.all { it in named }))
        assertFalse("a campaign book names no difficulty, so the players choose it", rules.isComplete(form))
    }

    @Test
    fun `a new faction takes the Hero away and is gone for the others`() {
        val castle = rules.withFaction(rules.start(null, Difficulty.EASY), 0, "Castle")
        val withHero = rules.withHero(castle, 0, rules.heroes(castle, castle.seats[0]).first().id)
        assertEquals(setOf("Castle"), rules.taken(withHero, 1))
        assertEquals(emptySet<String>(), rules.taken(withHero, 0))
        assertNull(rules.withFaction(withHero, 0, "Dungeon").seats[0].heroId)
        // The Hero survives another scenario as long as the faction stays.
        assertEquals(withHero.seats[0].heroId, rules.withScenario(withHero, "mb-core/monks-retreat").seats[0].heroId)
        assertNull(rules.withScenario(withHero, "mb-core/monks-retreat").rounds)
    }

    @Test
    fun `the Introduction Scenario has fixed sides`() {
        val named = rules.withName(rules.start(null, Difficulty.HARD), 0, "Anna")
        val form = rules.withScenario(named, "intro/introduction-scenario")
        assertEquals(listOf("Necropolis", "Dungeon"), form.seats.map { it.faction })
        assertTrue(form.seats.all { it.heroId != null })
        assertEquals("Anna", form.seats[0].name)
        assertTrue(rules.isComplete(form))
    }

    @Test
    fun `teams of a free game depend on the number of players`() {
        val four = rules.withPlayers(rules.start(null, null), 4).copy(teams = Teams.TWO)
        assertEquals(Teams.entries, rules.possibleTeams(4))
        assertEquals(Teams.EACH, rules.withPlayers(four, 3).teams)
        assertEquals(listOf(0, 1, 2, 3), rules.config(four.copy(teams = Teams.EACH)) { "" }.seats.map { it.team })
    }

    @Test
    fun `Battlefield modes use their board and ask for no difficulty`() {
        val form = rules.start("battlefield/bf-adventure-small", null)
        assertTrue(form.battlefieldBoard)
        assertTrue(rules.isComplete(form))
        assertFalse(rules.withScenario(form, "mb-core/monks-retreat").battlefieldBoard)
    }
}
