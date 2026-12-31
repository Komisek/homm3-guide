// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.engine

import cz.homm3guide.content.Confidence
import cz.homm3guide.content.Lang
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SetupPlannerTest {
    private val content = TestContent.repository
    private val planner = SetupPlanner(content, content.storage)
    private val castle = Seat("Anna", "Castle", "castle/catherine-knight")
    private val dungeon = Seat("Petr", "Dungeon", "dungeon/mutare-overlord")

    private fun SetupPlan.step(id: String) = steps.first { it.id == id }
    private fun PlannedStep.texts(kind: LineKind) = parts.flatMap { it.lines }.filter { it.kind == kind }.map { it.text.en }

    @Test
    fun `every scenario gives a complete plan without open placeholders`() {
        for (head in content.scenarioHeads) {
            val players = head.players.min ?: 2
            val seats = content.factions.take(players).map { (faction, _) ->
                Seat(faction, faction, content.heroes.first { it.faction == faction }.id)
            }
            for (difficulty in Difficulty.entries) {
                val plan = planner.plan(SetupConfig(head.id, seats, difficulty))
                val least = if (GameKind.of(head) in listOf(GameKind.ADVENTURE, GameKind.SKIRMISH)) 14 else 20
                assertTrue("${head.id}: only ${plan.steps.size} steps", plan.steps.size >= least)
                assertEquals(head.id, (1..plan.steps.size).toList(), plan.steps.map { it.number })
                assertEquals("${head.id}: ids", plan.parts.size, plan.parts.map { it.id }.toSet().size)
                for (line in plan.parts.flatMap { it.lines }) {
                    for (text in listOf(line.text.en, line.text[Lang.CS])) {
                        assertTrue("${head.id}: empty line", text.isNotBlank())
                        assertTrue("${head.id}: open placeholder in '$text'", !text.contains(Regex("[{}]|\\bnull\\b")))
                    }
                }
            }
        }
    }

    @Test
    fun `values of the scenario are used and missing ones are named as missing`() {
        val plan = planner.plan(SetupConfig("mb-core/monks-retreat", listOf(castle, dungeon)))
        val scenario = content.scenario("mb-core/monks-retreat")!!
        val resources = plan.step("resources").texts(LineKind.VALUE)
        assertTrue(resources.toString(), resources.all { it.contains("${scenario.resources!!.gold} Gold") })
        assertEquals("The game lasts 7 rounds.", plan.step("round-tracker").texts(LineKind.VALUE).first())
        assertEquals(RoundLimit(7, 7), plan.rounds)
        val silent = content.scenarioHeads.mapNotNull { content.scenario(it.id) }.first { it.income?.isPrinted == false }
        val lines = planner.plan(SetupConfig(silent.id, listOf(castle))).step("income").texts(LineKind.MISSING)
        assertTrue(lines.toString(), lines.any { it.contains("not printed in the book") })
    }

    @Test
    fun `the starting deck has nine cards for every Hero`() {
        for (hero in content.heroes) {
            assertEquals(hero.id, 9, hero.startingDeckSize)
            assertEquals(hero.id, 9, startingDeck(content, hero).sumOf { it.count!! })
        }
        val plan = planner.plan(SetupConfig("mb-core/monks-retreat", listOf(castle, dungeon)))
        assertEquals("2 Attack, 2 Defense, 1 Power, 1 Knowledge", plan.step("statistic-cards").parts[0].lines.last().text.en)
        assertEquals("Check: 9 cards", plan.step("shuffle").parts[0].lines.last().text.en)
    }

    @Test
    fun `steps for every player repeat in seating order`() {
        val plan = planner.plan(SetupConfig("mb-core/monks-retreat", listOf(castle, dungeon)))
        assertEquals(listOf("hero/0", "hero/1"), plan.step("hero").parts.map { it.id })
        assertEquals(listOf(null), plan.step("map").parts.map { it.seat })
    }

    @Test
    fun `an open Hero or faction reads as something to choose`() {
        val plan = planner.plan(SetupConfig("mb-core/monks-retreat", listOf(Seat("Anna", "Castle"), Seat("Petr"))))
        assertEquals(listOf("Choose a Hero of Castle.", "Choose a Hero of your faction."), plan.step("hero").texts(LineKind.VALUE))
    }

    @Test
    fun `components of both boxes are found where they are`() {
        val stronghold = Seat("Eva", "Stronghold", content.heroes.first { it.faction == "Stronghold" }.id)
        val plan = planner.plan(SetupConfig("mb-core/monks-retreat", listOf(castle, stronghold)))
        val kits = plan.step("kit").parts
        fun boxes(part: PlannedPart, family: String) = part.take.flatMap { it.places }.filter { it.family.family == family }.map { it.family.box }.toSet()
        assertEquals(setOf("B1"), boxes(kits[0], "town-boards"))
        assertEquals(setOf("B2"), boxes(kits[1], "town-boards"))
        val sealed = plan.step("ability-specialty").parts[1]
        assertTrue("the sealed pack is mentioned", sealed.lines.any { it.kind == LineKind.WARNING && it.text.en.contains("sealed") })
        assertEquals(listOf("C8, C9"), plan.step("models").parts[0].take.single().places.map { it.cavity })
    }

    @Test
    fun `an unknown place stays unknown`() {
        val plan = planner.plan(SetupConfig("mb-core/monks-retreat", listOf(castle, dungeon)))
        val tracker = plan.step("round-tracker").parts[0].take.first { it.places.first().family.family == "round-tracker" }.places.single()
        assertEquals(Confidence.UNKNOWN, tracker.family.confidence)
        assertTrue(tracker.units.isEmpty())
    }

    @Test
    fun `without a storage profile the plan has no places`() {
        val plan = SetupPlanner(content, null).plan(SetupConfig("mb-core/monks-retreat", listOf(castle, dungeon)))
        assertTrue(plan.parts.flatMap { it.take }.all { it.places.isEmpty() })
    }

    @Test
    fun `tile pools are split by the owned products`() {
        // The pool of this scenario mixes Core and Rampart tiles.
        val config = SetupConfig("mb-sg2/a-devilish-plan", listOf(Seat("Eva", "Inferno")))
        val everything = planner.plan(config).step("map")
        val some = SetupPlanner(content, content.storage, setOf("core", "sg-regular", "inferno")).plan(config).step("map")
        assertTrue(everything.texts(LineKind.VALUE).any { it.contains("chosen from: F3, F6, F9, F10, F11, F12") })
        assertTrue(everything.texts(LineKind.WARNING).none { it.startsWith("Not in your collection") })
        assertTrue(some.texts(LineKind.VALUE).contains("From your products: F3, F6, F9"))
        assertTrue(some.texts(LineKind.WARNING).any { it.startsWith("Not in your collection: F10, F11, F12") })
    }

    @Test
    fun `expansions bring their parts and special rules are listed last`() {
        val plan = planner.plan(SetupConfig("mb-conflux/deluge", listOf(castle, dungeon, Seat("Eva", "Conflux"))))
        val extras = plan.step("extras")
        assertTrue(extras.parts[0].take.any { it.label.en == "Monolith tokens" && it.count == 12 })
        assertTrue(extras.related.any { it.target == "rules/modules/monoliths" })
        assertEquals("special-rules", plan.steps.last().id)
        val battlefield = planner.plan(SetupConfig("mb-core/monks-retreat", listOf(castle, dungeon), battlefieldBoard = true))
        assertTrue(battlefield.step("extras").parts[0].take.any { it.places.any { p -> p.family.family == "battlefield-board" } })
    }

    @Test
    fun `spoilers never appear in the plan`() {
        for (head in content.scenarioHeads.filter { it.campaign != null }) {
            val spoilers = content.scenario(head.id)!!.rules.filter { it.spoiler }.map { it.t.en }.toSet()
            val lines = planner.plan(SetupConfig(head.id, listOf(castle))).parts.flatMap { it.lines }.map { it.text.en }
            assertTrue(head.id, lines.none { it in spoilers })
        }
    }

    @Test
    fun `the Introduction Scenario follows its own booklet`() {
        val seats = listOf(Seat("A", "Necropolis", "necropolis/tamika-death-knight"), Seat("B", "Dungeon", "dungeon/mutare-overlord"))
        val plan = planner.plan(SetupConfig("intro/introduction-scenario", seats))
        assertEquals(25, plan.steps.size)
        assertEquals("the booklet lies in box 2", "B2", plan.steps[0].parts[0].take.single().places.single().family.box)
        val tiles = plan.steps[1].parts[0]
        assertTrue(tiles.lines.first().text.en.contains("S1, S2, F4, F5, F7, F8, N1 and N2"))
        assertEquals("B1", tiles.take.single().places.single().family.box)
        assertTrue(plan.steps.all { step -> step.cites.isNotEmpty() })
    }

    @Test
    fun `the Battlefield modes have a setup of their own`() {
        val seats = listOf(castle, dungeon)
        val adventure = planner.plan(SetupConfig("battlefield/bf-adventure-medium", seats, battlefieldBoard = true))
        assertTrue(adventure.steps.none { it.id in listOf("map", "neutral-decks", "bonus", "astrologers", "combat-board") })
        assertEquals(RoundLimit(13, 13), adventure.rounds)
        assertTrue(adventure.step("bf-round").texts(LineKind.VALUE).any { "13" in it })
        assertEquals(
            listOf("Starting income: 10 Gold, 0 Building Materials, 0 Valuables", "Starting resources: 15 Gold, 3 Building Materials, 1 Valuables"),
            adventure.step("bf-town").parts[0].lines.filter { it.kind == LineKind.VALUE }.map { it.text.en },
        )
        assertTrue("no difficulty in this mode", adventure.step("scenario").texts(LineKind.VALUE).none { "Normal" in it })
        val models = adventure.step("bf-kit").parts[0].take.single { it.places.any { p -> p.family.family == "models" } }
        assertEquals("all 7 unit models of the Castle", 7, models.places.sumOf { it.cavity!!.split(", ").size })

        val skirmish = planner.plan(SetupConfig("battlefield/bf-skirmish-short", seats, battlefieldBoard = true))
        assertTrue(skirmish.steps.none { it.id == "bf-town" || it.id == "bf-round" })
        val template = skirmish.step("bf-template").parts[1].lines.filter { it.kind == LineKind.VALUE }.map { it.text.en }
        assertTrue(template.toString(), "Hero level: 3" in template && template.any { it.startsWith("Unit cards: Bronze and Silver") })
        assertEquals((1..skirmish.steps.size).toList(), skirmish.steps.map { it.number })

        // On the board of a normal game nothing changes but the board.
        val regular = planner.plan(SetupConfig("battlefield/bf-regular-games", seats, battlefieldBoard = true))
        assertTrue(regular.steps.any { it.id == "map" } && regular.steps.none { it.id.startsWith("bf-") })
    }

    @Test
    fun `a free game has a plan too`() {
        val plan = planner.plan(SetupConfig(null, listOf(castle, dungeon), Difficulty.HARD))
        assertTrue(plan.step("scenario").texts(LineKind.VALUE).single().startsWith("Free game"))
        assertTrue(plan.step("bonus").texts(LineKind.VALUE).single().startsWith("Hard: "))
        assertTrue(plan.steps.none { it.id == "ai" || it.id == "special-rules" || it.id == "extras" })
        assertNotNull(plan.step("neutral-decks"))
    }

    @Test
    fun `put-away covers what the setup took out`() {
        val plan = planner.plan(SetupConfig("mb-core/monks-retreat", listOf(castle, dungeon)))
        val away = PutAwayPlanner(content.storage).plan(plan)
        assertEquals("a Core game only needs box 1", listOf("B1"), away.boxes.map { it.box.id })
        val taken = plan.parts.flatMap { it.take }.flatMap { it.places }.map { it.family.family }.toSet()
        assertEquals(taken, away.sweep.map { it.id.substringAfterLast('/') }.toSet())
        assertEquals(away.ids.size, away.ids.toSet().size)
        val everything = PutAwayPlanner(content.storage).plan(null)
        assertEquals(listOf("B1", "B2"), everything.boxes.map { it.box.id })
    }
}
