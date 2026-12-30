// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.engine

import kotlin.math.min

/** What a finished Combat changes for one player. The players check it before it goes into the trackers. */
data class Settlement(
    val player: Int,
    val side: Side,
    val won: Boolean,
    /** Steps on the level track, two make a level. */
    val experience: Int = 0,
    /** For a victory over Azure units. */
    val straightToLevel7: Boolean = false,
    /** Beating an AI Hero gives only what the scenario says (ruling R-07). */
    val rewardFromScenario: Boolean = false,
    val gold: Int = 0,
    val negativeMorale: Boolean = false,
    /** A beaten Secondary Hero leaves the map. */
    val secondaryHeroLeaves: Boolean = false,
    /** Movement Points paid for further Combat rounds. */
    val moves: Int = 0,
    /** Keys of the army tracker. */
    val lost: Set<Int> = emptySet(),
    val flipped: Set<Int> = emptySet(),
) {
    val changesNothing: Boolean
        get() = experience == 0 && !straightToLevel7 && gold == 0 && !negativeMorale && !secondaryHeroLeaves && moves == 0 && lost.isEmpty() && flipped.isEmpty()

    companion object {
        /** One entry for each player in the [combat]. Empty while it is still going on. */
        fun of(session: GameSession, combat: CombatState): List<Settlement> {
            val ending = combat.ending ?: return emptyList()
            return Side.entries.mapNotNull { side -> combat.seat(side)?.takeIf { it in session.players.indices }?.let { of(session, combat, ending, side, it) } }
        }

        private fun of(session: GameSession, combat: CombatState, ending: CombatEnding, side: Side, seat: Int): Settlement {
            val won = ending.winner == side
            val enemy = combat.seat(side.other)?.let(session.players::getOrNull)
            val beaten = ending.way == EndWay.DEFEAT
            val leads = combat.leader(side) == Leader.MAIN
            val units = combat.fighters.filter { it.side == side && it.armyKey != null }
            val army = session.players[seat].army.associateBy { it.key }
            val loser = if (won) enemy else session.players[seat]
            val loserLeads = combat.leader(if (won) side.other else side) == Leader.MAIN
            // Nobody can pay more than there is.
            val price = when {
                combat.opponent != Opponent.HERO || ending.winner == null || loser == null -> 0
                ending.way == EndWay.SURRENDER -> min(FixedCosts.SURRENDER.gold, loser.pool.gold)
                beaten && loserLeads -> min(FixedCosts.DEFEATED.gold, loser.pool.gold)
                else -> 0
            }
            return Settlement(
                player = seat,
                side = side,
                won = won,
                experience = if (won && beaten && leads) experience(session.players[seat].level, combat, enemy?.level) else 0,
                straightToLevel7 = won && beaten && leads && combat.hasAzure,
                rewardFromScenario = won && beaten && combat.opponent == Opponent.AI_HERO,
                gold = if (won) price else -price,
                negativeMorale = !won && beaten && leads && combat.opponent == Opponent.HERO,
                secondaryHeroLeaves = !won && beaten && combat.leader(side) == Leader.SECONDARY && combat.opponent != Opponent.NEUTRAL,
                moves = if (side == Side.ATTACKER) combat.movementPointsPaid else 0,
                lost = units.filter { it.defeated }.mapNotNull { it.armyKey }.toSet(),
                flipped = units.filter { !it.defeated && !it.pack && army[it.armyKey]?.pack == true }.mapNotNull { it.armyKey }.toSet(),
            )
        }

        /** Beating a Secondary Hero, or an army without its Hero, gives nothing. */
        private fun experience(level: Int, combat: CombatState, enemyLevel: Int?): Int = when (combat.opponent) {
            Opponent.NEUTRAL -> combat.fieldLevel?.let { Experience.forVictory(it, level) } ?: 0
            Opponent.HERO ->
                if (combat.defenderLeader == Leader.MAIN && combat.attackerLeader == Leader.MAIN && enemyLevel != null) Experience.forVictory(enemyLevel, level) else 0
            Opponent.AI_HERO -> 0
        }
    }
}

/** Puts the result of a Combat into the trackers of the player. */
fun GameSession.settled(settlement: Settlement, leader: Leader): GameSession = player(settlement.player) { before ->
    val paid = before.copy(
        pool = before.pool.changed(Resource.GOLD, settlement.gold),
        moves = if (leader == Leader.SECONDARY) before.moves else (before.moves - settlement.moves).coerceAtLeast(0),
        secondaryMoves = if (leader == Leader.SECONDARY) (before.secondaryMoves - settlement.moves).coerceAtLeast(0) else before.secondaryMoves,
        army = before.army.filter { it.key !in settlement.lost }.map { if (it.key in settlement.flipped) it.copy(pack = false) else it },
    )
    val steps = if (settlement.straightToLevel7) Experience.stepsFor(Experience.MAX_LEVEL) else settlement.experience
    paid.withExperience(steps, maxLevel)
        .let { if (settlement.negativeMorale) it.withNegativeMorale() else it }
        .let { if (settlement.secondaryHeroLeaves) it.withSecondaryHero(false) else it }
}
