// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.play

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import cz.homm3guide.R
import cz.homm3guide.content.UnitType
import cz.homm3guide.engine.AttackRoll
import cz.homm3guide.engine.Fighter
import cz.homm3guide.engine.HitResult
import cz.homm3guide.engine.Side
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.components.Banner
import cz.homm3guide.ui.components.BannerKind
import cz.homm3guide.ui.components.Expandable
import cz.homm3guide.ui.components.GuideIcon
import cz.homm3guide.ui.components.GuideSheet
import cz.homm3guide.ui.components.Stepper
import cz.homm3guide.ui.components.SwitchRow
import cz.homm3guide.ui.components.asTitle
import cz.homm3guide.ui.drawings.CaptionedDrawing
import cz.homm3guide.ui.drawings.drawingOf
import cz.homm3guide.ui.text
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** One blow: [by] hits [at]. [damage] is null until the die was rolled. */
@Serializable
private data class Strike(
    val by: Int,
    val at: Int? = null,
    /** The target of an attack strikes back. */
    val back: Boolean = false,
    /** Known for Ground and Flying units, asked for Ranged ones. */
    val adjacent: Boolean = false,
    val damage: Int? = null,
    val result: HitResult? = null,
)

private val STRIKE_SAVER = Saver<Strike, String>(save = { Json.encodeToString(Strike.serializer(), it) }, restore = { Json.decodeFromString(Strike.serializer(), it) })

/** Works out an attack: target, bonuses, die, damage, and then the Retaliation. */
@Composable
fun AttackSheet(table: CombatTable, attacker: Int, onClose: () -> Unit) {
    val combat = table.combat
    fun attack(by: Int) = Strike(
        by = by,
        at = combat.fighters.filter { it.side != combat.fighter(by)?.side && !it.defeated }.singleOrNull()?.key,
        adjacent = combat.fighter(by)?.type != UnitType.RANGED,
    )
    var strike by rememberSaveable(stateSaver = STRIKE_SAVER) { mutableStateOf(attack(attacker)) }
    val by = combat.fighter(strike.by) ?: return
    val target = strike.at?.let(combat::fighter)
    val title = stringResource(if (strike.back) R.string.retaliation_title else R.string.attack_title, fighterName(by))
    GuideSheet(title, onClose) {
        if (strike.damage == null) {
            RollPart(table, by, target, strike) { strike = it }
        } else if (target != null) {
            ResultPart(
                table, attacker, by, target, strike,
                onRetaliation = { strike = Strike(by = target.key, at = by.key, back = true, adjacent = true) },
                onAgain = { strike = attack(attacker) },
                onEnd = {
                    table.edit { it.activated(attacker) }
                    onClose()
                },
            )
        }
    }
}

// ------------------------------------------------------------------------------------------------ before the roll

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColumnScope.RollPart(table: CombatTable, by: Fighter, target: Fighter?, strike: Strike, onChange: (Strike) -> Unit) {
    val combat = table.combat
    if (!strike.back) {
        Text(stringResource(R.string.attack_target), style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (enemy in combat.fighters.filter { it.side != by.side && !it.defeated }) {
                FilterChip(
                    selected = enemy.key == strike.at,
                    onClick = { onChange(strike.copy(at = enemy.key)) },
                    label = { Text(fighterName(enemy)) },
                    leadingIcon = if (enemy.key == strike.at) ({ GuideIcon("check", size = 18.dp) }) else null,
                )
            }
        }
    }
    if (target == null) {
        Text(stringResource(R.string.attack_choose_target), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        return
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        FighterBadge(target)
        Column {
            Text(fighterName(target), style = MaterialTheme.typography.titleSmall)
            FighterStats(target)
        }
    }
    // Abilities change the dice, the penalty or the values, so they are read before the roll.
    for (unit in listOf(by, target)) AbilityLine(unit)
    var tooFar by rememberSaveable(by.key, target.key) { mutableStateOf(false) }
    var covered by rememberSaveable(by.key, target.key) { mutableStateOf(false) }
    var secondDie by rememberSaveable(by.key, target.key) { mutableStateOf(false) }
    // A new start when the values of the card are filled in.
    var attack by rememberSaveable(by.key, target.key, by.values.attack) { mutableIntStateOf(by.values.attack ?: 0) }
    var defense by rememberSaveable(by.key, target.key, target.values.defense) { mutableIntStateOf(target.values.defense ?: 0) }
    val shoots = by.type == UnitType.RANGED
    if (shoots && !strike.back && !target.tower && !by.tower) {
        SwitchRow(stringResource(R.string.attack_adjacent), strike.adjacent, { onChange(strike.copy(adjacent = it)) })
        if (!strike.adjacent) SwitchRow(stringResource(if (combat.battlefieldBoard) R.string.attack_far else R.string.attack_backline), tooFar, { tooFar = it })
    }
    // Only the defender stands behind the Walls, and they help only against shots.
    val mayBeCovered = shoots && !strike.adjacent && combat.siege && !combat.battlefieldBoard && target.side == Side.DEFENDER && !target.tower
    if (mayBeCovered) SwitchRow(stringResource(R.string.attack_cover), covered, { covered = it }, subtitle = stringResource(R.string.attack_cover_about))
    if (shoots && !strike.back && !by.tower && !combat.battlefieldBoard) {
        Expandable(stringResource(if (combat.siege) R.string.attack_help_siege else R.string.attack_help), icon = "bow", key = "ranged") {
            CaptionedDrawing(drawingOf("ranged"))
            if (combat.siege) CaptionedDrawing(drawingOf("cover"))
        }
    }
    if (by.values.attack == null) CardValuesButton(table, by) else if (target.values.defense == null) CardValuesButton(table, target)
    ValueLine(R.string.attack_total, "sword", attack) { attack += it }
    ValueLine(R.string.defense_total, "shield", defense) { defense += it }
    if (target.defending) SwitchRow(stringResource(R.string.attack_second_die), secondDie, { secondDie = it }, subtitle = stringResource(R.string.attack_second_die_about))
    if (AttackRoll.hasPenalty(by.type, strike.adjacent, tooFar)) Banner(stringResource(R.string.attack_penalty), kind = BannerKind.CAUTION)
    Text(stringResource(R.string.attack_die), style = MaterialTheme.typography.titleSmall)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        for (die in -1..1) {
            val roll = AttackRoll(attack, defense, die, defenseBonus = if (mayBeCovered && covered) 1 else 0, defendDie = if (target.defending && secondDie) 1 else null)
            DieButton(die, roll.damage, Modifier.weight(1f)) {
                val result = combat.hit(target.key, roll.damage).second
                table.edit { state -> state.hit(target.key, roll.damage).first.let { if (strike.back) it.retaliated(by.key) else it } }
                onChange(strike.copy(damage = roll.damage, result = result))
            }
        }
    }
}

@Composable
private fun ValueLine(label: Int, icon: String, value: Int, onChange: (Int) -> Unit) {
    val name = stringResource(label)
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        GuideIcon(icon, size = 20.dp, tint = MaterialTheme.colorScheme.primary)
        Text(name, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        Stepper(value, name, onChange, max = 99)
    }
}

/** A face of the Attack die with the damage it leads to. */
@Composable
private fun DieButton(die: Int, damage: Int, modifier: Modifier, onClick: () -> Unit) {
    val face = if (die > 0) "+$die" else if (die < 0) "−1" else "0"
    val text = stringResource(R.string.damage_is, damage)
    Button(onClick, modifier, contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp)) {
        Column(Modifier.clearAndSetSemantics { contentDescription = "$face: $text" }, horizontalAlignment = Alignment.CenterHorizontally) {
            Text(face, style = MaterialTheme.typography.titleLarge)
            Text(text, style = MaterialTheme.typography.labelMedium)
        }
    }
}

// ------------------------------------------------------------------------------------------------ after the roll

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColumnScope.ResultPart(
    table: CombatTable,
    attacker: Int,
    by: Fighter,
    target: Fighter,
    strike: Strike,
    onRetaliation: () -> Unit,
    onAgain: () -> Unit,
    onEnd: () -> Unit,
) {
    val combat = table.combat
    val name = fighterName(target)
    Text(stringResource(R.string.damage_is, strike.damage ?: 0).asTitle(), style = MaterialTheme.typography.headlineSmall)
    Text(
        when (strike.result) {
            HitResult.DEFEATED -> stringResource(R.string.hit_beaten, name)
            HitResult.FLIPPED -> stringResource(R.string.hit_flipped, name)
            HitResult.DAMAGED -> target.values.hp?.let { stringResource(R.string.hit_left, name, (it - target.damage).coerceAtLeast(0), it) } ?: stringResource(R.string.hit_counted, name, target.damage)
            HitResult.NOTHING, null -> stringResource(R.string.hit_nothing, name)
        },
        style = MaterialTheme.typography.bodyLarge,
    )
    if (target.values.hp == null && !target.defeated) CardValuesButton(table, target)
    val canStrikeBack = !strike.back && strike.adjacent && !target.defeated && !target.tower
    if (canStrikeBack) {
        // What the cards say about Retaliation: some ignore it, some strike back again and again.
        for (unit in listOf(by, target)) AbilityLine(unit)
        if (target.retaliated) Text(stringResource(R.string.retaliation_used, name), style = MaterialTheme.typography.bodyMedium)
    }
    val survivor = combat.fighter(attacker)?.takeIf { !it.defeated }
    if (survivor?.type == UnitType.RANGED && !survivor.tower && !combat.battlefieldBoard) Text(stringResource(R.string.act_shoot_move), style = MaterialTheme.typography.bodyMedium)
    val expected = canStrikeBack && combat.mayRetaliate(target)
    if (expected) Button(onClick = onRetaliation, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.retaliation_roll, name)) }
    if (expected) OutlinedButton(onClick = onEnd, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.act_done)) }
    else Button(onClick = onEnd, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.act_done)) }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (canStrikeBack && target.retaliated) TextButton(onClick = onRetaliation) { Text(stringResource(R.string.retaliation_anyway)) }
        if (survivor != null && combat.winner == null) TextButton(onClick = onAgain) { Text(stringResource(R.string.attack_again)) }
    }
}

@Composable
private fun AbilityLine(fighter: Fighter) {
    val guide = LocalGuide.current
    val ability = guide.units.unit(fighter.unitId)?.ability
    val words = if (fighter.pack) stringResource(R.string.ability_pack_of, fighterName(fighter)) else "${fighterName(fighter)}: ${text(ability ?: return)}"
    Text(words, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}
