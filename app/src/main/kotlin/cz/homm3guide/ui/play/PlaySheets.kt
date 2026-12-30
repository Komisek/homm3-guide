// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.play

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import cz.homm3guide.R
import cz.homm3guide.content.Cost
import cz.homm3guide.content.GameUnit
import cz.homm3guide.content.Tier
import cz.homm3guide.content.UnitKind
import cz.homm3guide.engine.CampaignEntry
import cz.homm3guide.engine.GameSession
import cz.homm3guide.engine.PlayerState
import cz.homm3guide.engine.Purse
import cz.homm3guide.engine.Resource
import cz.homm3guide.engine.ScenarioOutcome
import cz.homm3guide.engine.Stage
import cz.homm3guide.ui.LocalApp
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.components.Bullet
import cz.homm3guide.ui.components.ChoiceChips
import cz.homm3guide.ui.components.FilterChips
import cz.homm3guide.ui.components.GuideIcon
import cz.homm3guide.ui.components.GuideSheet
import cz.homm3guide.ui.components.NavRow
import cz.homm3guide.ui.components.PickSheet
import cz.homm3guide.ui.components.StatLine
import cz.homm3guide.ui.components.Stepper
import cz.homm3guide.ui.components.UnitBadge
import cz.homm3guide.ui.components.containsWords
import cz.homm3guide.ui.components.tierName
import cz.homm3guide.ui.components.unitGroup
import cz.homm3guide.ui.components.values
import cz.homm3guide.ui.nav.LocalNavigator
import cz.homm3guide.ui.nav.Route
import cz.homm3guide.ui.text

/** Adds or pays larger amounts at once. */
@Composable
fun AmountSheet(player: PlayerState, update: ((PlayerState) -> PlayerState) -> Unit, onClose: () -> Unit) {
    var gold by rememberSaveable { mutableStateOf("") }
    var materials by rememberSaveable { mutableStateOf("") }
    var valuables by rememberSaveable { mutableStateOf("") }
    fun number(value: String) = value.toIntOrNull()?.coerceIn(0, Purse.MAX) ?: 0
    val amount = Cost(number(gold), number(materials), number(valuables))
    GuideSheet(stringResource(R.string.amount_title), onClose) {
        PurseLine(player.pool)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NumberField(gold, Resource.GOLD, Modifier.weight(1f)) { gold = it }
            NumberField(materials, Resource.MATERIALS, Modifier.weight(1f)) { materials = it }
            NumberField(valuables, Resource.VALUABLES, Modifier.weight(1f)) { valuables = it }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val isEmpty = amount == Cost()
            Button(enabled = !isEmpty, onClick = {
                update { it.copy(pool = it.pool + Purse(amount.gold, amount.materials, amount.valuables)) }
                onClose()
            }) { Text(stringResource(R.string.amount_add)) }
            OutlinedButton(enabled = !isEmpty && player.pool.canPay(amount), onClick = {
                update { it.paid(amount) }
                onClose()
            }) { Text(stringResource(R.string.amount_pay)) }
        }
    }
}

@Composable
private fun NumberField(value: String, resource: Resource, modifier: Modifier, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = { typed -> onChange(typed.filter(Char::isDigit).take(3)) },
        modifier = modifier,
        label = { Text(resourceName(resource), maxLines = 1) },
        leadingIcon = { GuideIcon(resourceIcon(resource), size = 18.dp) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
    )
}

/** The income goes up and down in steps of the Mines. */
@Composable
fun IncomeSheet(player: PlayerState, update: ((PlayerState) -> PlayerState) -> Unit, onClose: () -> Unit) {
    GuideSheet(stringResource(R.string.income_title), onClose) {
        for (resource in Resource.entries) {
            val name = resourceName(resource)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GuideIcon(resourceIcon(resource), size = 20.dp, tint = MaterialTheme.colorScheme.primary)
                Text(name, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                Stepper(player.income[resource], name, { by -> update { it.copy(income = it.income.changed(resource, by)) } }, step = resource.incomeStep)
            }
        }
        Text(stringResource(R.string.income_note), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Button(onClick = onClose) { Text(stringResource(R.string.done)) }
    }
}

/** Finds a unit card: the units of the [faction] come first. With [tier] only guards of that tier are offered. */
@Composable
fun UnitPicker(title: String, faction: String?, tier: Tier? = null, onClose: () -> Unit, onPick: (GameUnit) -> Unit) {
    val guide = LocalGuide.current
    var shown by rememberSaveable { mutableStateOf(tier) }
    val units = remember(guide.content, faction, tier) {
        val all = guide.content.units.filter { it.kind != UnitKind.WAR_MACHINE }
        if (tier != null) {
            all.filter { it.kind == UnitKind.NEUTRAL }
        } else {
            all.sortedBy { if (faction != null && it.faction == faction) 0 else if (it.kind == UnitKind.NEUTRAL) 1 else 2 }
        }
    }
    PickSheet(
        title = title,
        hint = stringResource(R.string.unit_filter),
        onClose = onClose,
        filters = { FilterChips(Tier.entries, shown, { stringResource(tierName(it)) }, { shown = it }) },
    ) { query ->
        items(units.filter { unit -> (shown == null || unit.tier == shown) && containsWords(query, unit.name, unit.nameCs) }, key = { it.id }) { unit ->
            NavRow(
                title = unit[guide.lang],
                onClick = { onPick(unit) },
                subtitle = listOfNotNull(unit[guide.lang.other].takeIf { it != unit[guide.lang] }, unitGroup(unit)).joinToString(" · "),
                leading = { UnitBadge(unit) },
                muted = !guide.filter.fits(unit.product),
                trailing = { if (unit.hp != null) StatLine(unit.values) },
            )
        }
    }
}

/** The end of the game: who won, what a campaign keeps, and what to do with the table. */
@Composable
fun FinishSheet(session: GameSession, game: GameContent, onClose: () -> Unit) {
    val app = LocalApp.current
    val navigator = LocalNavigator.current
    val scenario = game.scenario
    val campaign = game.head?.campaign
    var outcome by rememberSaveable { mutableStateOf<ScenarioOutcome?>(null) }
    var notes by rememberSaveable { mutableStateOf(session.notes) }
    val saveResult = {
        val result = outcome
        if (campaign != null && result != null) {
            val seat = session.config.seats.first()
            val entry = CampaignEntry(result, session.config.difficulty, seat.heroId, notes.trim(), System.currentTimeMillis())
            app.launch { user.save(campaign.id, game.head.id, entry) }
        }
    }
    GuideSheet(stringResource(R.string.game_over), onClose) {
        if (scenario != null) {
            if (scenario.win.isNotEmpty()) Text(stringResource(R.string.scenario_win), style = MaterialTheme.typography.titleSmall)
            for (line in scenario.win) Bullet(text(line))
            if (scenario.loss.isNotEmpty()) Text(stringResource(R.string.scenario_loss), style = MaterialTheme.typography.titleSmall)
            for (line in scenario.loss) Bullet(text(line))
            scenario.limit?.let {
                Text(stringResource(R.string.scenario_limit), style = MaterialTheme.typography.titleSmall)
                Bullet(text(it))
            }
        }
        if (campaign != null) {
            Text(stringResource(R.string.campaign_result), style = MaterialTheme.typography.titleSmall)
            ChoiceChips(
                options = ScenarioOutcome.entries,
                selected = outcome,
                label = { stringResource(if (it == ScenarioOutcome.WON) R.string.outcome_won else R.string.outcome_lost) },
                onSelect = { outcome = it },
                none = true,
            )
            scenario?.carry?.let { Text(text(it), style = MaterialTheme.typography.bodyMedium) }
            OutlinedTextField(notes, { notes = it }, Modifier.fillMaxWidth(), label = { Text(stringResource(R.string.campaign_notes)) }, minLines = 2)
        }
        Button(modifier = Modifier.fillMaxWidth(), onClick = {
            saveResult()
            app.sessions.change { it.copy(stage = Stage.PUT_AWAY) }
            onClose()
            navigator.replaceBy(Route.PutAway)
        }) { Text(stringResource(R.string.put_away)) }
        TextButton(modifier = Modifier.fillMaxWidth(), onClick = {
            saveResult()
            onClose()
            app.sessions.end()
            navigator.back()
        }) { Text(stringResource(R.string.game_end_only)) }
    }
}
