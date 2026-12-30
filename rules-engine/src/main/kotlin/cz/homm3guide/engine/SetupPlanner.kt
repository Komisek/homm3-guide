// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.engine

import cz.homm3guide.content.Block
import cz.homm3guide.content.Cite
import cz.homm3guide.content.ContentRepository
import cz.homm3guide.content.GameLength
import cz.homm3guide.content.Hero
import cz.homm3guide.content.LText
import cz.homm3guide.content.Lang
import cz.homm3guide.content.Link
import cz.homm3guide.content.ProductFilter
import cz.homm3guide.content.ResourceSet
import cz.homm3guide.content.Scenario
import cz.homm3guide.content.ScenarioHead
import cz.homm3guide.content.SetupStep
import cz.homm3guide.content.StorageFamily
import cz.homm3guide.content.StorageProfile
import cz.homm3guide.content.StorageUnit
import cz.homm3guide.content.Take
import cz.homm3guide.content.TileNeed

/** GENERAL is the rule for every game, VALUE a number or name of this game, SCENARIO a sentence of the scenario. */
enum class LineKind { GENERAL, VALUE, SCENARIO, WARNING, MISSING }

data class PlannedLine(val kind: LineKind, val text: LText, val cite: Cite? = null)

/** Where a component lies according to the storage profile. [cavity] names the places in the official tray, for example "N8, N9". */
data class PlannedPlace(val family: StorageFamily, val units: List<StorageUnit>, val cavity: String? = null) {
    val state: String? get() = units.firstNotNullOfOrNull { it.state }
}

data class PlannedTake(val label: LText, val count: Int?, val places: List<PlannedPlace>)

/** The part of a step that one player does, or the whole step when [seat] is null. Parts are what gets ticked. */
data class PlannedPart(val id: String, val seat: Int?, val lines: List<PlannedLine>, val take: List<PlannedTake>)

data class PlannedStep(
    val id: String,
    val number: Int,
    val title: LText,
    val cites: List<Cite>,
    val related: List<Link>,
    val rulings: List<String>,
    val parts: List<PlannedPart>,
)

/** Which course a game takes. The two Battlefield modes and the Introduction Scenario have a setup of their own. */
enum class GameKind {
    STANDARD,
    TUTORIAL,
    ADVENTURE,
    SKIRMISH;

    companion object {
        fun of(head: ScenarioHead?): GameKind = when {
            head == null -> STANDARD
            head.kind == "tutorial" -> TUTORIAL
            head.id.contains("bf-adventure") -> ADVENTURE
            head.id.contains("bf-skirmish") -> SKIRMISH
            else -> STANDARD
        }
    }
}

/** The first and the last possible final round. Both are null when the book prints none. */
data class RoundLimit(val first: Int?, val last: Int?) {
    companion object {
        fun of(length: GameLength?, difficulty: Difficulty): RoundLimit {
            if (length == null) return RoundLimit(null, null)
            val exact = length.rounds ?: length.byDifficulty(difficulty.id)
            if (exact != null) return RoundLimit(exact, exact)
            if (length.perDifficulty) return RoundLimit(null, null)
            return RoundLimit(length.min ?: length.max, length.max)
        }
    }
}

data class SetupPlan(val steps: List<PlannedStep>, val rounds: RoundLimit) {
    val parts: List<PlannedPart> get() = steps.flatMap { it.parts }
}

/**
 * Builds the checklist for a game: the general steps of the Rulebook, the values of the scenario, the parts of the
 * expansions in play and the places of the storage profile. Nothing is guessed: what a book does not print is a line of
 * the kind MISSING.
 */
class SetupPlanner(private val content: ContentRepository, private val profile: StorageProfile?, private val owned: Set<String> = emptySet()) {

    fun plan(config: SetupConfig): SetupPlan {
        val head = config.scenarioId?.let { requireNotNull(content.scenarioHead(it)) { "Unknown scenario '$it'" } }
        val kind = GameKind.of(head)
        if (kind == GameKind.TUTORIAL) return SetupPlan(tutorialSteps(head!!), RoundLimit(null, null))
        val game = Game(config, kind, head, head?.let { content.scenario(it.id) })
        val steps = content.setup.filter { kind.name.lowercase() in it.modes.ifEmpty { listOf("standard") } }
            .mapNotNull { step -> game.step(step) }.mapIndexed { index, step -> step.copy(number = index + 1) }
        return SetupPlan(steps, game.rounds)
    }

    // ------------------------------------------------------------------------------------------ places

    /** The places of a family in the boxes that hold one of the [products]. */
    private fun places(family: String, products: Collection<String>, firstOnly: Boolean): List<PlannedPlace> {
        val storage = profile ?: return emptyList()
        val boxes = storage.boxes.filter { box -> box.products.any { it in products } }.map { it.id }
        val found = storage.family(family).filter { it.box == null || it.box in boxes }.sortedBy { boxes.indexOf(it.box) }
        return (if (firstOnly) found.take(1) else found).map { entry -> PlannedPlace(entry, entry.units.mapNotNull(storage::unit)) }
    }

    /** The cavities of a faction in the official trays, for its [kind] "hero" or "unit", if the profile has these trays. */
    private fun modelPlaces(faction: String, kind: String): List<PlannedPlace> {
        val storage = profile ?: return emptyList()
        return content.trays.mapNotNull { tray ->
            val codes = tray.cavities.filter { it.kind == kind && it.group == faction }.map { it.code }
            val unit = storage.boxes.flatMap { it.units }.firstOrNull { it.tray == tray.id }
            val family = storage.family("models").firstOrNull { unit != null && unit.id in it.units }
            if (codes.isEmpty() || unit == null || family == null) null else PlannedPlace(family, listOf(unit), codes.joinToString(", "))
        }
    }

    private fun warnings(take: List<PlannedTake>): List<PlannedLine> =
        take.flatMap { it.places }.mapNotNull { it.state }.distinct().map { PlannedLine(LineKind.WARNING, content.phrase("setup.$it")) }

    // ------------------------------------------------------------------------------------------ tutorial

    private fun tutorialSteps(head: ScenarioHead): List<PlannedStep> {
        val tutorial = content.tutorial
        val first = PlannedStep(
            id = "tutorial/0",
            number = 1,
            title = LText.same(head.title).copy(cs = tutorial.title.cs),
            cites = listOf(Cite(head.book, head.firstPage)),
            related = emptyList(),
            rulings = emptyList(),
            parts = listOf(
                PlannedPart(
                    id = "tutorial/0",
                    seat = null,
                    lines = listOfNotNull(tutorial.choice?.let { PlannedLine(LineKind.SCENARIO, it) }) +
                        PlannedLine(LineKind.VALUE, content.phrase("setup.first-tutorial")),
                    // The booklet came with the second campaign, so look for it next to the later Mission Books.
                    take = listOf(PlannedTake(tutorial.title, 1, places("books", content.products.map { it.id }, false).takeLast(1))),
                ),
            ),
        )
        val steps = tutorial.setup.map { step ->
            val take = step.take.map { family ->
                val places = places(family, listOf(CORE), firstOnly = true)
                PlannedTake(places.firstOrNull()?.family?.title ?: LText.same(family), null, places)
            }
            val lines = listOf(PlannedLine(LineKind.SCENARIO, step.t)) +
                listOfNotNull(PlannedLine(LineKind.WARNING, content.phrase("setup.dice-colour")).takeIf { "dice" in step.take })
            PlannedStep(
                id = "tutorial/${step.n}",
                number = step.n + 1,
                title = step.title ?: LText.same("${step.n}"),
                cites = step.c,
                related = emptyList(),
                rulings = emptyList(),
                parts = listOf(PlannedPart("tutorial/${step.n}", null, lines, take)),
            )
        }
        return listOf(first) + steps
    }

    // ------------------------------------------------------------------------------------------ all other games

    private inner class Game(private val config: SetupConfig, private val kind: GameKind, private val head: ScenarioHead?, private val scenario: Scenario?) {
        val rounds = RoundLimit.of(scenario?.length ?: head?.length, config.difficulty)

        private val book = head?.let { content.document(it.book) }
        private val heroes = config.seats.map { seat -> seat.heroId?.let(content::hero) }
        private val factionProducts = config.seats.map { seat -> seat.faction?.let { content.town(it)?.product } ?: CORE }

        /** Core first, then what the scenario and the factions bring along. */
        private val products: List<String> = (listOf(CORE) + head?.products.orEmpty() + factionProducts).distinct()

        fun step(step: SetupStep): PlannedStep? {
            val parts = if (step.perPlayer) {
                config.seats.indices.map { seat -> part("${step.id}/$seat", seat, step) }
            } else {
                listOfNotNull(part(step.id, null, step).takeIf { isNeeded(step, it) })
            }
            if (parts.isEmpty()) return null
            return PlannedStep(step.id, 0, step.title, step.cites, step.related + extraLinks(step), step.rulings, parts)
        }

        /** The enemy, the extra components and the special rules only have a step when there is something to say. */
        private fun isNeeded(step: SetupStep, part: PlannedPart): Boolean = when (step.slot) {
            "ai", "special" -> part.lines.any { it.kind != LineKind.GENERAL }
            "extras" -> part.lines.any { it.kind != LineKind.GENERAL } || part.take.isNotEmpty()
            else -> true
        }

        private fun part(id: String, seat: Int?, step: SetupStep): PlannedPart {
            val take = when (step.slot) {
                "extras" -> moduleTakes()
                "model" -> listOf(models(step.take.first(), seat!!, "hero"))
                "units" -> step.take.filter { it.family != "combat-board" || !config.battlefieldBoard || head != null }.map { planned(it, listOf(CORE), true) }
                "shared", "neutrals", "ai" -> step.take.map { planned(it, products, false) }
                "map" -> step.take.map { planned(it, tileProducts(), false) }
                "scenario" -> step.take.map { planned(it, listOf(head?.bookProduct ?: CORE), true) }
                else -> step.take.map { take ->
                    if (take.family == "models") models(take, seat!!, "unit") else planned(take, seat?.let { listOf(factionProducts[it]) } ?: products, true)
                }
            }
            val general = step.blocks.mapNotNull { block -> block.t?.let { PlannedLine(LineKind.GENERAL, it, block.c.firstOrNull()) } }
            return PlannedPart(id, seat, general + values(step.slot, seat) + warnings(take), take)
        }

        private fun planned(take: Take, products: Collection<String>, firstOnly: Boolean) =
            PlannedTake(take.label, take.count, places(take.family, products, firstOnly))

        /** The models of one player: the Hero for the map, or the units for the Battlefield board. */
        private fun models(take: Take, seat: Int, kind: String): PlannedTake {
            val cavities = config.seats[seat].faction?.let { modelPlaces(it, kind) }.orEmpty()
            return if (cavities.isEmpty()) planned(take, listOf(factionProducts[seat]), true) else PlannedTake(take.label, take.count, cavities)
        }

        private fun moduleTakes(): List<PlannedTake> = content.modules.filter { it.id in products }.flatMap { module ->
            module.take.map { planned(it, listOf(module.id), true) }
        } + if (config.battlefieldBoard) {
            listOf("battlefield-board", "battlefield-obstacles").map { family ->
                val places = places(family, listOf("battlefield"), true)
                PlannedTake(places.firstOrNull()?.family?.title ?: LText.same(family), null, places)
            }
        } else {
            emptyList()
        }

        private fun extraLinks(step: SetupStep): List<Link> = when (step.slot) {
            "extras" -> content.modules.filter { it.id in products }.flatMap { it.related }.distinct() +
                if (config.battlefieldBoard) listOf(Link(Link.ARTICLE, "rules/battlefield/regular")) else emptyList()
            else -> emptyList()
        }

        // -------------------------------------------------------------------------------------- values per step

        private fun values(slot: String?, seat: Int?): List<PlannedLine> = when (slot) {
            "scenario" -> scenarioLines()
            "factions" -> config.seats.map { value("setup.player-faction", "player" to it.name, "faction" to factionOf(it)) } +
                quoted("setup.restriction", scenario?.restriction)
            "hero" -> heroLines(seat!!)
            "level" -> levelLines()
            "map" -> mapLines()
            "buildings" -> listLines(scenario?.buildings, "setup.buildings", "setup.no-buildings")
            "income" -> goodsLines("setup.income", scenario?.income)
            "resources" -> goodsLines("setup.resources", scenario?.resources)
            "statistics" -> hero(seat) { hero ->
                listOf(value("setup.statistics", "attack" to hero.attack, "defense" to hero.defense, "power" to hero.power, "knowledge" to hero.knowledge))
            }
            "arrow" -> hero(seat) { listOf(value("setup.arrows", "count" to it.magicArrows)) }
            "ability" -> hero(seat) { listOf(value("setup.ability", "ability" to it.ability), value("setup.specialty", "specialty" to it.specialty)) }
            "shuffle" -> hero(seat) { listOf(value("setup.deck-check", "sum" to it.startingDeckSize)) }
            "bonus" -> bonusLines()
            "units" -> listLines(scenario?.units, "setup.units", "setup.no-units")
            "rounds" -> roundLines()
            "goods" -> goodsLines("setup.income", head?.start?.income) + goodsLines("setup.resources", head?.start?.resources)
            "template" -> templateLines()
            "ai" -> scenario?.ai?.let { listOf(scenarioLine(it), value("setup.ai-models")) }.orEmpty()
            "extras" -> extraLines()
            "special" -> scenario?.rules.orEmpty().filterNot { it.spoiler }.sortedBy { PHASES.indexOf(it.phase) }.map { scenarioLine(it.t) } +
                scenario?.slips.orEmpty().mapNotNull { slip(it) }
            else -> emptyList()
        }

        private fun value(key: String, vararg values: Pair<String, Any>) = PlannedLine(LineKind.VALUE, content.phrase(key, *values))

        private fun missing(key: String) = PlannedLine(LineKind.MISSING, content.phrase(key))

        private fun scenarioLine(text: LText) = PlannedLine(LineKind.SCENARIO, text)

        private fun quoted(key: String, text: LText?): List<PlannedLine> =
            if (text == null) emptyList() else listOf(value(key), scenarioLine(text))

        private fun hero(seat: Int?, lines: (Hero) -> List<PlannedLine>): List<PlannedLine> = seat?.let { heroes[it] }?.let(lines).orEmpty()

        private fun factionOf(seat: Seat): LText = seat.faction?.let(content::factionName) ?: content.phrase("setup.faction-open")

        private fun slip(block: Block): PlannedLine? =
            block.t?.let { PlannedLine(LineKind.WARNING, content.phrase("setup.slip", "text" to it), block.c.firstOrNull()) }

        private fun scenarioLines(): List<PlannedLine> {
            if (head == null || book == null) return listOf(value("setup.free"))
            val pages = value(if (head.firstPage == head.lastPage) "setup.page" else "setup.pages", "book" to book.title, "pages" to head.pages)
                .copy(cite = Cite(head.book, head.firstPage, head.lastPage))
            val title = PlannedLine(LineKind.VALUE, LText.same(head.title))
            // The Battlefield modes know neither a difficulty nor another number of players than two.
            if (kind != GameKind.STANDARD) return listOf(title, pages)
            val level = content.phrase("length.${config.difficulty.id}")
            return listOf(title, pages, value("setup.players", "n" to config.seats.size, "difficulty" to level))
        }

        /** The column of the Skirmish table for the chosen size. */
        private fun templateLines(): List<PlannedLine> {
            val table = content.table("skirmish") ?: return emptyList()
            val column = table.columns.indexOfFirst { head!!.id.endsWith(it.en.lowercase()) }
            return table.rows.map { row ->
                val (name, value) = row.first() to row[column]
                PlannedLine(LineKind.VALUE, LText("${name.en}: ${value.en}", "${name[Lang.CS]}: ${value[Lang.CS]}"), table.cites.firstOrNull())
            }
        }

        private fun heroLines(seat: Int): List<PlannedLine> {
            val place = config.seats[seat]
            val hero = heroes[seat] ?: return listOf(value("setup.hero-open", "player" to place.name, "faction" to factionOf(place)))
            val other = hero.otherSide?.let(content::hero)
            return listOf(
                value("setup.player-hero", "player" to place.name, "hero" to hero.name, "faction" to content.factionName(hero.faction)),
            ) + listOfNotNull(other?.let { value("setup.hero-other-side", "hero" to hero.name, "other" to it.name) })
        }

        private fun levelLines(): List<PlannedLine> =
            if (scenario == null || scenario.startLevel == 1) emptyList() else listOf(value("setup.level", "level" to scenario.startLevel))

        private fun listLines(list: List<LText>?, key: String, emptyKey: String): List<PlannedLine> = when {
            list == null -> emptyList()
            list.isEmpty() -> listOf(missing(emptyKey))
            else -> listOf(value(key, "list" to LText(list.joinToString(", ") { it.en }, list.joinToString(", ") { it.cs ?: it.en })))
        }

        private fun goodsLines(key: String, goods: ResourceSet?): List<PlannedLine> {
            if (scenario == null && goods == null) return emptyList()
            val unknown = content.phrase("setup.not-printed")
            fun text(value: Int?): Any = value ?: unknown
            val line = content.phrase(key, "gold" to text(goods?.gold), "bm" to text(goods?.materials), "val" to text(goods?.valuables))
            val kind = if (goods?.isPrinted == true) LineKind.VALUE else LineKind.MISSING
            return listOf(PlannedLine(kind, line)) + listOfNotNull(goods?.note?.let(::scenarioLine))
        }

        private fun bonusLines(): List<PlannedLine> {
            val bonus = scenario?.bonus
            if (bonus != null) return quoted("setup.bonus-scenario", bonus)
            val level = content.phrase("length.${config.difficulty.id}")
            val text = content.engine.startingBonus.getValue(config.difficulty.id)
            return listOf(PlannedLine(LineKind.VALUE, LText("${level.en}: ${text.en}", "${level[Lang.CS]}: ${text[Lang.CS]}")))
        }

        private fun roundLines(): List<PlannedLine> {
            if (head == null) return emptyList()
            val length = when {
                rounds.last == null -> missing("setup.rounds-none")
                rounds.first == rounds.last -> value("setup.rounds", "rounds" to rounds.last)
                else -> value("setup.rounds-range", "min" to rounds.first!!, "max" to rounds.last)
            }
            val events = scenario?.events.orEmpty().mapNotNull { it.round }.filter { it > 1 }.distinct().sorted()
            return listOf(length) + listOfNotNull(scenario?.limit?.let(::scenarioLine)) +
                if (events.isEmpty()) emptyList() else listOf(value("setup.events", "rounds" to events.joinToString(", ")))
        }

        private fun extraLines(): List<PlannedLine> {
            val special = scenario?.special.orEmpty().map(::scenarioLine)
            val modules = content.modules.filter { it.id in products }.mapNotNull { content.product(it.id) }
                .map { value("setup.product-pull", "product" to it.name) }
            val town = scenario != null && (scenario.special + scenario.rules.map { it.t }).any { "Random Town" in it.en }
            return special + modules + listOfNotNull(
                value("setup.random-town").takeIf { town },
                value("setup.battlefield").takeIf { config.battlefieldBoard },
            )
        }

        // -------------------------------------------------------------------------------------- map

        /** The products whose boxes hold the tiles of this map. */
        private fun tileProducts(): List<String> {
            val named = scenario?.tiles.orEmpty().flatMap { it.ids }.mapNotNull { content.tile(it)?.product }
            return (products + named).distinct()
        }

        private fun mapLines(): List<PlannedLine> {
            if (scenario == null) return emptyList()
            val lines = mutableListOf<PlannedLine>()
            for (need in scenario.tiles) {
                lines += tileLine(need)
                lines += ownedLines(need)
                need.note?.let { lines += scenarioLine(it) }
            }
            scenario.pool?.let { lines += value("setup.pool-per-player", "text" to it) }
            scenario.layoutPage?.let { page -> lines += value("setup.layout", "page" to page).copy(cite = Cite(scenario.book, page)) }
            val ids = scenario.tiles.flatMap { it.ids }
            if (ids.any { it in listOf("F16", "F17", "F18") }) lines += warning("setup.caption-f16")
            if ("S8" in ids) lines += warning("setup.caption-s8")
            if (ids.any { it.startsWith("#") }) lines += warning("setup.caption-hash")
            return lines
        }

        private fun warning(key: String) = PlannedLine(LineKind.WARNING, content.phrase(key))

        private fun tileLine(need: TileNeed): PlannedLine {
            val count = need.countFor(config.seats.size)
            val type = tileType(content, need)
            val back = need.back ?: "-"
            return when {
                need.type == "other" -> if (count == null) PlannedLine(LineKind.MISSING, type) else value("setup.map-token", "count" to count, "type" to type)
                count == null -> PlannedLine(LineKind.MISSING, content.phrase("setup.tiles-unknown", "type" to type, "back" to back))
                need.ids.isEmpty() -> value("setup.tiles", "count" to count, "type" to type, "back" to back)
                need.ids.size > count -> value("setup.tiles-pool", "count" to count, "type" to type, "back" to back, "ids" to need.ids.joinToString(", "))
                else -> value("setup.tiles-ids", "count" to count, "type" to type, "back" to back, "ids" to need.ids.joinToString(", "))
            }
        }

        /** For a pool of named tiles: which of them are in the collection. */
        private fun ownedLines(need: TileNeed): List<PlannedLine> {
            val filter = ProductFilter(owned)
            val (have, missing) = need.ids.partition { filter.fits(content.tile(it)?.product) }
            if (missing.isEmpty()) return emptyList()
            return listOf(
                value("setup.tiles-owned", "ids" to have.joinToString(", ").ifEmpty { "–" }),
                PlannedLine(LineKind.WARNING, content.phrase("setup.tiles-missing", "ids" to missing.joinToString(", "))),
            )
        }
    }

    private companion object {
        const val CORE = "core"
        val PHASES = listOf("before-start", "during", "end", "other")
    }
}

/** The kind of a tile or token in words, for example "Near Elemental". */
fun tileType(content: ContentRepository, need: TileNeed): LText {
    val variant = need.variant?.let { content.phrase("tile.$it") }
    if (need.type == "other") return variant ?: LText.same(need.type)
    val type = content.phrase("tile.${need.type}")
    return if (variant == null) type else LText("${type.en} ${variant.en}", "${type.cs} ${variant.cs}")
}
