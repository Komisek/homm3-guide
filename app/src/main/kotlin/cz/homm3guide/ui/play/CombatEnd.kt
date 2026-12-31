// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.play

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.homm3guide.R
import cz.homm3guide.content.Link
import cz.homm3guide.engine.CombatEnding
import cz.homm3guide.engine.EndWay
import cz.homm3guide.engine.GameSession
import cz.homm3guide.engine.Leader
import cz.homm3guide.engine.Opponent
import cz.homm3guide.engine.Settlement
import cz.homm3guide.engine.Side
import cz.homm3guide.engine.settled
import cz.homm3guide.ui.components.Bullet
import cz.homm3guide.ui.components.LinkRow
import cz.homm3guide.ui.components.Panel
import cz.homm3guide.ui.components.RulingCard
import cz.homm3guide.ui.components.SectionTitle

/** What the Combat brought and cost, and what to do with the table. Nothing is written before the players agree. */
fun LazyListScope.combatEnd(table: CombatTable, onClose: ((GameSession) -> GameSession) -> Unit) {
    val combat = table.combat
    val ending = combat.ending ?: return
    item("result") { Headline(table, ending) }
    // The last battle of a Battlefield mode has no price and no reward: it decides the game.
    val settlements = if (table.isFinalBattle) emptyList() else Settlement.of(table.session, combat)
    items(settlements, key = { "settlement/${it.player}" }) { SettlementPanel(table, it) }
    item("table") { OnTheTable(table, ending, settlements) }
    item("buttons") { EndButtons(table, ending, settlements, onClose) }
}

@Composable
private fun Headline(table: CombatTable, ending: CombatEnding) {
    val winner = ending.winner
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            when {
                ending.way == EndWay.QUICK -> stringResource(R.string.quick_combat)
                ending.way == EndWay.RETREAT -> stringResource(R.string.combat_retreat)
                winner == null -> stringResource(R.string.combat)
                // Whoever surrenders is not beaten.
                ending.way == EndWay.SURRENDER -> stringResource(R.string.combat_surrender, sideName(table, winner.other))
                else -> stringResource(R.string.combat_winner, sideName(table, winner))
            },
            style = MaterialTheme.typography.headlineSmall,
        )
        val note = when (ending.way) {
            EndWay.QUICK -> R.string.quick_combat_text
            EndWay.RETREAT -> R.string.combat_retreat_text
            EndWay.SURRENDER -> R.string.combat_surrender_text
            EndWay.DEFEAT -> if (table.isFinalBattle) R.string.combat_decides else null
        }
        if (note != null) Text(stringResource(note), style = MaterialTheme.typography.bodyLarge)
    }
}

/** The changes for one player, in the order of the trackers. */
@Composable
private fun SettlementPanel(table: CombatTable, settlement: Settlement) {
    val army = table.session.players[settlement.player].army.associateBy { it.key }
    val fighters = table.combat.fighters.filter { it.side == settlement.side }.associateBy { it.armyKey }
    @Composable
    fun names(keys: Set<Int>): String = keys.mapNotNull { key -> fighters[key]?.let { fighterName(it) } ?: army[key]?.name }.joinToString(", ")
    Panel {
        Text(table.session.players[settlement.player].name, style = MaterialTheme.typography.titleMedium)
        if (settlement.changesNothing && !settlement.rewardFromScenario) Text(stringResource(R.string.end_nothing), style = MaterialTheme.typography.bodyLarge)
        when {
            settlement.straightToLevel7 -> Bullet(stringResource(R.string.end_level_7), icon = "half-star")
            settlement.experience > 0 -> Bullet(pluralStringResource(R.plurals.end_experience, settlement.experience, settlement.experience), icon = "half-star")
        }
        if (settlement.rewardFromScenario) Bullet(stringResource(R.string.end_scenario_reward), icon = "map")
        if (settlement.gold > 0) Bullet(stringResource(R.string.end_gold_gained, settlement.gold), icon = "gold")
        if (settlement.gold < 0) Bullet(stringResource(R.string.end_gold_paid, -settlement.gold), icon = "gold")
        if (settlement.negativeMorale) Bullet(stringResource(R.string.end_morale), icon = "morale-down")
        if (settlement.moves > 0) Bullet(pluralStringResource(R.plurals.end_moves, settlement.moves, settlement.moves), icon = "boot")
        if (settlement.secondaryHeroLeaves) Bullet(stringResource(R.string.end_secondary), icon = "helmet")
        if (settlement.lost.isNotEmpty()) Bullet(stringResource(R.string.end_lost, names(settlement.lost)), icon = "drop")
        if (settlement.flipped.isNotEmpty()) Bullet(stringResource(R.string.end_flipped, names(settlement.flipped)), icon = "cards")
    }
}

/** The things that no tracker can do. */
@Composable
private fun OnTheTable(table: CombatTable, ending: CombatEnding, settlements: List<Settlement>) {
    val combat = table.combat
    if (table.isFinalBattle) return
    val won = ending.winner == Side.ATTACKER
    val beaten = ending.way == EndWay.DEFEAT
    val wipedOut = settlements.any { it.lost.isNotEmpty() && it.lost.size == table.session.players[it.player].army.size }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        SectionTitle(stringResource(R.string.end_table))
        if (ending.way != EndWay.QUICK) Bullet(stringResource(R.string.end_table_damage), icon = "heart")
        if (combat.opponent == Opponent.NEUTRAL) {
            if (ending.way != EndWay.QUICK) Bullet(stringResource(R.string.end_table_guards), icon = "cards")
            if (ending.way == EndWay.RETREAT) Bullet(stringResource(R.string.end_table_retreat), icon = "return")
            if (won) Bullet(stringResource(R.string.end_table_field), icon = "map")
        } else if (beaten) {
            val loser = ending.winner?.other
            when (loser?.let(combat::leader)) {
                Leader.MAIN -> if (!table.isAi(loser)) Bullet(stringResource(R.string.end_table_hero, sideName(table, loser)), icon = "town")
                Leader.SECONDARY -> Bullet(stringResource(R.string.end_table_cube, sideName(table, loser.other)), icon = "box")
                Leader.NOBODY, null -> Unit
            }
            if (won && combat.siege) Bullet(stringResource(R.string.end_table_town), icon = "town")
        }
        if (wipedOut) Bullet(stringResource(R.string.end_table_start_units), icon = "people")
        if (beaten && combat.opponent == Opponent.NEUTRAL && !won) RulingCard("R-03")
        // In a solo campaign a retreat is a lost fight for the scenario.
        if (ending.way == EndWay.RETREAT && gameContent(table.session).head?.campaign != null) RulingCard("R-08")
        if (combat.opponent == Opponent.AI_HERO) RulingCard("R-07")
        LinkRow(Link(Link.ARTICLE, if (combat.opponent == Opponent.NEUTRAL) (if (won) "rules/map/fields" else "rules/combat/length") else "rules/combat/defeat"))
        if (combat.siege) LinkRow(Link(Link.ARTICLE, "rules/town/capture"))
    }
}

@Composable
private fun EndButtons(table: CombatTable, ending: CombatEnding, settlements: List<Settlement>, onClose: ((GameSession) -> GameSession) -> Unit) {
    var finishing by rememberSaveable { mutableStateOf(false) }
    val combat = table.combat
    Column {
        when {
            table.isFinalBattle -> Button(onClick = { finishing = true }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.game_over)) }
            table.isGame -> {
                Button(onClick = {
                    onClose { game -> settlements.fold(game) { state, settlement -> state.settled(settlement, combat.leader(settlement.side)) } }
                }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.end_write)) }
                OutlinedButton(onClick = { onClose { it } }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.end_skip)) }
            }
            else -> Button(onClick = { onClose { it } }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.done)) }
        }
        TextButton(
            onClick = { table.edit { it.copy(ending = null, started = ending.way != EndWay.QUICK) } },
            modifier = Modifier.fillMaxWidth(),
        ) { Text(stringResource(R.string.combat_back)) }
    }
    if (finishing) FinishSheet(table.session, gameContent(table.session)) { finishing = false }
}
