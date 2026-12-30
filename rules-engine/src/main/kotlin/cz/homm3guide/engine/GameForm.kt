// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.engine

import cz.homm3guide.content.ContentRepository
import cz.homm3guide.content.Hero
import cz.homm3guide.content.ScenarioHead
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Who plays with whom. A scenario decides it by its mode; in a free game the players choose. */
@Serializable
enum class Teams {
    @SerialName("each") EACH,
    @SerialName("two") TWO,
    @SerialName("together") TOGETHER,
}

/** The answers of the form for a new game while it is filled in. Names of seats may be empty. */
@Serializable
data class GameForm(
    val scenarioId: String? = null,
    val seats: List<Seat>,
    val teams: Teams = Teams.EACH,
    /** Null until somebody chooses. */
    val difficulty: Difficulty? = null,
    val battlefieldBoard: Boolean = false,
    /** The last round of a free game; a scenario brings its own. */
    val rounds: Int? = null,
)

/** What the form offers, depending on the scenario. It proposes and never forbids what a table may want to try. */
class GameFormRules(private val content: ContentRepository) {

    fun start(scenarioId: String?, difficulty: Difficulty?): GameForm =
        withScenario(GameForm(seats = listOf(Seat(""), Seat("")), difficulty = difficulty), scenarioId)

    fun head(form: GameForm): ScenarioHead? = form.scenarioId?.let(content::scenarioHead)

    fun kind(form: GameForm): GameKind = GameKind.of(head(form))

    fun players(form: GameForm): IntRange {
        val range = head(form)?.players ?: return ANY
        return (range.min ?: ANY.first)..(range.max ?: ANY.last)
    }

    /** The number of players, the teams and, in a campaign, the faction follow the scenario. */
    fun withScenario(form: GameForm, id: String?): GameForm {
        val head = id?.let(content::scenarioHead)
        val chosen = form.copy(
            scenarioId = head?.id,
            teams = when (head?.mode) {
                "alliance" -> Teams.TWO
                "cooperative" -> Teams.TOGETHER
                else -> Teams.EACH
            },
            battlefieldBoard = head?.mode == BATTLEFIELD,
            rounds = null,
        )
        if (kind(chosen) == GameKind.TUTORIAL) {
            val sides = content.tutorial.sides.mapIndexed { index, side ->
                val hero = content.heroes.firstOrNull { it.name == side.hero && it.faction == side.faction }
                Seat(form.seats.getOrNull(index)?.name.orEmpty(), side.faction, hero?.id)
            }
            return chosen.copy(seats = sides, difficulty = Difficulty.NORMAL)
        }
        val seated = withPlayers(chosen, form.seats.size.coerceIn(players(chosen)))
        val faction = head?.campaign?.faction
        val seats = seated.seats.mapIndexed { index, seat -> if (index == 0 && faction != null) seat.copy(faction = faction) else seat }
        return seated.copy(seats = seats.map { seat -> seat.takeIf { it.heroId in heroes(seated, it).map(Hero::id) } ?: seat.copy(heroId = null) })
    }

    fun withPlayers(form: GameForm, count: Int): GameForm {
        val seats = List(count) { form.seats.getOrNull(it) ?: Seat("") }
        val teams = if (form.scenarioId == null && !possibleTeams(count).contains(form.teams)) Teams.EACH else form.teams
        return form.copy(seats = seats, teams = teams)
    }

    /** A Hero of another faction does not stay. */
    fun withFaction(form: GameForm, seat: Int, faction: String?): GameForm = changed(form, seat) { Seat(it.name, faction, null) }

    fun withHero(form: GameForm, seat: Int, heroId: String?): GameForm = changed(form, seat) { it.copy(heroId = heroId) }

    fun withName(form: GameForm, seat: Int, name: String): GameForm = changed(form, seat) { it.copy(name = name) }

    private fun changed(form: GameForm, seat: Int, change: (Seat) -> Seat) =
        form.copy(seats = form.seats.mapIndexed { index, old -> if (index == seat) change(old) else old })

    /** Every faction exists once, so a chosen one is gone for the others. */
    fun taken(form: GameForm, seat: Int): Set<String> =
        form.seats.filterIndexed { index, _ -> index != seat }.mapNotNull { it.faction }.toSet()

    /** The Heroes that the scenario names, or all of the faction. */
    fun heroes(form: GameForm, seat: Seat): List<Hero> {
        val faction = content.heroes.filter { it.faction == seat.faction }
        val named = form.scenarioId?.let(content::scenario)?.heroes.orEmpty()
        return faction.filter { it.name in named }.ifEmpty { faction }
    }

    fun possibleTeams(players: Int): List<Teams> = when {
        players < 2 -> listOf(Teams.EACH)
        players == 4 -> Teams.entries
        else -> listOf(Teams.EACH, Teams.TOGETHER)
    }

    /** The Battlefield modes have no difficulty, everything else needs one before the setup can be listed. */
    fun needsDifficulty(form: GameForm): Boolean = kind(form) == GameKind.STANDARD

    fun isComplete(form: GameForm): Boolean = !needsDifficulty(form) || form.difficulty != null

    /** [defaultName] fills in for seats without a name. */
    fun config(form: GameForm, defaultName: (Int) -> String): SetupConfig = SetupConfig(
        scenarioId = form.scenarioId,
        seats = form.seats.mapIndexed { index, seat ->
            val team = when (form.teams) {
                Teams.EACH -> index
                Teams.TWO -> index % 2
                Teams.TOGETHER -> 0
            }
            seat.copy(name = seat.name.trim().ifEmpty { defaultName(index) }, team = team)
        },
        difficulty = form.difficulty?.takeIf { needsDifficulty(form) } ?: Difficulty.NORMAL,
        battlefieldBoard = form.battlefieldBoard,
    )

    private companion object {
        val ANY = 1..4
        const val BATTLEFIELD = "battlefield"
    }
}
