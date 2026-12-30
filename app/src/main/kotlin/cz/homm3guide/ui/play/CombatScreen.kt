// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.play

import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import cz.homm3guide.R
import cz.homm3guide.engine.CombatState
import cz.homm3guide.engine.Fighter
import cz.homm3guide.engine.GameKind
import cz.homm3guide.engine.GameSession
import cz.homm3guide.engine.Opponent
import cz.homm3guide.engine.PlayerState
import cz.homm3guide.engine.Side
import cz.homm3guide.engine.Stage
import cz.homm3guide.engine.UnitBook
import cz.homm3guide.ui.LocalApp
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.components.Screen
import cz.homm3guide.ui.components.asTitle
import cz.homm3guide.ui.nav.LocalNavigator

/** The Combat on the table. It belongs to the running game, or to a pretended one with two nameless sides. */
class CombatTable(val session: GameSession, val isGame: Boolean, val kind: GameKind, val book: UnitBook, val change: Change) {
    val combat: CombatState = session.combat ?: newCombat(session, kind, book)

    /** Adventure and Skirmish end in one battle between both players. Nothing about it has to be asked. */
    val isFinalBattle: Boolean get() = kind.isBattle

    /** How many units a side may bring. */
    val limit: Int = if (isFinalBattle) CombatState.UNITS_IN_BATTLE else CombatState.UNITS_PER_SIDE

    fun edit(transform: (CombatState) -> CombatState) = change { it.copy(combat = transform(it.combat ?: newCombat(it, kind, book))) }

    fun player(side: Side): PlayerState? = combat.seat(side)?.let(session.players::getOrNull)

    fun isGuard(side: Side): Boolean = combat.opponent == Opponent.NEUTRAL && side == Side.DEFENDER

    fun isAi(side: Side): Boolean = combat.opponent == Opponent.AI_HERO && combat.seat(side) == null

    /** Takes the units of the player on this side from the army tracker. */
    fun withArmy(state: CombatState, side: Side): CombatState =
        state.withArmy(side, state.seat(side)?.let(session.players::getOrNull)?.army.orEmpty(), book, limit)
}

private val GameKind.isBattle: Boolean get() = this == GameKind.ADVENTURE || this == GameKind.SKIRMISH

/** A Combat before anything was chosen: against Neutral Units, or the final battle of a Battlefield mode. */
fun newCombat(session: GameSession, kind: GameKind, book: UnitBook, attacker: Int = session.active): CombatState {
    fun army(seat: Int) = session.players.getOrNull(seat)?.army.orEmpty()
    if (kind.isBattle) {
        return CombatState(Opponent.HERO, attacker = 0, defender = 1, battlefieldBoard = true)
            .withArmy(Side.ATTACKER, army(0), book, CombatState.UNITS_IN_BATTLE)
            .withArmy(Side.DEFENDER, army(1), book, CombatState.UNITS_IN_BATTLE)
    }
    return CombatState(Opponent.NEUTRAL, attacker = attacker).withArmy(Side.ATTACKER, army(attacker), book)
}

/** Leads through one Combat: who fights, in which order, what a hit does, and what comes after it. */
@Composable
fun CombatScreen() {
    val app = LocalApp.current
    val guide = LocalGuide.current
    val navigator = LocalNavigator.current
    val running = runningGame()?.takeIf { it.stage == Stage.PLAYING }
    var practice by rememberPractice(stringResource(R.string.combat_you), stringResource(R.string.combat_enemy))
    KeepScreenOn()
    val session = running ?: practice
    val change: Change = { transform -> if (running != null) app.sessions.change(transform) else practice = transform(practice) }
    val table = CombatTable(session, isGame = running != null, kind = gameContent(session).kind, book = guide.units, change = change)
    val combat = table.combat
    val state = rememberLazyListState()
    // Each part and each Combat round is read from its beginning.
    val part = if (combat.ending != null) "end" else if (combat.started) "round/${combat.round}" else "form"
    var partSeen by rememberSaveable { mutableStateOf(part) }
    LaunchedEffect(part) {
        if (partSeen != part) state.scrollToItem(0)
        partSeen = part
    }
    // The result and the end of the Combat are one change, so that one step back takes back both.
    val onClose = { result: (GameSession) -> GameSession ->
        change { result(it).copy(combat = null) }
        navigator.back()
    }
    var attacker by rememberSaveable { mutableStateOf<Int?>(null) }
    var opened by rememberSaveable { mutableStateOf<Int?>(null) }
    Screen(title = stringResource(R.string.combat), state = state, spacing = 10, actions = { if (table.isGame) UndoButton() }) {
        when {
            combat.ending != null -> combatEnd(table, onClose)
            combat.started -> combatRounds(table, onAttack = { attacker = it.key }, onOpen = { opened = it.key })
            else -> combatForm(table)
        }
    }
    // Outside of the list: a sheet stays open when its unit moves to another place or is beaten.
    attacker?.let { key -> AttackSheet(table, key) { attacker = null } }
    opened?.let(combat::fighter)?.let { fighter -> FighterSheet(table, fighter) { opened = null } }
}

/** A player on this side, or what kind of enemy it is. */
@Composable
fun sideName(table: CombatTable, side: Side): String = when {
    table.isGuard(side) -> stringResource(R.string.combat_guards)
    else -> table.player(side)?.name ?: opponentName(table.combat.opponent)
}

@Composable
fun opponentName(opponent: Opponent): String = stringResource(
    when (opponent) {
        Opponent.NEUTRAL -> R.string.unit_neutral
        Opponent.HERO -> R.string.opponent_player
        Opponent.AI_HERO -> R.string.opponent_ai
    },
)

/** The name in the language of the content, also when the unit was added in the other one. */
@Composable
fun fighterName(fighter: Fighter): String {
    val guide = LocalGuide.current
    if (fighter.tower) return stringResource(R.string.arrow_tower)
    return (guide.units.unit(fighter.unitId)?.get(guide.lang) ?: fighter.name).asTitle()
}
