// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.play

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import cz.homm3guide.R
import cz.homm3guide.content.BlockKind
import cz.homm3guide.content.CORE
import cz.homm3guide.content.Link
import cz.homm3guide.content.Tier
import cz.homm3guide.content.UnitKind
import cz.homm3guide.content.UnitType
import cz.homm3guide.engine.ArmyUnit
import cz.homm3guide.engine.CombatEnding
import cz.homm3guide.engine.CombatState
import cz.homm3guide.engine.Difficulty
import cz.homm3guide.engine.EndWay
import cz.homm3guide.engine.Experience
import cz.homm3guide.engine.Fighter
import cz.homm3guide.engine.Leader
import cz.homm3guide.engine.Opponent
import cz.homm3guide.engine.RuleTables
import cz.homm3guide.engine.Side
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.components.Banner
import cz.homm3guide.ui.components.BlockList
import cz.homm3guide.ui.components.ChoiceChips
import cz.homm3guide.ui.components.Expandable
import cz.homm3guide.ui.components.LinkRow
import cz.homm3guide.ui.components.Panel
import cz.homm3guide.ui.components.RulingCard
import cz.homm3guide.ui.components.SectionTitle
import cz.homm3guide.ui.components.Stepper
import cz.homm3guide.ui.components.SwitchRow
import cz.homm3guide.ui.components.TierStar
import cz.homm3guide.ui.components.UnitBadge
import cz.homm3guide.ui.components.asTitle
import cz.homm3guide.ui.components.tierName
import cz.homm3guide.ui.drawings.CaptionedDrawing
import cz.homm3guide.ui.pictures.Figures
import cz.homm3guide.ui.pictures.Shown
import cz.homm3guide.ui.pictures.Thumb

/** The questions before a Combat. Only what changes the rules is asked. */
fun LazyListScope.combatForm(table: CombatTable) {
    if (!table.isFinalBattle) {
        item("opponent") { OpponentChoice(table) }
        item("sides") { Sides(table) }
        if (table.combat.opponent == Opponent.NEUTRAL) item("field") { Field(table) } else item("place") { Place(table) }
    }
    item("own") { Units(table, Side.ATTACKER) }
    item("enemy") { Units(table, Side.DEFENDER) }
    if (table.combat.battlefieldBoard) item("token") { TokenChoice(table) }
    item("deploy") { Deployment(table) }
    item("start") {
        Button(onClick = { table.edit { it.copy(started = true) } }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp)) { Text(stringResource(R.string.combat_begin)) }
    }
}

@Composable
private fun OpponentChoice(table: CombatTable) {
    val seats = table.session.players.indices
    Column {
        SectionTitle(stringResource(R.string.combat_against))
        ChoiceChips(
            options = Opponent.entries.filter { it != Opponent.HERO || seats.count() > 1 },
            selected = table.combat.opponent,
            label = { opponentName(it) },
            onSelect = { choice -> if (choice != null) table.edit { table.against(it, choice) } },
        )
    }
}

/** Changes the enemy and keeps the player who is asking on their side. */
private fun CombatTable.against(old: CombatState, opponent: Opponent): CombatState {
    val asking = old.attacker ?: old.defender ?: session.active
    val next = old.copy(
        opponent = opponent,
        attacker = asking,
        defender = if (opponent == Opponent.HERO) session.players.indices.firstOrNull { it != asking } else null,
        attackerLeader = if (old.attacker == null) Leader.MAIN else old.attackerLeader,
        defenderLeader = Leader.MAIN,
        siege = old.siege && opponent != Opponent.NEUTRAL,
        battlefieldBoard = if (opponent == Opponent.HERO) session.config.battlefieldBoard || old.battlefieldBoard else old.battlefieldBoard,
        fieldLevel = old.fieldLevel.takeIf { opponent == Opponent.NEUTRAL },
    )
    val armed = if (old.attacker == null) withArmy(next, Side.ATTACKER) else next
    return withArmy(armed.withoutTower(), Side.DEFENDER).withTower()
}

// The Arrow Tower comes and goes with the siege. The Battlefield booklet does not mention it.
private fun CombatState.withoutTower(): CombatState = copy(fighters = fighters.filterNot { it.tower })

private fun CombatState.withTower(): CombatState =
    withoutTower().let { if (siege && !battlefieldBoard) it.with(Fighter(0, Side.DEFENDER, "Arrow Tower", type = UnitType.RANGED, tower = true)) else it }

/** Who attacks whom, and who leads the armies. Without a running game also the levels of the Heroes. */
@Composable
private fun Sides(table: CombatTable) {
    val combat = table.combat
    val players = table.session.players
    val seats = players.indices.toList()
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        SectionTitle(stringResource(R.string.combat_attacker))
        when {
            combat.opponent == Opponent.AI_HERO -> AiSides(table)
            table.isGame && seats.size > 1 -> ChoiceChips(seats, combat.attacker, { players[it].name }, { choice ->
                if (choice != null) table.edit { old ->
                    val next = old.copy(attacker = choice, defender = if (old.defender == choice) old.attacker else old.defender)
                    table.withArmy(table.withArmy(next, Side.ATTACKER), Side.DEFENDER)
                }
            })
        }
        LeaderChips(table, Side.ATTACKER)
        if (combat.opponent == Opponent.HERO) {
            SectionTitle(stringResource(R.string.combat_defender))
            if (table.isGame && seats.size > 2) {
                ChoiceChips(seats - listOfNotNull(combat.attacker).toSet(), combat.defender, { players[it].name }, { choice ->
                    if (choice != null) table.edit { table.withArmy(it.copy(defender = choice), Side.DEFENDER) }
                })
            } else if (table.isGame) {
                Text(sideName(table, Side.DEFENDER), style = MaterialTheme.typography.bodyLarge)
            }
        }
        if (combat.opponent != Opponent.NEUTRAL) LeaderChips(table, Side.DEFENDER)
    }
}

/** An AI Hero can attack as well as defend. */
@Composable
private fun AiSides(table: CombatTable) {
    val players = table.session.players
    val combat = table.combat
    val own = combat.attacker ?: combat.defender ?: 0
    val ai = -1
    ChoiceChips(
        options = (if (table.isGame) players.indices.toList() else listOf(own)) + ai,
        selected = combat.attacker ?: ai,
        label = { if (it == ai) opponentName(Opponent.AI_HERO) else players[it].name },
        onSelect = { choice ->
            if (choice != null) table.edit { old ->
                val next = if (choice == ai) old.copy(attacker = null, defender = own) else old.copy(attacker = choice, defender = null)
                table.withArmy(table.withArmy(next, Side.ATTACKER), Side.DEFENDER)
            }
        },
    )
}

@Composable
private fun LeaderChips(table: CombatTable, side: Side) {
    if (table.isAi(side)) return
    // Only a Town can be defended by an army alone.
    val options = Leader.entries.filter { it != Leader.NOBODY || side == Side.DEFENDER && table.combat.opponent != Opponent.NEUTRAL }
    ChoiceChips(options, table.combat.leader(side), { leaderName(it) }, { choice ->
        if (choice != null) table.edit { if (side == Side.ATTACKER) it.copy(attackerLeader = choice) else it.copy(defenderLeader = choice) }
    })
    if (table.combat.leader(side) != Leader.MAIN) {
        Text(stringResource(R.string.leader_no_cards), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    if (!table.isGame) LevelRow(table, side)
}

@Composable
private fun leaderName(leader: Leader): String = stringResource(
    when (leader) {
        Leader.MAIN -> R.string.main_hero
        Leader.SECONDARY -> R.string.secondary_hero
        Leader.NOBODY -> R.string.leader_nobody
    },
)

@Composable
private fun LevelRow(table: CombatTable, side: Side) {
    val seat = table.combat.seat(side) ?: return
    val label = stringResource(R.string.level_main_hero)
    val level = table.session.players[seat].level
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        Stepper(level, label, { by -> table.change { game -> game.player(seat) { it.copy(experience = Experience.stepsFor(level + by)) } } }, min = 1, max = Experience.MAX_LEVEL)
    }
}

/** Neutral Units: the number on the field says who guards it, and whether they fight at all. */
@Composable
private fun Field(table: CombatTable) {
    val combat = table.combat
    val difficulty = table.session.config.difficulty
    val level = combat.fieldLevel
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        SectionTitle(stringResource(R.string.field_number))
        FieldNumbers(level) { choice -> table.edit { it.copy(fieldLevel = choice) } }
        if (!table.isGame) DifficultyChips(difficulty) { choice -> table.change { it.copy(config = it.config.copy(difficulty = choice)) } }
        if (level == null) {
            Text(stringResource(R.string.field_number_hint), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            if (Experience.isQuickCombat(level, table.player(Side.ATTACKER)?.level ?: 1)) {
                Banner(stringResource(R.string.quick_combat_text), title = stringResource(R.string.quick_combat)) {
                    Button(onClick = { table.edit { it.copy(started = true, ending = CombatEnding(EndWay.QUICK, Side.ATTACKER)) } }) { Text(stringResource(R.string.quick_combat_take)) }
                }
            }
            GuardsPanel(level, difficulty)
        }
        SwitchRow(stringResource(R.string.combat_battlefield), combat.battlefieldBoard, { board -> table.edit { it.copy(battlefieldBoard = board) } }, subtitle = stringResource(R.string.combat_battlefield_guards))
        StepTakes(partsOf(table))
    }
}

@Composable
fun DifficultyChips(selected: Difficulty, onSelect: (Difficulty) -> Unit) {
    ChoiceChips(Difficulty.entries, selected, { difficultyName(it) }, { choice -> choice?.let(onSelect) })
}

/** Which cards guard a field of this level. The back of a card tells from which deck it comes. */
@Composable
fun GuardsPanel(level: Int, difficulty: Difficulty) {
    val content = LocalGuide.current.content
    val guards = remember(content, level, difficulty) { RuleTables(content.engine).guards(level, difficulty) }
    val decks = remember(content) { content.units.filter { it.kind == UnitKind.NEUTRAL && it.product == CORE }.associate { it.tier to it.pics.getOrNull(1) } }
    Panel {
        Text(stringResource(R.string.guards_draw, RuleTables.roman(level), difficultyName(difficulty)), style = MaterialTheme.typography.labelLarge)
        for ((tier, count) in guards) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                val name = stringResource(R.string.guards_count, count, stringResource(tierName(tier)))
                Thumb(decks[tier]?.let { Shown(it, name) }, "cards", width = 36.dp, height = 50.dp) { TierStar(tier) }
                Text(name, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

/** Fights with Heroes: a siege has Walls, and players may use the board of the Battlefield expansion. */
@Composable
private fun Place(table: CombatTable) {
    val combat = table.combat
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        SectionTitle(stringResource(R.string.combat_place))
        SwitchRow(stringResource(R.string.combat_siege), combat.siege, { siege -> table.edit { it.copy(siege = siege).withTower() } }, subtitle = stringResource(R.string.combat_siege_about))
        SwitchRow(stringResource(R.string.combat_battlefield), combat.battlefieldBoard, { board -> table.edit { it.copy(battlefieldBoard = board).withTower() } }, subtitle = stringResource(R.string.form_battlefield_about))
        if (combat.siege) RulingCard("R-13")
        StepTakes(partsOf(table))
    }
}

// ------------------------------------------------------------------------------------------------ units

@Composable
private fun Units(table: CombatTable, side: Side) {
    val guide = LocalGuide.current
    val combat = table.combat
    val fighters = combat.fighters.filter { it.side == side }
    val army = table.player(side)?.army.orEmpty()
    var adding by rememberSaveable { mutableStateOf(false) }
    var tier by rememberSaveable { mutableStateOf<Tier?>(null) }
    val isGuard = table.isGuard(side)
    val missing = remember(guide.content, combat.fieldLevel, table.session.config.difficulty, fighters, isGuard) {
        val level = combat.fieldLevel
        if (!isGuard || level == null) {
            emptyMap()
        } else {
            RuleTables(guide.content.engine).guards(level, table.session.config.difficulty).mapValues { (wanted, count) -> count - fighters.count { it.tier == wanted } }.filterValues { it > 0 }
        }
    }
    val pick = { wanted: Tier? ->
        tier = wanted
        adding = true
    }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        SectionTitle(if (isGuard) sideName(table, side) else stringResource(R.string.combat_units_of, sideName(table, side)))
        Text(
            if (isGuard) stringResource(R.string.combat_guards_hint) else stringResource(R.string.combat_units_hint, combat.size(side), table.limit),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        for (entry in army) ArmyChoice(table, side, entry, fighters)
        for (fighter in fighters.filter { it.armyKey == null }) FormUnitRow(fighter) { table.edit { it.without(fighter.key) } }
        for ((wanted, count) in missing) {
            OutlinedButton(onClick = { pick(wanted) }) { Text(stringResource(R.string.combat_guard_pick, stringResource(tierName(wanted)), count)) }
        }
        if (missing.isEmpty()) OutlinedButton(onClick = { pick(null) }) { Text(stringResource(R.string.unit_add)) }
    }
    if (adding) {
        UnitPicker(stringResource(R.string.unit_add), table.player(side)?.faction, tier, onClose = { adding = false }) { unit ->
            table.edit { it.with(side, unit, unit[guide.lang], table.book.pack(unit.id)) }
            adding = false
        }
    }
}

/** A unit of the army tracker: ticked when it takes part. */
@Composable
private fun ArmyChoice(table: CombatTable, side: Side, entry: ArmyUnit, fighters: List<Fighter>) {
    val guide = LocalGuide.current
    val unit = table.book.unit(entry.unitId)
    val name = (unit?.get(guide.lang) ?: entry.name).asTitle()
    val fighter = fighters.firstOrNull { it.armyKey == entry.key }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Checkbox(
            checked = fighter != null,
            onCheckedChange = { table.edit { state -> if (fighter != null) state.without(fighter.key) else state.with(side, entry, table.book) } },
            enabled = fighter != null || table.combat.size(side) < table.limit,
            modifier = Modifier.semantics { contentDescription = name },
        )
        if (unit != null) UnitBadge(unit, entry.pack)
        Column(Modifier.weight(1f).padding(start = 4.dp)) {
            Text(name, style = MaterialTheme.typography.bodyLarge)
            Text(stringResource(if (entry.pack) R.string.side_pack else R.string.side_few), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun FormUnitRow(fighter: Fighter, onRemove: () -> Unit) {
    val name = fighterName(fighter)
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        FighterBadge(fighter)
        Text(name, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        val remove = stringResource(R.string.remove, name)
        IconButton(onClick = onRemove) { Icon(Icons.Filled.Clear, contentDescription = remove) }
    }
}

// ------------------------------------------------------------------------------------------------ board

@Composable
fun TokenChoice(table: CombatTable) {
    Column {
        SectionTitle(stringResource(R.string.combat_token))
        ChoiceChips(Side.entries, table.combat.token, { sideName(table, it) }, { side -> if (side != null) table.edit { it.copy(token = side) } })
        Text(
            stringResource(if (table.isFinalBattle) R.string.combat_token_first else R.string.combat_token_attacker),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** The board with everything on its place, and the rules for putting it there, for exactly this kind of Combat. */
@Composable
private fun Deployment(table: CombatTable) {
    val combat = table.combat
    val content = LocalGuide.current.content
    val ids = buildList {
        if (combat.battlefieldBoard) {
            add("rules/battlefield/combat")
            if (!table.isFinalBattle) add("rules/battlefield/regular")
            if (combat.siege) add("rules/battlefield/siege")
        } else {
            add(if (combat.opponent == Opponent.NEUTRAL) "rules/combat/neutral-setup" else "rules/combat/board")
            if (combat.siege) add("rules/combat/siege")
        }
        if (combat.opponent == Opponent.AI_HERO) add("rules/solo/ai-combat")
    }
    val figures = if (combat.battlefieldBoard) listOf("play/battlefield") else listOfNotNull("play/siege".takeIf { combat.siege }, "play/combat-board", "play/combat-units")
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle(stringResource(R.string.combat_deploy))
        CaptionedDrawing(boardOf(table), maxWidth = 440.dp)
        Expandable(stringResource(R.string.combat_deploy_steps), subtitle = stringResource(R.string.combat_deploy_about), icon = "hex", key = "deploy") {
            for (article in ids.mapNotNull(content::article)) {
                BlockList(article.blocks.filter { it.k == BlockKind.STEP }.ifEmpty { article.blocks.filter { it.k == BlockKind.BULLET } })
                LinkRow(Link(Link.ARTICLE, article.id))
            }
            Figures(figures, hint = true)
        }
    }
}
