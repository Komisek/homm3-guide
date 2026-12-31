// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.play

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import cz.homm3guide.R
import cz.homm3guide.content.BlockKind
import cz.homm3guide.content.Link
import cz.homm3guide.content.UnitType
import cz.homm3guide.engine.CombatEnding
import cz.homm3guide.engine.EndWay
import cz.homm3guide.engine.Fighter
import cz.homm3guide.engine.Leader
import cz.homm3guide.engine.Opponent
import cz.homm3guide.engine.Side
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.components.BlockList
import cz.homm3guide.ui.components.Expandable
import cz.homm3guide.ui.components.GuideIcon
import cz.homm3guide.ui.components.IconValue
import cz.homm3guide.ui.components.LinkRow
import cz.homm3guide.ui.components.NumberedLine
import cz.homm3guide.ui.components.Panel
import cz.homm3guide.ui.components.RulingCard
import cz.homm3guide.ui.components.SectionTitle
import cz.homm3guide.ui.components.Tag
import cz.homm3guide.ui.components.TagRow
import cz.homm3guide.ui.components.typeIcon
import cz.homm3guide.ui.components.typeName
import cz.homm3guide.ui.drawings.CaptionedDrawing
import cz.homm3guide.ui.pictures.Figures
import cz.homm3guide.ui.text
import cz.homm3guide.ui.theme.LocalGameColors

/** The Combat rounds: whose unit acts, what it may do, and what is left of both sides. */
fun LazyListScope.combatRounds(table: CombatTable, onAttack: (Fighter) -> Unit, onOpen: (Fighter) -> Unit) {
    val combat = table.combat
    item("round") { RoundPanel(table) }
    item("turn") {
        val winner = combat.winner
        val next = combat.next()
        when {
            winner != null -> WinnerPanel(table, winner)
            next != null -> Activation(table, next, onAttack)
            else -> RoundOver(table)
        }
    }
    val order = combat.order().filterNot { it.defeated }
    if (order.isNotEmpty()) {
        item("order") {
            Column {
                SectionTitle(stringResource(R.string.combat_order))
                val isGuess = order.any { it.values.initiative == null && it.few.initiative != null }
                val note = stringResource(R.string.combat_order_note) + if (isGuess) " " + stringResource(R.string.combat_order_guess) else ""
                Text(note, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        items(order, key = { "unit/${it.key}" }) { FighterRow(table, it, onOpen) }
    }
    val beaten = combat.fighters.filter { it.defeated }
    if (beaten.isNotEmpty()) {
        item("beaten") { SectionTitle(stringResource(R.string.combat_beaten)) }
        items(beaten, key = { "beaten/${it.key}" }) { FighterRow(table, it, onOpen) }
    }
    item("rules") { CombatRules(table) }
    item("leave") { Leave(table) }
}

// ------------------------------------------------------------------------------------------------ the round

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RoundPanel(table: CombatTable) {
    val combat = table.combat
    Panel {
        Text(stringResource(R.string.combat_round, combat.round), style = MaterialTheme.typography.headlineSmall)
        Text(
            if (combat.limitedRounds) limitText(table) else stringResource(R.string.combat_round_free),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        val casters = Side.entries.filter { !table.isGuard(it) && !table.isAi(it) && combat.leader(it) == Leader.MAIN }
        if (casters.isNotEmpty()) {
            Text(stringResource(R.string.combat_spells), style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (side in casters) {
                    val cast = side in combat.spellCast
                    FilterChip(
                        selected = cast,
                        onClick = { table.edit { it.spell(side) } },
                        label = { Text(stringResource(if (cast) R.string.combat_spell_cast else R.string.combat_spell_free, sideName(table, side))) },
                        leadingIcon = { GuideIcon(if (cast) "check" else "wand", size = 18.dp) },
                    )
                }
            }
        }
        if (combat.battlefieldBoard) Text(stringResource(R.string.combat_token_is, sideName(table, combat.token)), style = MaterialTheme.typography.bodyMedium)
    }
}

/** What further Combat rounds cost, and whether the Hero can still pay for one. */
@Composable
private fun limitText(table: CombatTable): String {
    val combat = table.combat
    val player = table.player(Side.ATTACKER)
    val left = player?.takeIf { table.isGame }?.let { (if (combat.attackerLeader == Leader.SECONDARY) it.secondaryMoves else it.moves) - combat.movementPointsPaid }
    return listOfNotNull(
        stringResource(R.string.combat_round_limit),
        left?.let { stringResource(R.string.combat_moves_left, it.coerceAtLeast(0)) },
    ).joinToString(" ")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RoundOver(table: CombatTable) {
    val combat = table.combat
    val content = LocalGuide.current.content
    Panel(color = MaterialTheme.colorScheme.primaryContainer) {
        if (combat.fighters.isEmpty()) {
            // Nobody listed the units: the steps of a Combat round help all the same.
            Text(stringResource(R.string.combat_no_units), style = MaterialTheme.typography.bodyLarge)
            BlockList(content.article("rules/combat/round")?.blocks.orEmpty().filter { it.k == BlockKind.STEP })
        } else {
            Text(stringResource(R.string.combat_all_acted), style = MaterialTheme.typography.titleMedium)
        }
        if (table.isFinalBattle) Text(stringResource(R.string.combat_draw_two), style = MaterialTheme.typography.bodyLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { table.edit { it.nextRound() } }) { Text(stringResource(if (combat.limitedRounds) R.string.combat_next_round_paid else R.string.combat_next_round, combat.round + 1)) }
            if (combat.mayRetreat) OutlinedButton(onClick = { table.end(EndWay.RETREAT, Side.DEFENDER) }) { Text(stringResource(R.string.combat_retreat)) }
        }
    }
}

private fun CombatTable.end(way: EndWay, winner: Side) = edit { it.copy(ending = CombatEnding(way, winner)) }

@Composable
private fun WinnerPanel(table: CombatTable, winner: Side) {
    Panel(color = MaterialTheme.colorScheme.primaryContainer) {
        Text(stringResource(R.string.combat_winner, sideName(table, winner)), style = MaterialTheme.typography.titleLarge)
        Text(stringResource(R.string.combat_side_beaten), style = MaterialTheme.typography.bodyLarge)
        Button(onClick = { table.end(EndWay.DEFEAT, winner) }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.combat_finish)) }
    }
}

// ------------------------------------------------------------------------------------------------ one unit

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Activation(table: CombatTable, fighter: Fighter, onAttack: (Fighter) -> Unit) {
    val guide = LocalGuide.current
    val combat = table.combat
    val unit = guide.units.unit(fighter.unitId)
    Panel(color = MaterialTheme.colorScheme.primaryContainer) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FighterBadge(fighter, height = 92.dp)
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.combat_turn, sideName(table, fighter.side)), style = MaterialTheme.typography.labelLarge)
                Text(fighterName(fighter), style = MaterialTheme.typography.titleLarge)
            }
        }
        TagRow {
            fighter.type?.let { Tag(stringResource(typeName(it)), icon = typeIcon(it)) }
            if (fighter.pack) Tag(stringResource(R.string.side_pack))
        }
        FighterStats(fighter)
        if (fighter.pack) {
            Text(stringResource(R.string.ability_pack), style = MaterialTheme.typography.bodyMedium)
        } else {
            unit?.ability?.let { Text("${stringResource(R.string.ability)}: ${text(it)}", style = MaterialTheme.typography.bodyMedium) }
        }
        if (!fighter.values.isComplete) CardValuesButton(table, fighter)
        if (fighter.paralysed) {
            Text(stringResource(R.string.act_paralysed), style = MaterialTheme.typography.bodyLarge)
            Button(onClick = { table.edit { it.activated(fighter.key) } }) { Text(stringResource(R.string.act_paralysed_done)) }
            return@Panel
        }
        val steps = activationSteps(table, fighter)
        steps.forEachIndexed { index, (icon, step) ->
            NumberedLine(index + 1, strong = true, icon = icon, goesOn = index < steps.lastIndex) { Text(step, style = MaterialTheme.typography.bodyLarge) }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { onAttack(fighter) }) { Text(stringResource(R.string.act_attack)) }
            if (combat.mayDefend(fighter)) OutlinedButton(onClick = { table.edit { it.activated(fighter.key, defends = true) } }) { Text(stringResource(R.string.act_defend)) }
            TextButton(onClick = { table.edit { it.activated(fighter.key) } }) { Text(stringResource(R.string.act_done)) }
        }
        if (table.isAi(fighter.side)) {
            Expandable(stringResource(R.string.act_ai_targets), key = "ai-targets") {
                BlockList(guide.content.article("rules/solo/ai-combat")?.blocks.orEmpty().filter { it.k == BlockKind.BULLET })
            }
        }
        // Whoever knows the rule closes it once, and it stays closed for the units that follow.
        movesOf(table, fighter)?.let { drawing ->
            Expandable(stringResource(R.string.act_reach), open = true, icon = "hex", key = "reach") { CaptionedDrawing(drawing) }
        }
    }
}

/** What a unit does in its activation, in the order that its type and the board ask for, with the sign of each step. */
@Composable
private fun activationSteps(table: CombatTable, fighter: Fighter): List<Pair<String, String>> {
    val combat = table.combat
    val hexes = combat.battlefieldBoard
    // The Few side only stands in for the order. How far a unit moves must not be guessed.
    val reach = fighter.values.initiative
    val cards = stringResource(
        when {
            table.isGuard(fighter.side) -> R.string.act_guard
            table.isAi(fighter.side) -> R.string.act_ai
            combat.leader(fighter.side) != Leader.MAIN -> R.string.leader_no_cards
            else -> R.string.act_cards
        },
    )
    val steps = when {
        fighter.tower -> listOf("bow" to stringResource(R.string.act_tower))
        fighter.type == UnitType.RANGED && hexes -> listOf("bow" to (reach?.let { pluralStringResource(R.plurals.act_shoot_or_move, it, it) } ?: stringResource(R.string.act_shoot_or_move_unknown)))
        fighter.type == UnitType.RANGED -> listOf("bow" to stringResource(R.string.act_shoot), "boot" to stringResource(R.string.act_shoot_move))
        else -> listOf(
            typeIcon(fighter.type ?: UnitType.GROUND) to when {
                hexes -> reach?.let { pluralStringResource(R.plurals.act_move_hexes, it, it) } ?: stringResource(R.string.act_move_hexes_unknown)
                fighter.type == UnitType.FLYING -> stringResource(R.string.act_move_flying)
                fighter.type == UnitType.GROUND -> stringResource(R.string.act_move_ground)
                else -> stringResource(R.string.act_move)
            },
            "sword" to stringResource(R.string.act_strike),
        )
    }
    val defend = when {
        combat.mayDefend(fighter) -> stringResource(R.string.act_may_defend)
        fighter.defending -> stringResource(R.string.act_was_defending)
        else -> null
    }
    return listOf("cards" to cards) + steps + listOfNotNull(defend?.let { "shield" to it })
}

/** The values with the Health Points that are left. */
@Composable
fun FighterStats(fighter: Fighter, modifier: Modifier = Modifier) {
    val values = fighter.values
    val hp = values.hp
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        IconValue("sword", values.attack?.toString() ?: "?", stringResource(R.string.attack))
        IconValue("shield", values.defense?.toString() ?: "?", stringResource(R.string.defense))
        IconValue("heart", if (hp != null) "${(hp - fighter.damage).coerceAtLeast(0)}/$hp" else if (fighter.damage > 0) "? −${fighter.damage}" else "?", stringResource(R.string.hp))
        IconValue("feather", (values.initiative ?: fighter.few.initiative.takeIf { !fighter.pack })?.toString() ?: "?", stringResource(R.string.initiative))
    }
}

/** One unit in the order of the Combat round. The coloured edge shows its side. */
@Composable
private fun FighterRow(table: CombatTable, fighter: Fighter, onOpen: (Fighter) -> Unit) {
    val colors = LocalGameColors.current
    val isNext = !fighter.activated && table.combat.next()?.key == fighter.key
    Row(
        Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium)
            .background(if (isNext) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow)
            .clickable(role = Role.Button) { onOpen(fighter) }.height(IntrinsicSize.Min),
    ) {
        Box(Modifier.width(6.dp).fillMaxHeight().background(if (fighter.side == Side.ATTACKER) colors.attacker else colors.defender))
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp).alpha(if (fighter.activated || fighter.defeated) 0.62f else 1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FighterBadge(fighter)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(fighterName(fighter), style = MaterialTheme.typography.titleSmall)
                Text(
                    listOfNotNull(sideName(table, fighter.side), stringResource(R.string.side_pack).takeIf { fighter.pack }).joinToString(" · "),
                    style = MaterialTheme.typography.bodyMedium,
                )
                if (!fighter.defeated) FighterStats(fighter)
                Marks(fighter)
            }
            if (fighter.activated) GuideIcon("check", label = stringResource(R.string.mark_acted), tint = colors.good)
        }
    }
}

@Composable
private fun Marks(fighter: Fighter) {
    val marks = listOfNotNull(
        ("shield" to R.string.mark_defends).takeIf { fighter.defending },
        ("return" to R.string.mark_retaliated).takeIf { fighter.retaliated },
        ("blocked" to R.string.mark_paralysed).takeIf { fighter.paralysed },
    )
    if (marks.isNotEmpty() && !fighter.defeated) TagRow { for ((icon, mark) in marks) Tag(stringResource(mark), icon = icon) }
}

// ------------------------------------------------------------------------------------------------ rules and the way out

@Composable
private fun CombatRules(table: CombatTable) {
    val combat = table.combat
    val rulings = buildList {
        addAll(listOf("R-19", "R-02", "R-01"))
        if (combat.opponent == Opponent.NEUTRAL) add("R-12")
        if (combat.siege && !combat.battlefieldBoard) add("R-13")
        if (combat.opponent == Opponent.AI_HERO) add("R-07")
        if (table.isFinalBattle) add("R-34")
    }
    val articles = buildList {
        addAll(listOf("round", "attack", "retaliation", "ranged", "cards").map { "rules/combat/$it" })
        if (combat.battlefieldBoard) add("rules/battlefield/combat")
    }
    val figures = if (combat.battlefieldBoard) listOf("play/battlefield") else listOfNotNull("play/combat-initiative", "play/combat-move", "play/attack", "play/siege".takeIf { combat.siege })
    Expandable(stringResource(R.string.combat_rules), subtitle = stringResource(R.string.combat_rules_about), icon = "book", key = "combat-rules") {
        Figures(figures, hint = true)
        for (id in rulings) RulingCard(id)
        for (id in articles) LinkRow(Link(Link.ARTICLE, id))
    }
}

/** Retreat, surrender, or a winner by agreement. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Leave(table: CombatTable) {
    val combat = table.combat
    Expandable(stringResource(R.string.combat_leave), subtitle = stringResource(R.string.combat_leave_about), icon = "flag", key = "leave") {
        if (combat.mayRetreat) {
            Text(stringResource(R.string.combat_retreat_text), style = MaterialTheme.typography.bodyMedium)
            OutlinedButton(onClick = { table.end(EndWay.RETREAT, Side.DEFENDER) }) { Text(stringResource(R.string.combat_retreat)) }
        }
        val quitters = Side.entries.filter { combat.maySurrender(it) && !table.isFinalBattle }
        if (quitters.isNotEmpty()) {
            Text(stringResource(R.string.combat_surrender_text), style = MaterialTheme.typography.bodyMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (side in quitters) OutlinedButton(onClick = { table.end(EndWay.SURRENDER, side.other) }) { Text(stringResource(R.string.combat_surrender, sideName(table, side))) }
            }
        }
        Text(stringResource(R.string.combat_by_hand), style = MaterialTheme.typography.bodyMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (side in Side.entries) OutlinedButton(onClick = { table.end(EndWay.DEFEAT, side) }) { Text(stringResource(R.string.combat_winner, sideName(table, side))) }
        }
        TextButton(onClick = { table.edit { it.copy(started = false) } }) { Text(stringResource(R.string.combat_back_to_form)) }
    }
}
