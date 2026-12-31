// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.play

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.homm3guide.R
import cz.homm3guide.engine.CardValues
import cz.homm3guide.engine.CombatState
import cz.homm3guide.engine.Fighter
import cz.homm3guide.ui.LocalApp
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.components.CardValuesSheet
import cz.homm3guide.ui.components.GuideIcon
import cz.homm3guide.ui.components.GuideSheet
import cz.homm3guide.ui.components.Stepper
import cz.homm3guide.ui.nav.LocalNavigator
import cz.homm3guide.ui.nav.Route
import cz.homm3guide.ui.pictures.SmallPictures
import cz.homm3guide.ui.text

/** Everything about one unit in Combat that can be changed by hand: spells, tokens, corrections. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FighterSheet(table: CombatTable, fighter: Fighter, onClose: () -> Unit) {
    val guide = LocalGuide.current
    val navigator = LocalNavigator.current
    val unit = guide.units.unit(fighter.unitId)
    val key = fighter.key
    val update = { transform: (Fighter) -> Fighter -> table.edit { it.changed(key, transform) } }
    GuideSheet(fighterName(fighter), onClose) {
        SmallPictures(fighter.cards(), height = 190.dp)
        FighterStats(fighter)
        if (!fighter.pack) unit?.ability?.let { Text(text(it), style = MaterialTheme.typography.bodyMedium) }
        val damage = stringResource(R.string.damage)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(damage, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
            Stepper(
                value = fighter.damage,
                label = damage,
                onChange = { by -> table.edit { if (by > 0) it.hit(key, by).first else it.healed(key, -by) } },
                max = if (fighter.defeated) fighter.damage else 99,
                big = true,
            )
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (unit?.hasPackSide == true || fighter.pack) Mark(R.string.side_pack, fighter.pack) { update { it.copy(pack = !it.pack) } }
            Mark(R.string.mark_acted, fighter.activated) { table.edit { if (fighter.activated) it.changed(key) { unit -> unit.copy(actedAt = null) } else it.activated(key) } }
            if (!fighter.tower) {
                Mark(R.string.mark_retaliated, fighter.retaliated, "return") { update { it.copy(retaliated = !it.retaliated) } }
                Mark(R.string.mark_defends, fighter.defending, "shield") { update { it.copy(defending = !it.defending) } }
                Mark(R.string.mark_paralysed, fighter.paralysed, "blocked") { update { it.copy(paralysed = !it.paralysed) } }
            }
            Mark(R.string.mark_beaten, fighter.defeated) { update { if (it.defeated) it.revived() else it.copy(defeated = true) } }
        }
        Text(stringResource(R.string.values_now), style = MaterialTheme.typography.titleSmall)
        if (!fighter.values.isComplete) CardValuesButton(table, fighter)
        ValueRows(fighter.values) { values -> update { it.withValues(values) } }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            if (unit != null) TextButton(onClick = { navigator.open(Route.UnitCard(unit.id)) }) { Text(stringResource(R.string.unit_page)) }
            if (movesUp(table.combat, fighter)) TextButton(onClick = { table.edit { it.movedUp(key) } }) { Text(stringResource(R.string.unit_earlier)) }
            TextButton(onClick = {
                table.edit { it.without(key) }
                onClose()
            }) { Text(stringResource(R.string.unit_leaves)) }
        }
        Button(onClick = onClose) { Text(stringResource(R.string.done)) }
    }
}

/** A unit that is brought back stands there with its last Health Point. */
private fun Fighter.revived(): Fighter = copy(defeated = false, damage = few.hp?.let { it - 1 } ?: damage)

/** With equal Initiative the owner chooses the order. */
private fun movesUp(combat: CombatState, fighter: Fighter): Boolean {
    val equal = combat.fighters.filter { it.side == fighter.side && !it.defeated && it.initiative == fighter.initiative }
    return equal.size > 1 && equal.first().key != fighter.key && !fighter.activated
}

@Composable
private fun Mark(label: Int, on: Boolean, icon: String? = null, onClick: () -> Unit) {
    val sign = if (on) "check" else icon
    FilterChip(on, onClick, { Text(stringResource(label)) }, leadingIcon = if (sign != null) ({ GuideIcon(sign, size = 18.dp) }) else null)
}

/** For spells and artifacts that change a value for some time. */
@Composable
private fun ValueRows(values: CardValues, onChange: (CardValues) -> Unit) {
    ValueRow(R.string.attack, "sword", values.attack) { onChange(values.copy(attack = it)) }
    ValueRow(R.string.defense, "shield", values.defense) { onChange(values.copy(defense = it)) }
    ValueRow(R.string.hp, "heart", values.hp, min = 1) { onChange(values.copy(hp = it)) }
    ValueRow(R.string.initiative, "feather", values.initiative) { onChange(values.copy(initiative = it)) }
}

@Composable
private fun ValueRow(label: Int, icon: String, value: Int?, min: Int = 0, onChange: (Int) -> Unit) {
    val name = stringResource(label)
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        GuideIcon(icon, size = 20.dp, tint = MaterialTheme.colorScheme.primary)
        Text(name, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        Stepper(value ?: 0, name, { by -> onChange(((value ?: 0) + by).coerceAtLeast(min)) }, min = min, max = 99, shown = value?.toString() ?: "?")
    }
}

/** Asks for the values of a side that the guide does not know. Pack sides are kept for all later Combats. */
@Composable
fun CardValuesButton(table: CombatTable, fighter: Fighter) {
    val app = LocalApp.current
    var isOpen by rememberSaveable(fighter.key) { mutableStateOf(false) }
    val name = fighterName(fighter)
    OutlinedButton(onClick = { isOpen = true }) { Text(stringResource(R.string.values_enter)) }
    if (isOpen) {
        CardValuesSheet(
            title = if (fighter.pack) "$name · ${stringResource(R.string.side_pack)}" else name,
            note = stringResource(if (fighter.pack) R.string.values_pack_note else R.string.values_note),
            values = fighter.values,
            onClose = { isOpen = false },
            card = fighter.cards().firstOrNull(),
        ) { values ->
            val id = fighter.unitId
            if (fighter.pack && id != null) {
                table.edit { state -> state.copy(fighters = state.fighters.map { if (it.unitId == id) it.copy(packValues = values) else it }) }
                app.launch { user.savePack(id, values) }
            } else {
                table.edit { it.changed(fighter.key) { unit -> unit.withValues(values) } }
            }
        }
    }
}
