// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.engine

import cz.homm3guide.content.KitPart
import cz.homm3guide.content.Lang
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The setup names the exact parts: with a picture, the right number, and in the colours of the players. */
class KitFinderTest {
    private val content = TestContent.repository
    private val planner = SetupPlanner(content, content.storage)
    private val castle = Seat("Anna", "Castle", "castle/catherine-knight")
    private val dungeon = Seat("Petr", "Dungeon", "dungeon/mutare-overlord")

    private fun plan(scenario: String?, vararg seats: Seat, battlefield: Boolean = false) = planner.plan(SetupConfig(scenario, seats.toList(), battlefieldBoard = battlefield))
    private fun SetupPlan.step(id: String) = steps.first { it.id == id }
    private fun PlannedStep.parts(seat: Int = 0): List<KitPart> = parts[seat].take.flatMap { it.parts }
    private fun PlannedStep.draw(seat: Int = 0): List<String> = parts[seat].draw
    private fun List<KitPart>.shown() = map { "${it.count ?: "?"} ${it.name.en}" }

    private fun seat(faction: String) = Seat(faction, faction, content.heroes.first { it.faction == faction }.id)

    /** Every scenario with every number of players, with the factions in turns. */
    private fun allPlans(): Sequence<Pair<String, SetupPlan>> = sequence {
        val factions = content.factions.map { it.first }
        content.scenarioHeads.forEachIndexed { index, head ->
            for (players in (head.players.min ?: 1)..(head.players.max ?: head.players.min ?: 2)) {
                val seats = List(players) { seat(factions[(index + it) % factions.size]) }
                yield("${head.id} for $players" to planner.plan(SetupConfig(head.id, seats, battlefieldBoard = index % 2 == 0)))
            }
        }
        for (faction in factions) yield("free $faction" to plan(null, seat(faction), Seat("open"), Seat("half", faction = "Castle"), battlefield = true))
    }

    @Test
    fun `every part of every plan has a picture and a name`() {
        var count = 0
        for ((where, plan) in allPlans()) {
            for (part in plan.parts.flatMap { it.take }.flatMap { it.parts }) {
                val official = part.instead ?: part.pic
                assertNotNull("$where: $official", content.pictures.pictures[official])
                assertTrue("$where: ${part.pic}", part.pic in content.pictures.pictures || part.pic in content.pictures.web)
                assertTrue("$where: ${part.name}", part.name.en.isNotBlank() && !part.name[Lang.CS].contains(Regex("[{}]|null")))
                assertTrue("$where: ${part.name} x ${part.count}", part.count == null || part.count!! > 0)
                count++
            }
        }
        assertTrue("$count", count > 10_000)
    }

    @Test
    fun `whatever is taken is shown, unless the game leaves it open`() {
        // The models of the units of the base game have no pictures of their own, and a game without a scenario has no named tiles.
        for ((where, plan) in allPlans()) {
            for (step in plan.steps) for (part in step.parts) for (take in part.take) {
                val seat = part.seat?.let { plan.step("hero").parts[it] }
                val isOpen = seat != null && "Choose a Hero" in seat.lines.last().text.en
                val isCoreModels = step.id == "bf-kit" && take.family == "models"
                val isUnprinted = step.id == "map" && take.family == "map-tiles"
                if (take.parts.isEmpty()) assertTrue("$where: ${step.id} ${take.label.en}", isOpen || isCoreModels || isUnprinted)
            }
        }
    }

    @Test
    fun `a faction kit is complete`() {
        for ((faction, _) in content.factions) {
            val kit = plan(null, seat(faction)).step("kit").parts[0].take
            assertEquals(faction, listOf(8, 7, 1, 3, 3), kit.map { it.parts.size })
            assertEquals(faction, 20, kit[2].parts.single().count)
            // Nothing is there twice, and everything belongs to this faction.
            val pictures = kit.flatMap { it.parts }.map { it.pic }
            assertEquals(faction, pictures.size, pictures.toSet().size)
            assertEquals(faction, content.units.filter { it.faction == faction && it.id.startsWith(content.town(faction)!!.product) }.map { it.pics.first() }.toSet(), kit[1].parts.map { it.pic }.toSet())
        }
    }

    @Test
    fun `the cards of a Hero are those of this Hero`() {
        for (hero in content.heroes) {
            val plan = plan(null, Seat("A", hero.faction, hero.id))
            assertEquals(hero.id, listOf("1 ${hero.name}"), plan.step("hero").parts().shown())
            assertEquals(hero.id, hero.pics.first(), plan.step("hero").parts().single().pic)
            val statistics = plan.step("statistic-cards").parts()
            assertEquals(hero.id, hero.attack + hero.defense + hero.power + hero.knowledge, statistics.sumOf { it.count!! })
            assertEquals(hero.id, hero.magicArrows, plan.step("magic-arrow").parts().single().count)
            assertEquals(hero.id, listOf("1 ${hero.ability}", "1 ${hero.specialty} I"), plan.step("ability-specialty").parts().shown())
            assertEquals(hero.id, listOf("I", "IV", "VI").map { "1 ${hero.specialty} $it" }, plan.step("kit").parts[0].take.last().parts.shown())
        }
    }

    @Test
    fun `what every player takes is told from the piles for the whole table`() {
        // Catherine and Mutare need the same Statistic cards and one Magic Arrow each.
        val plan = plan("mb-core/brave-new-world", castle, dungeon)
        for (id in listOf("statistic-cards", "magic-arrow")) {
            val (anna, petr) = plan.step(id).parts.map { it.take }
            assertEquals(id, anna, petr)
            assertTrue(id, anna.isNotEmpty() && anna.all { it.isPersonal })
        }
        // Every player takes some of the resource tokens, but the numbers are those of the pile.
        assertTrue(plan.step("resources").parts.flatMap { it.take }.none { it.isPersonal })
        for ((where, one) in allPlans()) {
            for (part in one.parts.filter { it.seat == null }) assertTrue("$where: ${part.id}", part.take.none { it.isPersonal })
            for (part in one.steps.filter { it.id in listOf("hero", "kit", "bf-kit", "models") }.flatMap { it.parts }) assertTrue("$where: ${part.id}", part.take.all { it.isPersonal })
        }
    }

    @Test
    fun `without a Hero the choice is shown, without a number`() {
        val plan = plan("mb-core/monks-retreat", Seat("Anna", "Castle"), Seat("Petr"))
        val heroes = plan.step("hero").parts(0)
        assertEquals(content.heroes.filter { it.faction == "Castle" }.map { "? ${it.name}" }, heroes.shown())
        assertEquals(emptyList<KitPart>(), plan.step("hero").parts(1))
        assertEquals(listOf("? Attack", "? Defense", "? Power", "? Knowledge"), plan.step("statistic-cards").parts(1).shown())
        // Heroes of products that somebody does not own are no choice.
        val core = SetupPlanner(content, null, setOf("core")).plan(SetupConfig(null, listOf(Seat("Anna", "Castle"))))
        assertTrue(core.step("hero").parts().all { part -> content.heroes.any { it.product == "core" && it.name == part.name.en } })
    }

    @Test
    fun `starting units are the cards that the scenario means`() {
        fun units(scenario: String, vararg seats: Seat) = plan(scenario, *seats).step("combat-board").parts[0].take.filter { it.isAtHand }.flatMap { it.groups }.associate { it.owner!!.en to it.parts.shown() }
        // Two bronze units with the highest cost.
        assertEquals(
            mapOf(
                "Anna" to listOf("1 Griffins, Few side up", "1 Marksmen, Few side up"),
                "Petr" to listOf("1 Evil Eyes, Few side up", "1 Harpies, Few side up"),
            ),
            units("mb-core/monks-retreat", castle, dungeon).mapValues { (_, parts) -> parts.sorted() },
        )
        assertEquals(listOf("1 Goblins, Pack side up", "1 Wolf Raiders, Pack side up"), units("mb-stronghold/harvest", seat("Stronghold")).values.single())
        assertEquals(listOf("1 Gnolls, Few side up", "1 Rogues"), units("mb-fortress/farming-towns", seat("Fortress")).values.single())
        // Liches and Vampires cost the same, so the player chooses.
        assertEquals(listOf("? Liches, Few side up", "? Vampires, Few side up"), units("mb-core/unholy-quest", seat("Necropolis")).values.single())
        // The pictures of Pack sides come from another source. Without them the card is shown from the front.
        val pack = plan("mb-stronghold/harvest", seat("Stronghold")).step("combat-board").parts[0].take.last().parts.first()
        val front = content.unit("stronghold/stronghold/goblins")!!.pics.first()
        if (content.pictures.sites.isEmpty()) {
            assertEquals(front to null, pack.pic to pack.instead)
        } else {
            assertTrue(pack.pic in content.pictures.web)
            assertEquals(front, pack.instead)
        }
        // A scenario without printed units shows none.
        assertTrue(plan(null, castle).step("combat-board").parts[0].take.none { it.isAtHand })
    }

    @Test
    fun `starting buildings lie on their places with the right side up`() {
        // A Bronze Dwelling, a Citadel and a Mage Guild.
        val plan = plan("mb-core/monks-retreat", castle, dungeon)
        val names = plan.step("town-board").parts(0).map { it.name.en }
        assertEquals(setOf("Bronze Dwelling", "Citadel", "Mage Guild"), names.toSet())
        for ((faction, _) in content.factions) {
            val town = content.town(faction)!!
            val placed = plan("mb-core/monks-retreat", seat(faction), castle).step("town-board")
            assertEquals(faction, 3, placed.parts(0).size)
            for (part in placed.parts(0)) {
                val tile = town.buildings.single { part.pic in it.pics }
                // The front of a tile with two buildings would show one that is not built yet.
                assertEquals("$faction ${tile.name}", tile.double, part.pic == tile.pics[1])
            }
            val slots = placed.draw(0).first().substringAfterLast('/').split('+')
            assertEquals(faction, town.buildings.filter { it.kind in listOf("bronze", "citadel", "mage-guild") }.map { "${it.slot}${if (it.double) "r" else ""}" }, slots)
        }
        // The Castle Gate of the Inferno shares its tile with a Dwelling. When both are built, the front lies up.
        val inferno = plan("mb-sg2/strike-the-iron-while-its-cold", seat("Inferno")).step("town-board")
        val gate = content.town("Inferno")!!.buildings.single { it.name == "Castle Gate" }
        assertEquals(gate.double, inferno.parts().any { it.pic == gate.pics[0] && "+" in it.name.en })
        // A Town that lacks a building gets nothing for it.
        assertEquals(3, plan("mb-sg2/strike-the-iron-while-its-cold", castle).step("town-board").parts().size)
    }

    @Test
    fun `tiles are named, or lie with their backs up`() {
        val named = plan("mb-sg2/a-devilish-plan", seat("Inferno")).step("map").parts()
        assertTrue(named.shown().toString(), named.any { it.name.en == "S6: Inferno" && it.count == 1 })
        assertTrue("a pool shows the back", named.any { it.count != null && it.count!! > 1 && it.pic == content.backPicture("II-III") })
        // Without named tiles everybody takes the Starting tile of the own faction.
        val free = plan("mb-core/monks-retreat", castle, dungeon).step("map").parts()
        assertEquals(listOf("1 S3: Castle", "1 S2: Dungeon"), free.take(2).shown())
        assertEquals(listOf("S3: Hrad", "S2: Kobky"), free.take(2).map { it.name[Lang.CS] })
        // Tokens for the map have their own pictures.
        val gates = plan("mb-stronghold/dwarven-tunnels", castle, dungeon).step("map").parts()
        assertTrue(gates.shown().toString(), gates.any { it.name.en == "Subterranean Gate" })
    }

    @Test
    fun `every number of tiles is the one of the scenario`() {
        for ((where, plan) in allPlans()) {
            val head = content.scenarioHeads.firstOrNull { where.startsWith(it.id + " ") } ?: continue
            val scenario = content.scenario(head.id) ?: continue
            val players = where.substringAfterLast(' ').toInt()
            val counts = scenario.tiles.map { it.countFor(players) }
            if (null in counts || plan.steps.none { it.id == "map" }) continue
            assertEquals(where, counts.sumOf { it!! }, plan.step("map").parts().sumOf { it.count!! })
        }
    }

    @Test
    fun `drawings show the values of this game`() {
        val plan = plan("mb-core/monks-retreat", castle, dungeon)
        assertEquals(listOf("map"), plan.step("map").draw())
        assertEquals(listOf("level/1/castle/catherine-knight"), plan.step("level").draw(0))
        assertEquals("track/1", plan.step("round-tracker").draw().first())
        val income = content.scenario("mb-core/monks-retreat")!!.income!!
        assertTrue(plan.step("income").draw(1).single().startsWith("town/Dungeon/${income.gold}-${income.materials}-${income.valuables}/"))
        // An income that the book does not print stays open, and a free game has no map to show.
        val free = plan(null, castle, Seat("open"))
        assertEquals(listOf("town/Castle/?-?-?/-"), free.step("income").draw(0))
        assertEquals(listOf("town/-/?-?-?/-"), free.step("income").draw(1))
        assertEquals(listOf("level/1/-"), free.step("level").draw(1))
        assertEquals(emptyList<String>(), free.step("map").draw())
        assertEquals(listOf("area/town-board+buildings"), free.step("town-board").draw(0))
        val high = content.scenarioHeads.mapNotNull { content.scenario(it.id) }.first { it.startLevel > 1 }
        assertTrue(plan(high.id, castle).step("level").draw().single().startsWith("level/${high.startLevel}/"))
    }

    @Test
    fun `the Introduction Scenario shows the parts of both sides`() {
        val plan = plan("intro/introduction-scenario", Seat("A", "Necropolis"), Seat("B", "Dungeon"))
        fun step(n: Int) = plan.step("tutorial/$n")
        assertEquals(listOf("S1: Necropolis", "S2: Dungeon", "F4", "F5", "F7", "F8", "N1", "N2").sorted(), step(1).parts().map { it.name.en }.sorted())
        assertEquals(setOf("Tamika", "Mutare"), step(6).parts().map { it.name.en }.toSet())
        assertEquals(listOf(8, 8), listOf("Necropolis", "Dungeon").map { faction -> step(8).parts().count { part -> part.pic in (content.town(faction)!!.pics + content.town(faction)!!.buildings.flatMap { it.pics }) } })
        assertEquals(2, step(9).draw().size)
        assertTrue(step(19).draw().all { it.contains("/10-0-0/") && it.endsWith("r") || !content.town(it.split('/')[1])!!.buildings.first { b -> b.kind == "bronze" }.double })
        assertEquals("intro-scenario/1/intro-cover", plan.steps[0].parts().single().pic)
        // Both decks have nine cards, and it is said whose they are.
        val decks = step(17).parts[0].take.single().groups
        assertEquals(listOf("Tamika (Necropolis)", "Mutare (Dungeon)"), decks.map { it.owner!!.en })
        assertEquals(listOf(9, 9), decks.map { deck -> deck.parts.sumOf { it.count!! } })
        assertEquals(tutorialDecks(), decks.map { deck -> deck.parts.associate { it.name.en.lowercase() to it.count!! } })
    }

    /** The decks as the booklet lists them. */
    private fun tutorialDecks() = listOf("Necropolis", "Dungeon").map { side ->
        content.tutorial.decks.single { side in it.player || content.tutorial.sides.single { s -> s.faction == side }.hero in it.player }
            .cards.associate { it.name.en.lowercase().replace("(specialty card i)", "i") to it.count }
    }

    @Test
    fun `a siege and the Battlefield board name what they need beyond the usual table`() {
        assertEquals(emptyList<PlannedTake>(), planner.combatParts(siege = false, battlefieldBoard = false))
        val siege = planner.combatParts(siege = true, battlefieldBoard = false).single()
        assertEquals(listOf("1 Gate", "1 Wall 1", "1 Wall 2", "1 Wall 3", "1 Arrow Tower"), siege.parts.shown())
        assertTrue("the Walls lie with the side up on which they stand", siege.parts.dropLast(1).all { it.pic.startsWith("cg-core/18/reverse-") })
        assertEquals("B1", siege.places.single().family.box)

        val board = planner.combatParts(siege = false, battlefieldBoard = true)
        assertEquals(listOf(1, 10, 1), board.map { take -> take.parts.sumOf { it.count!! } })
        val both = planner.combatParts(siege = true, battlefieldBoard = true)
        // Four Walls and the Gate are sides of the obstacle tokens, so there are no cards and no Arrow Tower.
        assertEquals(listOf(1, 5, 1), both.map { take -> take.parts.sumOf { it.count!! } })
        assertTrue(both.flatMap { it.parts }.none { "Wall 1" in it.name.en || "Arrow Tower" in it.name.en })
        for (take in board + both) {
            assertEquals(take.label.en, listOf(take.family), take.places.map { it.family.family })
            for (part in take.parts) assertTrue(part.pic, part.pic in content.pictures.pictures)
        }
    }

    @Test
    fun `the parts that only one scenario needs have their numbers and places`() {
        val step = plan("mb-rampart/final-peace", seat("Rampart")).step("extras").parts.single()
        val extras = planner.extras(content.scenario("mb-rampart/final-peace")!!)
        assertEquals("the setup and the page of the scenario show the same", extras, step.take.take(extras.size))
        val (model, units, spells) = extras
        assertEquals("1 x Hero model for an enemy: Necropolis", "${model.count} x ${model.label.en}")
        assertEquals("N8, N9", model.places.single().cavity)
        assertEquals("either of the two models of the faction will do", 2, model.parts.size)
        assertEquals("unit-cards", units.family)
        assertEquals(listOf("Skeletons", "Zombies", "Vampires", "Liches", "Dread Knights"), units.parts.map { it.name.en })
        assertEquals(listOf("2 Stone Skin"), spells.parts.shown())
    }

    @Test
    fun `the extra parts of every scenario are complete`() {
        var count = 0
        for (head in content.scenarioHeads) for (take in planner.extras(content.scenario(head.id) ?: continue)) {
            val where = "${head.id}: ${take.label.en}"
            assertTrue(where, take.parts.isNotEmpty() && take.places.isNotEmpty())
            assertTrue("$where: the number stands before the parts or with them", take.count == null || take.parts.none { it.count != null })
            // The models of the enemies are found by the code of their compartment.
            if (take.family == "models") assertTrue(where, take.places.all { it.cavity != null })
            count++
        }
        assertTrue("$count", count > 150)
    }

    @Test
    fun `the three kinds of AI cards are told apart`() {
        val cards = plan("mb-rampart/final-peace", seat("Rampart")).step("ai").parts.single().take.single()
        assertEquals("ai-cards", cards.family)
        assertEquals(listOf(8, 8, 4), cards.parts.map { it.count })
        assertEquals(3, cards.parts.map { it.pic }.toSet().size)
    }

    @Test
    fun `the book is the one with the scenario`() {
        fun book(scenario: String) = plan(scenario, castle, dungeon).step("scenario").parts[0].take.single()
        assertEquals("Tournament Book", book(content.scenarioHeads.first { it.book == "tournament-book" }.id).label.en)
        assertEquals("cg-battlefield/12/rulebook", book("battlefield/bf-adventure-medium").parts.single().pic)
        assertEquals("Core Mission Book", book("mb-core/monks-retreat").label.en)
        for (head in content.scenarioHeads) assertNotNull(head.book, content.kits.books[head.book])
    }

    @Test
    fun `the numbers of a pile say so when an expansion adds to it`() {
        val config = SetupConfig("mb-core/brave-new-world", listOf(castle, dungeon))
        fun noted(owned: Set<String>, scenario: SetupConfig = config) =
            SetupPlanner(content, content.storage, owned).plan(scenario).steps.flatMap { step -> step.parts.flatMap { it.take }.filter { it.note != null }.map { step.id to it.family } }
        assertEquals(emptyList<Any>(), noted(setOf("core")))
        val withRampart = noted(setOf("core", "rampart"))
        assertTrue("$withRampart", "neutral-decks" to "neutral-cards" in withRampart)
        // Without a list of owned products, the products of the game itself decide.
        val inRampart = noted(emptySet(), SetupConfig("mb-rampart/final-peace", listOf(seat("Rampart"))))
        assertTrue("$inRampart", "neutral-decks" to "neutral-cards" in inRampart)
        // A pile has a note only where its number would be wrong. The parts of one player never grow.
        assertTrue("$withRampart", withRampart.none { (step, _) -> step in setOf("hero", "kit", "level", "income", "statistic-cards") })
        val note = SetupPlanner(content, content.storage, setOf("core", "rampart")).plan(config).step("neutral-decks").parts[0].take.first { it.note != null }.note!!
        assertEquals("Počty jsou ze základní hry. Rozšíření přidávají další.", note[Lang.CS])
    }
}
