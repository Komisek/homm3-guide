// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.engine

import cz.homm3guide.content.Building
import cz.homm3guide.content.BuildingStep
import cz.homm3guide.content.Cost
import cz.homm3guide.content.GameUnit
import cz.homm3guide.content.Town
import cz.homm3guide.content.steps
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class TownAction {
    @SerialName("build") BUILD,
    @SerialName("population") POPULATION,
    @SerialName("spell-book") SPELL_BOOK,
}

/** A place at the table as it was set up. */
@Serializable
data class Seat(val name: String, val faction: String? = null, val heroId: String? = null, val team: Int = 0)

/** The answers of the setup wizard. Without a scenario it is a free game. */
@Serializable
data class SetupConfig(
    val scenarioId: String? = null,
    val seats: List<Seat>,
    val difficulty: Difficulty = Difficulty.NORMAL,
    val battlefieldBoard: Boolean = false,
)

@Serializable
data class ArmyUnit(val key: Int, val name: String, val unitId: String? = null, val pack: Boolean = false)

/** Everything the trackers know about one player. The table stays the truth, these are notes. */
@Serializable
data class PlayerState(
    val name: String,
    val faction: String? = null,
    val heroId: String? = null,
    val team: Int = 0,
    /** Half levels above level 1. */
    val experience: Int = 0,
    val pool: Purse = Purse(),
    val income: Purse = Purse(),
    val usedActions: Set<TownAction> = emptySet(),
    val buildings: Set<String> = emptySet(),
    val expertUsed: Int = 0,
    /** Uses that a card gave on top of the level table, for this round. */
    val expertBonus: Int = 0,
    val moves: Int = FixedCosts.MAIN_HERO_MOVES,
    val secondaryHero: Boolean = false,
    val secondaryMoves: Int = 0,
    val morale: Morale = Morale.NONE,
    /** Set by a second Negative Morale: the hand goes at the end of the turn. */
    val discardHand: Boolean = false,
    val army: List<ArmyUnit> = emptyList(),
    val incomeTaken: Boolean = false,
    val turnDone: Boolean = false,
) {
    val level: Int get() = Experience.level(experience)

    /** Necropolis takes no part in Morale. */
    val ignoresMorale: Boolean get() = faction == "Necropolis"

    fun toggled(action: TownAction): PlayerState =
        copy(usedActions = if (action in usedActions) usedActions - action else usedActions + action)

    fun withExperience(gained: Int, maxLevel: Int = Experience.MAX_LEVEL): PlayerState =
        copy(experience = Experience.add(experience, gained, maxLevel))

    /** Uses or gives back one Expert effect. [table] is the number of uses that the level allows. */
    fun withExpert(by: Int, table: Int): PlayerState = when {
        by < 0 -> if (expertUsed < table + expertBonus) copy(expertUsed = expertUsed + 1) else this
        expertUsed > 0 -> copy(expertUsed = expertUsed - 1)
        else -> copy(expertBonus = expertBonus + 1)
    }

    fun withPositiveMorale(): PlayerState = when {
        ignoresMorale -> this
        morale == Morale.NEGATIVE -> copy(morale = Morale.NONE)
        else -> copy(morale = Morale.POSITIVE)
    }

    fun withNegativeMorale(): PlayerState = when {
        ignoresMorale -> this
        morale == Morale.POSITIVE -> copy(morale = Morale.NONE)
        morale == Morale.NEGATIVE -> copy(discardHand = true)
        else -> copy(morale = Morale.NEGATIVE)
    }

    fun withIncome(): PlayerState = if (incomeTaken) this else copy(pool = pool + income, incomeTaken = true)

    /** The second building of a tile stands only together with the first one, also in games that were saved without the first one. */
    fun has(step: BuildingStep): Boolean = step.id in buildings || step.isFirst && step.tile.name in buildings

    fun with(step: BuildingStep): PlayerState = copy(buildings = buildings + if (step.tile.double && !step.isFirst) setOf(step.tile.kind, step.id) else setOf(step.id))

    /** Without the first building of a tile, the second one goes too. Without the second one, the first one stays. */
    fun without(step: BuildingStep): PlayerState = when {
        step.isFirst -> copy(buildings = buildings - step.id - step.tile.name)
        step.tile.double -> copy(buildings = buildings - step.id + step.tile.kind)
        else -> copy(buildings = buildings - step.id)
    }

    /** The tiles that lie on the Town Board, and whether their reverse lies up. */
    fun tiles(town: Town): List<Pair<Building, Boolean>> = town.steps.filter(::has).groupBy { it.tile }.map { (tile, steps) -> tile to steps.all { it.isFirst } }

    /** Pays the cost, uses the Build token and remembers the building. The price of a building without a [BuildingStep.cost] is paid by hand. */
    fun built(step: BuildingStep): PlayerState = with(step).copy(pool = step.cost?.let(pool::paid) ?: pool, usedActions = usedActions + TownAction.BUILD)

    fun paid(cost: Cost): PlayerState = copy(pool = pool.paid(cost))

    fun withSecondaryHero(present: Boolean): PlayerState =
        copy(secondaryHero = present, secondaryMoves = if (present) FixedCosts.SECONDARY_HERO_MOVES else 0)

    fun withUnit(unit: GameUnit, name: String, pack: Boolean = false): PlayerState = withUnit(name, unit.id, pack)

    fun withUnit(name: String, unitId: String?, pack: Boolean = false): PlayerState =
        copy(army = army + ArmyUnit((army.maxOfOrNull { it.key } ?: 0) + 1, name, unitId, pack))

    fun withoutUnit(key: Int): PlayerState = copy(army = army.filter { it.key != key })

    fun flipped(key: Int): PlayerState = copy(army = army.map { if (it.key == key) it.copy(pack = !it.pack) else it })

    /** The hand of a player with a second Negative Morale is gone now, the token stays until it is cancelled. */
    fun turnEnded(): PlayerState = copy(turnDone = true, discardHand = false)

    /** Start of a round: Movement Points, Town action tokens and Expert uses are back. */
    fun refreshed(): PlayerState = copy(
        usedActions = emptySet(),
        expertUsed = 0,
        expertBonus = 0,
        moves = FixedCosts.MAIN_HERO_MOVES,
        secondaryMoves = if (secondaryHero) FixedCosts.SECONDARY_HERO_MOVES else 0,
        incomeTaken = false,
        turnDone = false,
    )
}

/** A countdown in rounds, for example for a Time token. */
@Serializable
data class Countdown(val id: Int, val label: String, val roundsLeft: Int)

@Serializable
enum class Stage {
    @SerialName("setup") SETUP,
    @SerialName("playing") PLAYING,
    @SerialName("put-away") PUT_AWAY,
}

/** A running game. All changes return a new value, so the app can keep the older ones for "undo". */
@Serializable
data class GameSession(
    val id: String,
    val startedAt: Long,
    val title: String,
    val config: SetupConfig,
    val stage: Stage = Stage.SETUP,
    /** Ids of the setup parts that are done or skipped. */
    val setupDone: Set<String> = emptySet(),
    val setupSkipped: Set<String> = emptySet(),
    val round: Int = 1,
    val lastRound: Int? = null,
    val everyRoundPays: Boolean = false,
    /** Battlefield Adventure: the first player starts the odd rounds, the second one the even rounds. */
    val startsAlternate: Boolean = false,
    val maxLevel: Int = Experience.MAX_LEVEL,
    /** Ticked lines of the start-of-round checklist. */
    val roundTasks: Set<String> = emptySet(),
    val players: List<PlayerState>,
    val active: Int = 0,
    val combat: CombatState? = null,
    val countdowns: List<Countdown> = emptyList(),
    val tutorialDone: Set<Int> = emptySet(),
    /** Events of the scenario without a fixed round that have already happened, by their place in its list. */
    val eventsDone: Set<Int> = emptySet(),
    /** Tournament or free scoring: row of the Victory Point table to how often it counts, per player. */
    val score: List<Map<Int, Int>> = emptyList(),
    /** Ticked lines of the put-away list. */
    val packed: Set<String> = emptySet(),
    val notes: String = "",
) {
    val roundType: RoundType get() = RoundType.of(round, everyRoundPays)

    val isLastRound: Boolean get() = lastRound != null && round >= lastRound

    val roundsLeft: Int? get() = lastRound?.let { (it - round).coerceAtLeast(0) }

    /** Players whose turn is not finished: the next round should not start without a question. */
    val openTurns: List<PlayerState> get() = players.filterNot { it.turnDone }

    fun player(index: Int, change: (PlayerState) -> PlayerState): GameSession =
        copy(players = players.mapIndexed { i, player -> if (i == index) change(player) else player })

    fun toggledTask(id: String): GameSession = copy(roundTasks = if (id in roundTasks) roundTasks - id else roundTasks + id)

    fun toggledEvent(index: Int): GameSession = copy(eventsDone = if (index in eventsDone) eventsDone - index else eventsDone + index)

    /** Income for everyone who has not taken it yet. */
    fun incomeForAll(): GameSession = copy(players = players.map { it.withIncome() })

    /** Ends the turn of a player and hands over to the next one whose turn is open. */
    fun turnEnded(index: Int): GameSession {
        val after = player(index) { it.turnEnded() }
        val next = after.turnOrder().firstOrNull { !after.players[it].turnDone }
        return after.copy(active = next ?: index)
    }

    fun nextRound(): GameSession {
        val next = copy(
            round = round + 1,
            roundTasks = emptySet(),
            players = players.map { it.refreshed() },
            countdowns = countdowns.map { it.copy(roundsLeft = (it.roundsLeft - 1).coerceAtLeast(0)) },
        )
        return next.copy(active = next.turnOrder().first())
    }

    /** Seats in the order of play of this round. */
    fun turnOrder(): List<Int> = seatOrder().let { if (startsAlternate && round % 2 == 0) it.reversed() else it }

    /** With two teams the seats alternate; inside a team the seating order is only a proposal. */
    private fun seatOrder(): List<Int> {
        val teams = players.indices.groupBy { players[it].team }.values.toList()
        if (teams.size < 2 || teams.all { it.size == 1 }) return players.indices.toList()
        val longest = teams.maxOf { it.size }
        return (0 until longest).flatMap { position -> teams.mapNotNull { it.getOrNull(position) } }
    }

    /** Changes how often a row of the Victory Point table counts for a player. */
    fun scored(index: Int, row: Int, by: Int): GameSession = copy(
        score = players.indices.map { player ->
            val counts = score.getOrElse(player) { emptyMap() }
            if (player == index) counts + (row to ((counts[row] ?: 0) + by).coerceAtLeast(0)) else counts
        },
    )

    fun toggledPacked(id: String): GameSession = copy(packed = if (id in packed) packed - id else packed + id)

    fun withCountdown(label: String, rounds: Int): GameSession =
        copy(countdowns = countdowns + Countdown((countdowns.maxOfOrNull { it.id } ?: 0) + 1, label, rounds))

    fun changedCountdown(id: Int, by: Int): GameSession =
        copy(countdowns = countdowns.map { if (it.id == id) it.copy(roundsLeft = (it.roundsLeft + by).coerceAtLeast(0)) else it })

    fun withoutCountdown(id: Int): GameSession = copy(countdowns = countdowns.filter { it.id != id })
}
