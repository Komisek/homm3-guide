// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide

import cz.homm3guide.content.ContentRepository
import cz.homm3guide.content.Lang
import cz.homm3guide.content.UnitType
import cz.homm3guide.content.steps
import cz.homm3guide.engine.CombatEnding
import cz.homm3guide.engine.CombatState
import cz.homm3guide.engine.Difficulty
import cz.homm3guide.engine.EndWay
import cz.homm3guide.engine.Fighter
import cz.homm3guide.engine.GameFactory
import cz.homm3guide.engine.GameSession
import cz.homm3guide.engine.Morale
import cz.homm3guide.engine.Opponent
import cz.homm3guide.engine.Purse
import cz.homm3guide.engine.Seat
import cz.homm3guide.engine.SetupConfig
import cz.homm3guide.engine.Side
import cz.homm3guide.engine.Stage
import cz.homm3guide.engine.TownAction
import cz.homm3guide.engine.UnitBook

/** Games of Anna, Petr and Eva at the points at which the pages of a game look different. */
class SampleGames(private val content: ContentRepository) {
    private val book = UnitBook(content)

    fun game(scenario: String? = "mb-core/brave-new-world", vararg seats: Seat = arrayOf(ANNA, PETR), stage: Stage = Stage.PLAYING): GameSession =
        GameFactory(content).create("test", 0, "Hra", SetupConfig(scenario, seats.toList(), Difficulty.HARD), Lang.CS).copy(stage = stage)

    /** Round 6: some buildings stand, the Build token is used, a Secondary Hero is on the map, and the cube lies between levels III and IV. */
    fun later(): GameSession {
        val built = content.town("Castle")!!.steps.filter { it.id in setOf("bronze", "City Hall", "Citadel", "Holy Grounds") }.map { it.id }.toSet()
        return game().copy(round = 6).player(0) {
            it.copy(moves = 1, experience = 5, usedActions = setOf(TownAction.BUILD), morale = Morale.POSITIVE, income = Purse(20, 4, 1), pool = Purse(15, 6, 2), buildings = built).withSecondaryHero(true)
        }.player(1) { it.copy(experience = 4, moves = 0) }
    }

    /** The first player against Neutral Units on a field of level IV. */
    fun guarded(game: GameSession = game(), vararg guards: String = arrayOf("griffins", "medusas", "nomads", "trolls")): GameSession {
        val own = CombatState(Opponent.NEUTRAL, attacker = 0, fieldLevel = 4).withArmy(Side.ATTACKER, game.players[0].army, book)
        return game.copy(combat = guards.fold(own) { combat, id -> content.unit("core/neutral/$id")!!.let { combat.with(Side.DEFENDER, it, it.name) } })
    }

    /** The first player attacks the Town of the second one, which has a Citadel. */
    fun siege(battlefieldBoard: Boolean = false): GameSession {
        val game = game()
        val armies = CombatState(Opponent.HERO, attacker = 0, defender = 1, siege = true, battlefieldBoard = battlefieldBoard)
            .withArmy(Side.ATTACKER, game.players[0].army, book).withArmy(Side.DEFENDER, game.players[1].army, book)
        val tower = Fighter(0, Side.DEFENDER, "Arrow Tower", type = UnitType.RANGED, tower = true)
        return game.copy(combat = if (battlefieldBoard) armies else armies.with(tower))
    }

    companion object {
        val ANNA = Seat("Anna", "Castle", "castle/catherine-knight", 0)
        val PETR = Seat("Petr", "Necropolis", null, 1)
        val EVA = Seat("Eva", "Rampart", null, 0)

        fun GameSession.started(): GameSession = copy(combat = combat!!.copy(started = true))

        fun GameSession.ended(way: EndWay, winner: Side): GameSession = copy(combat = combat!!.copy(started = true, round = 2, ending = CombatEnding(way, winner)))
    }
}
