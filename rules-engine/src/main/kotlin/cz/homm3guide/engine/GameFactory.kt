// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.engine

import cz.homm3guide.content.BuildingStep
import cz.homm3guide.content.ContentRepository
import cz.homm3guide.content.GameUnit
import cz.homm3guide.content.Lang
import cz.homm3guide.content.LText
import cz.homm3guide.content.Scenario
import cz.homm3guide.content.ScenarioHead
import cz.homm3guide.content.Tier
import cz.homm3guide.content.UnitKind
import cz.homm3guide.content.startingTiles

/** The 7 units of a faction. Dungeon has a second version of its Manticores, which is not in a normal set. */
fun List<GameUnit>.ofFaction(faction: String?): List<GameUnit> =
    filter { it.kind == UnitKind.FACTION && it.faction == faction }.distinctBy { it.name }

/** Turns the answers of the setup wizard into a session with the starting values of the scenario. */
class GameFactory(private val content: ContentRepository) {

    fun create(id: String, now: Long, title: String, config: SetupConfig, lang: Lang = Lang.EN): GameSession {
        val head = config.scenarioId?.let(content::scenarioHead)
        val scenario = head?.let { content.scenario(it.id) }
        val rounds = RoundLimit.of(scenario?.length ?: head?.length, config.difficulty)
        val kind = GameKind.of(head)
        return GameSession(
            id = id,
            startedAt = now,
            title = title,
            config = config,
            lastRound = rounds.last,
            everyRoundPays = scenario?.roundTypes == "resource",
            startsAlternate = kind == GameKind.ADVENTURE,
            maxLevel = scenario?.maxLevel ?: Experience.MAX_LEVEL,
            players = config.seats.map { seat ->
                when (kind) {
                    GameKind.STANDARD -> player(seat, scenario, lang)
                    GameKind.TUTORIAL -> tutorialPlayer(seat, lang)
                    GameKind.ADVENTURE, GameKind.SKIRMISH -> battlefieldPlayer(seat, head!!, lang)
                }
            },
        )
    }

    private fun player(seat: Seat, scenario: Scenario?, lang: Lang): PlayerState {
        val army = StartingArmy(content.units, seat.faction).read(scenario?.units.orEmpty())
        return army.fold(start(seat)) { player, (unit, pack) -> player.withUnit(unit, unit[lang], pack) }.copy(
            experience = Experience.stepsFor(scenario?.startLevel ?: 1),
            pool = Purse.of(scenario?.resources),
            income = Purse.of(scenario?.income),
        ).withBuildings(scenario?.run { buildingKinds.zip(buildings) }.orEmpty())
    }

    /** The starting buildings, as far as the Town has them. */
    private fun PlayerState.withBuildings(given: List<Pair<String, LText>>): PlayerState {
        val tiles = faction?.let(content::town)?.startingTiles(given).orEmpty()
        return tiles.fold(this) { player, placed -> player.with(BuildingStep(placed.building, placed.isReversed)) }
    }

    private fun tutorialPlayer(seat: Seat, lang: Lang): PlayerState {
        fun purse(values: Map<String, Int>) = Purse(values[Resource.GOLD.id] ?: 0, values[Resource.MATERIALS.id] ?: 0, values[Resource.VALUABLES.id] ?: 0)
        val bronze = content.units.ofFaction(seat.faction).filter { it.tier == Tier.BRONZE }
        return bronze.fold(start(seat)) { player, unit -> player.withUnit(unit, unit[lang]) }
            .copy(pool = purse(content.tutorial.resources), income = purse(content.tutorial.income)).withBuildings(listOf("bronze" to content.phrase("building.bronze")))
    }

    /**
     * Skirmish: the units of the template (Battlefield Rulebook p10). For Medium and Short the booklet names no Gold units, so
     * they are left to the players. Adventure: it names no starting units at all (ruling R-35).
     */
    private fun battlefieldPlayer(seat: Seat, head: ScenarioHead, lang: Lang): PlayerState {
        val template = head.id.substringAfter("bf-skirmish-", "")
        val army = content.units.ofFaction(seat.faction).filter { template == "large" || (template.isNotEmpty() && it.tier != Tier.GOLD) }
        return army.fold(start(seat)) { player, unit -> player.withUnit(unit, unit[lang], pack = template != "short") }.copy(
            experience = Experience.stepsFor(head.start?.level ?: 1),
            pool = Purse.of(head.start?.resources),
            income = Purse.of(head.start?.income),
        )
    }

    private fun start(seat: Seat) = PlayerState(name = seat.name, faction = seat.faction, heroId = seat.heroId, team = seat.team)
}

/**
 * Reads the printed starting units, for example "3 x Few Bronze units" or "A Pack of Gargoyles". Lines that do not fit a
 * known form are left out; the players add those units themselves.
 */
class StartingArmy(units: List<GameUnit>, faction: String?) {
    private val own = units.ofFaction(faction)

    fun read(lines: List<LText>): List<Pair<GameUnit, Boolean>> = lines.flatMap { read(it.en) }

    private fun read(line: String): List<Pair<GameUnit, Boolean>> {
        BY_TIER.matchEntire(line)?.let { match ->
            val (number, side, tierName, cost) = match.destructured
            val count = number.ifEmpty { "1" }.toInt()
            val tier = own.filter { it.tier?.name.equals(tierName, ignoreCase = true) }
            val chosen = when (cost) {
                "" -> tier.takeIf { it.size == count }.orEmpty()
                "highest" -> tier.sortedByDescending { it.recruit?.gold ?: 0 }.take(count)
                else -> tier.sortedBy { it.recruit?.gold ?: 0 }.take(count)
            }
            // Equal costs would make "highest" a matter of taste: then the players choose.
            val costs = chosen.map { it.recruit?.gold }.toSet()
            val clear = cost.isEmpty() || tier.count { it.recruit?.gold in costs } == chosen.size
            return if (clear) chosen.map { it to (side == "Pack") } else emptyList()
        }
        BY_NAME.matchEntire(line)?.let { match ->
            val (side, name) = match.destructured
            val unit = own.firstOrNull { it.name == name } ?: return emptyList()
            return listOf(unit to (side == "Pack"))
        }
        return emptyList()
    }

    private companion object {
        val BY_TIER = Regex("(?:(\\d+) ?[x×] ?)?(?:[Aa] )?(Few|Pack) (?:of )?(?:the )?(Bronze|Silver|Gold) units?(?: with the (highest|lowest) Recruitment cost)?")
        val BY_NAME = Regex("(?:[Aa] )?(Few|Pack) (?:of )?(.+)")
    }
}
