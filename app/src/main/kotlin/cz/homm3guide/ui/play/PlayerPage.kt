// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.play

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import cz.homm3guide.R
import cz.homm3guide.content.Link
import cz.homm3guide.engine.ArmyUnit
import cz.homm3guide.engine.Experience
import cz.homm3guide.engine.GameKind
import cz.homm3guide.engine.GameSession
import cz.homm3guide.engine.Morale
import cz.homm3guide.engine.PlayerState
import cz.homm3guide.engine.Resource
import cz.homm3guide.engine.RoundType
import cz.homm3guide.engine.RuleTables
import cz.homm3guide.engine.TownAction
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.components.Banner
import cz.homm3guide.ui.components.BannerKind
import cz.homm3guide.ui.components.CostLine
import cz.homm3guide.ui.components.Expandable
import cz.homm3guide.ui.components.GuideIcon
import cz.homm3guide.ui.components.IconBadge
import cz.homm3guide.ui.components.NavRow
import cz.homm3guide.ui.components.NumberedLine
import cz.homm3guide.ui.components.Panel
import cz.homm3guide.ui.components.RulingCard
import cz.homm3guide.ui.components.Stepper
import cz.homm3guide.ui.components.SwitchRow
import cz.homm3guide.ui.components.TierStar
import cz.homm3guide.ui.components.UnitBadge
import cz.homm3guide.ui.components.asTitle
import cz.homm3guide.ui.nav.LocalNavigator
import cz.homm3guide.ui.nav.Route
import cz.homm3guide.ui.text
import cz.homm3guide.ui.theme.LocalGameColors

private typealias Update = ((PlayerState) -> PlayerState) -> Unit

/** The page of one player: the turn as a short checklist and all trackers. Battlefield modes have no map and no tokens for Morale. */
fun LazyListScope.playerPage(session: GameSession, index: Int, change: Change, onNext: (Int?) -> Unit) {
    val player = session.players[index]
    val update: Update = { transform -> change { it.player(index, transform) } }
    val item: (String, @Composable (GameKind) -> Unit) -> Unit = { key, content -> item("$index/$key") { content(gameContent(session).kind) } }
    item("turn") { kind -> if (kind != GameKind.SKIRMISH) TurnCard(session, index, player, kind, change, onNext) }
    item("moves") { kind -> if (kind.hasMap) Moves(player, update) }
    item("town") { kind -> if (kind != GameKind.SKIRMISH) TownActions(player, update) }
    item("purse") { kind -> if (kind != GameKind.SKIRMISH) Resources(session, player, update) }
    item("level") { Level(session, player, update) }
    item("morale") { kind -> if (kind.hasMap) MoralePanel(player, update) }
    item("army") { ArmyPanel(player, "$index/army", update) }
    item("buildings") { kind -> if (kind != GameKind.SKIRMISH) Buildings(player, "$index/buildings", update) }
    item("links") { PlayerLinks(player) }
}

private val GameKind.hasMap: Boolean get() = this == GameKind.STANDARD || this == GameKind.TUTORIAL

/** The frame of one tracker, with the way to the rule behind it. */
@Composable
private fun Tracker(title: String, icon: String, article: String? = null, content: @Composable ColumnScope.() -> Unit) {
    val navigator = LocalNavigator.current
    Panel {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GuideIcon(icon, tint = MaterialTheme.colorScheme.primary, size = 20.dp)
            Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
            if (article != null) TextButton(onClick = { navigator.open(Route.Article(article)) }) { Text(stringResource(R.string.why)) }
        }
        content()
    }
}

/** A name with a counter at the end of the line. */
@Composable
private fun CountRow(label: String, icon: String? = null, note: String? = null, counter: @Composable () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (icon != null) GuideIcon(icon, size = 20.dp, tint = MaterialTheme.colorScheme.primary)
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyLarge)
            if (note != null) Text(note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        counter()
    }
}

// ------------------------------------------------------------------------------------------------ the turn

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TurnCard(session: GameSession, index: Int, player: PlayerState, kind: GameKind, change: Change, onNext: (Int?) -> Unit) {
    val navigator = LocalNavigator.current
    val guide = LocalGuide.current
    if (player.turnDone) {
        Panel {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GuideIcon("check", tint = LocalGameColors.current.good)
                Text(stringResource(R.string.turn_done), Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                TextButton(onClick = { change { game -> game.player(index) { it.copy(turnDone = false) }.copy(active = index) } }) { Text(stringResource(R.string.reopen)) }
            }
        }
        return
    }
    Panel(color = MaterialTheme.colorScheme.primaryContainer) {
        val name = heroLine(player.faction, player.heroId)
        if (name.isNotEmpty()) Text(name, style = MaterialTheme.typography.labelLarge)
        if (kind == GameKind.ADVENTURE) {
            Text(stringResource(R.string.turn_adventure), style = MaterialTheme.typography.bodyLarge)
        } else {
            val limit = remember(guide.content) { RuleTables(guide.content.engine) }.handLimit(player.level)
            NumberedLine(1, strong = true) { Text(stringResource(R.string.turn_hand, limit), style = MaterialTheme.typography.bodyLarge) }
            NumberedLine(2, strong = true) { Text(stringResource(R.string.turn_act), style = MaterialTheme.typography.bodyLarge) }
            NumberedLine(3, strong = true) { Text(stringResource(if (player.discardHand) R.string.turn_end_discard else R.string.turn_end), style = MaterialTheme.typography.bodyLarge) }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                change { it.turnEnded(index) }
                val after = session.turnEnded(index)
                onNext(after.active.takeIf { after.openTurns.isNotEmpty() })
            }) { Text(stringResource(R.string.turn_finish)) }
            if (kind != GameKind.ADVENTURE) {
                OutlinedButton(onClick = {
                    change { if (it.combat == null) it.copy(combat = newCombat(it, kind, guide.units, attacker = index)) else it }
                    navigator.open(Route.Combat)
                }) { Text(stringResource(if (session.combat == null) R.string.combat_start else R.string.combat_back)) }
            }
            TextButton(onClick = { navigator.open(Route.Article(if (kind == GameKind.ADVENTURE) "rules/battlefield/adventure" else "rules/rounds/turn")) }) { Text(stringResource(R.string.why)) }
        }
    }
}

@Composable
private fun Moves(player: PlayerState, update: Update) {
    Tracker(stringResource(R.string.moves), "boot", "rules/rounds/movement-points") {
        val main = stringResource(R.string.main_hero)
        CountRow(main) { Stepper(player.moves, main, { by -> update { it.copy(moves = it.moves + by) } }, max = 20) }
        if (player.secondaryHero) {
            val second = stringResource(R.string.secondary_hero)
            CountRow(second) { Stepper(player.secondaryMoves, second, { by -> update { it.copy(secondaryMoves = it.secondaryMoves + by) } }, max = 20) }
        }
        SwitchRow(stringResource(R.string.secondary_on_map), player.secondaryHero, { present -> update { it.withSecondaryHero(present) } })
    }
}

/** A lit chip is a token that can still be used in this round. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TownActions(player: PlayerState, update: Update) {
    Tracker(stringResource(R.string.town_actions), "town", "rules/rounds/town-actions") {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (action in TownAction.entries) {
                val used = action in player.usedActions
                val state = stringResource(if (used) R.string.token_used else R.string.token_ready)
                FilterChip(
                    selected = !used,
                    onClick = { update { it.toggled(action) } },
                    label = { Text(stringResource(action.label), textDecoration = if (used) TextDecoration.LineThrough else null) },
                    leadingIcon = { GuideIcon(action.icon, size = FilterChipDefaults.IconSize) },
                    modifier = Modifier.semantics { stateDescription = state },
                )
            }
        }
        Text(
            if (player.usedActions.isEmpty()) stringResource(R.string.tokens_all_ready) else stringResource(R.string.tokens_used, player.usedActions.size),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private val TownAction.label: Int
    get() = when (this) {
        TownAction.BUILD -> R.string.action_build
        TownAction.POPULATION -> R.string.action_population
        TownAction.SPELL_BOOK -> R.string.action_spell_book
    }

private val TownAction.icon: String
    get() = when (this) {
        TownAction.BUILD -> "hammer"
        TownAction.POPULATION -> "people"
        TownAction.SPELL_BOOK -> "book"
    }

// ------------------------------------------------------------------------------------------------ resources

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Resources(session: GameSession, player: PlayerState, update: Update) {
    val navigator = LocalNavigator.current
    var counting by rememberSaveable { mutableStateOf(false) }
    var income by rememberSaveable { mutableStateOf(false) }
    Tracker(stringResource(R.string.resources), "gold", "rules/resources/basics") {
        for (resource in Resource.entries) {
            val name = resourceName(resource)
            CountRow(name, resourceIcon(resource), note = stringResource(R.string.income_is, player.income[resource])) {
                Stepper(player.pool[resource], name, { by -> update { it.copy(pool = it.pool.changed(resource, by)) } })
            }
        }
        if (session.roundType == RoundType.RESOURCE && !player.incomeTaken) {
            Button(onClick = { update { it.withIncome() } }) { Text(stringResource(R.string.income_take)) }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            TextButton(onClick = { counting = true }) { Text(stringResource(R.string.amount_enter)) }
            TextButton(onClick = { income = true }) { Text(stringResource(R.string.income_change)) }
            TextButton(onClick = { navigator.open(Route.Trade) }) { Text(stringResource(R.string.trade)) }
        }
    }
    if (counting) AmountSheet(player, update) { counting = false }
    if (income) IncomeSheet(player, update) { income = false }
}

// ------------------------------------------------------------------------------------------------ the Hero

/** "3", or "3½" in the middle between two levels. */
fun levelText(steps: Int): String = "${Experience.level(steps)}" + if (Experience.isHalfway(steps)) "½" else ""

@Composable
private fun Level(session: GameSession, player: PlayerState, update: Update) {
    val guide = LocalGuide.current
    val tables = remember(guide.content) { RuleTables(guide.content.engine) }
    val row = tables.level(player.level)
    Tracker(stringResource(R.string.level_and_cards), "half-star", "rules/heroes/levels") {
        val level = stringResource(R.string.level)
        CountRow(level, note = stringResource(R.string.level_step)) {
            Stepper(player.experience, level, { by -> update { it.withExperience(by, session.maxLevel) } }, max = Experience.stepsFor(session.maxLevel), shown = levelText(player.experience), big = true)
        }
        if (player.level > 1) Text(stringResource(R.string.level_gain, player.level, text(row.gain)), style = MaterialTheme.typography.bodyMedium)
        if (session.maxLevel < Experience.MAX_LEVEL) Text(stringResource(R.string.scenario_max_level, session.maxLevel).asTitle(), style = MaterialTheme.typography.bodyMedium)
        Text(stringResource(R.string.hand_limit, row.hand), style = MaterialTheme.typography.bodyLarge)
        val expert = stringResource(R.string.expert_left)
        CountRow(expert, note = stringResource(R.string.expert_table, row.expert)) {
            Stepper(row.expert + player.expertBonus - player.expertUsed, expert, { by -> update { it.withExpert(by, row.expert) } }, max = 9)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MoralePanel(player: PlayerState, update: Update) {
    Tracker(stringResource(R.string.morale), "morale-up", "rules/rounds/morale") {
        if (player.ignoresMorale) {
            Text(stringResource(R.string.morale_ignored), style = MaterialTheme.typography.bodyMedium)
            return@Tracker
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            when (player.morale) {
                Morale.NONE -> Unit
                Morale.POSITIVE -> GuideIcon("morale-up", tint = LocalGameColors.current.good)
                Morale.NEGATIVE -> GuideIcon("morale-down", tint = MaterialTheme.colorScheme.error)
            }
            Text(
                stringResource(
                    when (player.morale) {
                        Morale.NONE -> R.string.morale_none
                        Morale.POSITIVE -> R.string.morale_positive
                        Morale.NEGATIVE -> R.string.morale_negative
                    },
                ),
                style = MaterialTheme.typography.bodyLarge,
            )
        }
        if (player.discardHand) Banner(stringResource(R.string.turn_end_discard), kind = BannerKind.CAUTION)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (player.morale == Morale.POSITIVE) Button(onClick = { update { it.copy(morale = Morale.NONE) } }) { Text(stringResource(R.string.morale_spend)) }
            OutlinedButton(onClick = { update { it.withPositiveMorale() } }) { Text(stringResource(R.string.morale_gain_positive)) }
            OutlinedButton(onClick = { update { it.withNegativeMorale() } }) { Text(stringResource(R.string.morale_gain_negative)) }
        }
    }
}

// ------------------------------------------------------------------------------------------------ army and town

@Composable
private fun ArmyPanel(player: PlayerState, key: String, update: Update) {
    val guide = LocalGuide.current
    var adding by rememberSaveable { mutableStateOf(false) }
    val packs = player.army.count { it.pack }
    val summary = pluralStringResource(R.plurals.units_count, player.army.size, player.army.size) + if (packs > 0) " · " + pluralStringResource(R.plurals.packs_count, packs, packs) else ""
    Expandable(stringResource(R.string.army), subtitle = summary, icon = "swords", key = key) {
        for (unit in player.army) ArmyRow(unit, update)
        OutlinedButton(onClick = { adding = true }) { Text(stringResource(R.string.unit_add)) }
        Text(stringResource(R.string.army_note), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    if (adding) {
        UnitPicker(stringResource(R.string.unit_add), player.faction, onClose = { adding = false }) { unit ->
            update { it.withUnit(unit, unit[guide.lang]) }
            adding = false
        }
    }
}

@Composable
private fun ArmyRow(entry: ArmyUnit, update: Update) {
    val guide = LocalGuide.current
    val unit = entry.unitId?.let(guide.content::unit)
    val name = (unit?.get(guide.lang) ?: entry.name).asTitle()
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (unit != null) UnitBadge(unit) else IconBadge("people", muted = true)
        Text(name, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        if (unit?.hasPackSide != false) {
            FilterChip(entry.pack, { update { it.flipped(entry.key) } }, { Text(stringResource(if (entry.pack) R.string.side_pack else R.string.side_few)) })
        }
        val remove = stringResource(R.string.remove, name)
        IconButton(onClick = { update { it.withoutUnit(entry.key) } }) { Icon(Icons.Filled.Clear, contentDescription = remove) }
    }
}

@Composable
private fun Buildings(player: PlayerState, key: String, update: Update) {
    val guide = LocalGuide.current
    val town = player.faction?.let(guide.content::town) ?: return
    Expandable(stringResource(R.string.starting_buildings), subtitle = stringResource(R.string.buildings_count, player.buildings.size, town.buildings.size), icon = "town", key = key) {
        for (building in town.buildings) {
            val built = building.name in player.buildings
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Checkbox(built, { checked -> update { it.copy(buildings = if (checked) it.buildings + building.name else it.buildings - building.name) } }, Modifier.semantics { contentDescription = building.name })
                Column(Modifier.weight(1f)) {
                    Text(building.name, style = MaterialTheme.typography.bodyLarge)
                    CostLine(building.cost)
                }
                if (!built) {
                    TextButton(
                        onClick = { update { it.built(building) } },
                        enabled = player.pool.canPay(building.cost) && TownAction.BUILD !in player.usedActions,
                    ) { Text(stringResource(R.string.build_and_pay)) }
                }
            }
        }
        Text(stringResource(R.string.buildings_note), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        RulingCard("R-18")
    }
}

@Composable
private fun PlayerLinks(player: PlayerState) {
    val guide = LocalGuide.current
    val navigator = LocalNavigator.current
    Column {
        player.heroId?.let(guide.content::hero)?.let { hero -> NavRow(hero.name, { navigator.open(Route.Hero(hero.id)) }, subtitle = "${hero.ability} · ${hero.specialty}", icon = "helmet") }
        player.faction?.let { faction -> NavRow(guide.faction(faction).orEmpty(), { navigator.open(Route.Town(faction)) }, subtitle = stringResource(R.string.town_page), icon = "town") }
        NavRow(stringResource(R.string.locations), { navigator.open(Route.Locations) }, subtitle = stringResource(R.string.locations_enter), icon = "map")
    }
}
