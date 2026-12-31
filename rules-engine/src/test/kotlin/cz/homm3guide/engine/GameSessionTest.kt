// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.engine

import cz.homm3guide.content.Building
import cz.homm3guide.content.BuildingStep
import cz.homm3guide.content.Cost
import cz.homm3guide.content.boardPlaces
import cz.homm3guide.content.steps
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GameSessionTest {
    private val factory = GameFactory(TestContent.repository)

    private fun session(vararg teams: Int) = GameSession(
        id = "test",
        startedAt = 0,
        title = "Test",
        config = SetupConfig(seats = teams.mapIndexed { i, team -> Seat("P$i", team = team) }),
        players = teams.mapIndexed { i, team -> PlayerState("P$i", team = team, income = Purse(gold = 10)) },
    )

    @Test
    fun `a new round refreshes everything that comes back`() {
        val used = session(0, 1).player(0) {
            it.withSecondaryHero(true).copy(
                moves = 0, secondaryMoves = 0, usedActions = TownAction.entries.toSet(), expertUsed = 2, turnDone = true, incomeTaken = true,
                pool = Purse(gold = 7), morale = Morale.NEGATIVE,
            )
        }.copy(roundTasks = setOf("income")).withCountdown("Time token", 2)
        val next = used.nextRound()
        val player = next.players[0]
        assertEquals(2, next.round)
        assertEquals(RoundType.ASTROLOGERS, next.roundType)
        assertEquals(3, player.moves)
        assertEquals(2, player.secondaryMoves)
        assertTrue(player.usedActions.isEmpty())
        assertEquals(0, player.expertUsed)
        assertFalse(player.turnDone || player.incomeTaken)
        assertEquals("resources stay", Purse(gold = 7), player.pool)
        assertEquals("Morale stays", Morale.NEGATIVE, player.morale)
        assertTrue(next.roundTasks.isEmpty())
        assertEquals(1, next.countdowns.single().roundsLeft)
    }

    @Test
    fun `Expert uses follow the level and can grow for one round`() {
        val start = session(0).players[0]
        val used = start.withExpert(-1, table = 2).withExpert(-1, table = 2)
        assertEquals(2, used.expertUsed)
        assertEquals("nothing left to use", used, used.withExpert(-1, table = 2))
        assertEquals(1, used.withExpert(1, table = 2).expertUsed)
        val more = start.withExpert(1, table = 2)
        assertEquals(1, more.expertBonus)
        assertEquals(0, more.refreshed().expertBonus)
    }

    @Test
    fun `income is taken once per round`() {
        val once = session(0, 1).copy(round = 3).incomeForAll()
        assertEquals(10, once.players[0].pool.gold)
        assertEquals(once, once.incomeForAll())
        assertEquals(20, once.nextRound().nextRound().incomeForAll().players[0].pool.gold)
    }

    @Test
    fun `teams take turns`() {
        assertEquals(listOf(0, 1, 2), session(0, 1, 2).turnOrder())
        assertEquals(listOf(0, 2, 1, 3), session(0, 0, 1, 1).turnOrder())
        assertEquals(listOf(0, 1, 2, 3), session(0, 1, 0, 1).turnOrder())
    }

    @Test
    fun `ending a turn hands over to the next open one`() {
        val first = session(0, 0, 1, 1).turnEnded(0)
        assertEquals(2, first.active)
        val all = first.turnEnded(2).turnEnded(1).turnEnded(3)
        assertTrue(all.openTurns.isEmpty())
        assertEquals(3, first.openTurns.size)
    }

    @Test
    fun `morale tokens cancel each other out`() {
        val player = PlayerState("P")
        assertEquals(Morale.POSITIVE, player.withPositiveMorale().morale)
        assertEquals(Morale.NONE, player.withPositiveMorale().withNegativeMorale().morale)
        assertEquals(Morale.NONE, player.withNegativeMorale().withPositiveMorale().morale)
        val twice = player.withNegativeMorale().withNegativeMorale()
        assertEquals(Morale.NEGATIVE, twice.morale)
        assertTrue(twice.discardHand)
        assertFalse(twice.turnEnded().discardHand)
        val undead = PlayerState("N", faction = "Necropolis")
        assertEquals(undead, undead.withNegativeMorale())
        assertEquals(undead, undead.withPositiveMorale())
    }

    @Test
    fun `building pays the cost and uses the token`() {
        val hall = Building("City Hall", 2, "city-hall", cost = Cost(gold = 10, materials = 4))
        val player = PlayerState("P", pool = Purse(12, 5, 0)).built(BuildingStep(hall, isFirst = false))
        assertEquals(Purse(2, 1, 0), player.pool)
        assertEquals(setOf(TownAction.BUILD), player.usedActions)
        assertEquals(setOf("City Hall"), player.buildings)
    }

    @Test
    fun `a tile with two buildings is built in two steps`() {
        for (town in TestContent.repository.towns) {
            assertEquals(town.faction, 8, town.steps.size)
            val (first, second) = town.steps.filter { it.tile.double }
            assertTrue("The upper building comes first", first.isFirst && !second.isFirst && first.cost == null)
            val none = PlayerState("P", faction = town.faction, pool = Purse(40, 20, 7))
            val one = none.built(first)
            assertEquals("Its price is only on the Town Board, so it is paid by hand", none.pool, one.pool)
            assertEquals(listOf(first.tile to true), one.tiles(town))
            val both = one.built(second)
            assertEquals(listOf(first.tile to false), both.tiles(town))
            assertEquals("${first.tile.slot}", boardPlaces(both.tiles(town)))
            assertEquals("${first.tile.slot}r", boardPlaces(one.tiles(town)))
            assertEquals(both, none.with(second).copy(pool = both.pool, usedActions = both.usedActions))
            assertEquals(one, both.without(second).copy(pool = one.pool))
            assertEquals("The second one cannot stand alone", emptyList<Any>(), both.without(first).tiles(town))
        }
    }

    @Test
    fun `games of version 0_8 only know the second building of a tile`() {
        val town = TestContent.repository.town("Castle")!!
        val old = PlayerState("P", faction = "Castle", buildings = setOf("Blacksmith", "City Hall"))
        assertEquals("2+3", boardPlaces(old.tiles(town)))
        assertEquals(listOf("City Hall", "bronze", "Blacksmith"), town.steps.filter(old::has).map { it.id })
    }

    @Test
    fun `the starting buildings of the scenario stand on the Town Board`() {
        fun tiles(scenario: String, vararg factions: String): List<String> =
            factory.create("1", 0, "", SetupConfig(scenario, factions.map { Seat(it, it) })).players.map { boardPlaces(it.tiles(TestContent.repository.town(it.faction!!)!!)) }
        // Bronze Dwelling, City Hall and Citadel. The Dwelling of the Castle shares its tile with the Blacksmith, the Citadel of the Rampart with the Saplings.
        assertEquals(listOf("2+3r+6", "1+4+6", "1+2r+5"), tiles("mb-core/all-for-one", "Castle", "Necropolis", "Rampart"))
        assertEquals("The Introduction Scenario gives the Bronze Dwelling", listOf("1", "1"), tiles("intro/introduction-scenario", "Necropolis", "Dungeon"))
        assertEquals(listOf("-"), tiles("battlefield/bf-skirmish-short", "Castle"))
    }

    @Test
    fun `a session survives saving and loading`() {
        val combat = CombatState(Opponent.NEUTRAL, attacker = 0, fieldLevel = 3).with(Fighter(0, Side.ATTACKER, "Griffins", few = CardValues(2, 0, 4, 6)))
        val session = session(0, 1).copy(combat = combat, score = listOf(mapOf(1 to 2)), notes = "Příště začíná Petr").withCountdown("Čas", 3)
        val text = Json.encodeToString(GameSession.serializer(), session)
        assertEquals(session, Json.decodeFromString(GameSession.serializer(), text))
    }

    @Test
    fun `a scenario fills in its starting values`() {
        val seats = listOf(Seat("Anna", "Castle", "castle/catherine-knight"), Seat("Petr", "Dungeon"), Seat("Eva", "Necropolis"))
        val session = factory.create("1", 5, "All for One", SetupConfig("mb-core/all-for-one", seats))
        val scenario = TestContent.repository.scenario("mb-core/all-for-one")!!
        assertEquals(11, session.lastRound)
        assertEquals("Heroes start at level 3", listOf(3, 3, 3), session.players.map { it.level })
        assertEquals(Purse.of(scenario.resources), session.players[0].pool)
        assertEquals(Purse.of(scenario.income), session.players[1].income)
    }

    @Test
    fun `starting units are read only when the text is clear`() {
        val units = TestContent.repository.units
        fun read(faction: String, vararg lines: String) =
            StartingArmy(units, faction).read(lines.map { cz.homm3guide.content.LText(it) }).map { (unit, pack) -> unit.name to pack }
        assertEquals(listOf("Griffins", "Halberdiers", "Marksmen"), read("Castle", "3 x Few Bronze units").map { it.first }.sorted())
        assertEquals(listOf("Gargoyles" to true), read("Tower", "A Pack of Gargoyles"))
        assertEquals(listOf("Dwarves" to false), read("Rampart", "a Few Dwarves"))
        assertEquals(emptyList<Any>(), read("Castle", "Rogue (Bronze neutral unit card)", "A Pack of Gargoyles"))
    }

    @Test
    fun `scenarios with only Resource rounds and a level cap are respected`() {
        val session = factory.create("1", 0, "Homecoming", SetupConfig("mb-core/homecoming", listOf(Seat("Anna", "Castle"))))
        assertEquals(RoundType.RESOURCE, session.copy(round = 2).roundType)
        assertEquals(4, session.maxLevel)
        assertEquals(4, session.players[0].withExperience(20, session.maxLevel).level)
    }

    @Test
    fun `the Battlefield modes start with their printed values`() {
        val seats = listOf(Seat("A", "Castle"), Seat("B", "Dungeon"))
        fun start(mode: String) = factory.create("id", 0, "Battle", SetupConfig("battlefield/bf-$mode", seats, battlefieldBoard = true))
        val adventure = start("adventure-large")
        assertEquals(16, adventure.lastRound)
        assertEquals(Purse(15, 3, 1), adventure.players[1].pool)
        assertEquals(Purse(10, 0, 0), adventure.players[1].income)
        assertTrue("the booklet names no starting units", adventure.players.all { it.army.isEmpty() })
        val expected = mapOf("skirmish-large" to Triple(7, 7, true), "skirmish-medium" to Triple(5, 5, true), "skirmish-short" to Triple(3, 5, false))
        for ((mode, values) in expected) {
            for (player in start(mode).players) assertEquals(mode, values, Triple(player.level, player.army.size, player.army.all { it.pack }))
        }
    }

    @Test
    fun `the tutorial starts with its printed values`() {
        val seats = listOf(Seat("A", "Necropolis", "necropolis/tamika-death-knight"), Seat("B", "Dungeon", "dungeon/mutare-overlord"))
        val session = factory.create("1", 0, "Tutorial", SetupConfig("intro/introduction-scenario", seats))
        assertEquals(Purse(15, 4, 1), session.players[0].pool)
        assertEquals(Purse(10, 2, 1), session.players[0].income)
        assertEquals(listOf("Skeletons", "Wraiths", "Zombies"), session.players[0].army.map { it.name }.sorted())
        assertEquals(listOf("Evil Eyes", "Harpies", "Troglodytes"), session.players[1].army.map { it.name }.sorted())
    }
}
