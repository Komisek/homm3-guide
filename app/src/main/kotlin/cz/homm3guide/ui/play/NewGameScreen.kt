// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.play

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import cz.homm3guide.R
import cz.homm3guide.content.ScenarioHead
import cz.homm3guide.engine.Difficulty
import cz.homm3guide.engine.GameFactory
import cz.homm3guide.engine.GameForm
import cz.homm3guide.engine.GameFormRules
import cz.homm3guide.engine.GameKind
import cz.homm3guide.engine.Seat
import cz.homm3guide.engine.Teams
import cz.homm3guide.ui.LocalApp
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.components.AskDialog
import cz.homm3guide.ui.components.Banner
import cz.homm3guide.ui.components.BannerKind
import cz.homm3guide.ui.components.ChoiceChips
import cz.homm3guide.ui.components.NavRow
import cz.homm3guide.ui.components.Panel
import cz.homm3guide.ui.components.PickField
import cz.homm3guide.ui.components.PickSheet
import cz.homm3guide.ui.components.RulingCard
import cz.homm3guide.ui.components.Screen
import cz.homm3guide.ui.components.SectionTitle
import cz.homm3guide.ui.components.Stepper
import cz.homm3guide.ui.components.SwitchRow
import cz.homm3guide.ui.components.containsWords
import cz.homm3guide.ui.drawings.factionColor
import cz.homm3guide.ui.nav.LocalNavigator
import cz.homm3guide.ui.nav.Route
import cz.homm3guide.ui.pictures.SmallToken
import cz.homm3guide.ui.scenarios.MapPreview
import cz.homm3guide.ui.scenarios.lengthText
import cz.homm3guide.ui.scenarios.modeIcon
import cz.homm3guide.ui.scenarios.modeName
import cz.homm3guide.ui.scenarios.playersText
import cz.homm3guide.ui.text
import kotlinx.serialization.json.Json
import java.util.UUID

/** Keeps the half-filled form when the phone is turned or the system closes the app in the background. */
private val FORM_SAVER = Saver<GameForm, String>(
    save = { Json.encodeToString(GameForm.serializer(), it) },
    restore = { Json.decodeFromString(GameForm.serializer(), it) },
)

/** The questions before a game: what, who, how hard. They decide what the setup list contains. */
@Composable
fun NewGameScreen(scenario: String?) {
    val app = LocalApp.current
    val guide = LocalGuide.current
    val navigator = LocalNavigator.current
    val rules = remember(guide.content) { GameFormRules(guide.content) }
    var form by rememberSaveable(stateSaver = FORM_SAVER) { mutableStateOf(rules.start(scenario, guide.settings.difficulty)) }
    var picking by rememberSaveable { mutableStateOf(false) }
    var asking by rememberSaveable { mutableStateOf(false) }
    val running = runningGame()
    val head = rules.head(form)
    val kind = rules.kind(form)
    val title = head?.title ?: stringResource(R.string.form_free)
    val names = form.seats.indices.map { stringResource(R.string.form_seat, it + 1) }
    val start = {
        val config = rules.config(form) { names[it] }
        val session = GameFactory(guide.content).create(UUID.randomUUID().toString(), System.currentTimeMillis(), title, config, guide.lang)
        app.sessions.start(if (head == null) session.copy(lastRound = form.rounds) else session)
        navigator.replaceBy(Route.Setup)
    }
    Screen(title = stringResource(R.string.new_game)) {
        item("scenario") { ScenarioField(head, title) { picking = true } }
        if (kind == GameKind.TUTORIAL) item("tutorial") { Banner(stringResource(R.string.form_tutorial)) }
        val range = rules.players(form)
        item("players") {
            SectionTitle(stringResource(R.string.form_players))
            if (range.first < range.last) {
                ChoiceChips(range.toList(), form.seats.size, { pluralStringResource(R.plurals.players, it, it) }, { count -> count?.let { form = rules.withPlayers(form, it) } })
            }
        }
        itemsIndexed(form.seats, key = { index, _ -> "seat/$index" }) { index, seat ->
            SeatPanel(rules, form, index, seat, names[index], fixed = kind == GameKind.TUTORIAL) { form = it }
        }
        if (head == null && form.seats.size > 1) {
            item("teams") {
                SectionTitle(stringResource(R.string.scenario_teams))
                ChoiceChips(rules.possibleTeams(form.seats.size), form.teams, { teamsName(it) }, { teams -> teams?.let { form = form.copy(teams = it) } })
            }
        }
        if (rules.needsDifficulty(form)) {
            item("difficulty") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionTitle(stringResource(R.string.difficulty))
                    ChoiceChips(Difficulty.entries, form.difficulty, { difficultyName(it) }, { form = form.copy(difficulty = it) })
                    if (head?.campaign != null) RulingCard("R-28")
                }
            }
        }
        if (kind == GameKind.STANDARD) {
            item("options") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    SectionTitle(stringResource(R.string.form_options))
                    if (head == null) RoundsRow(form) { form = it }
                    if (head?.mode != "battlefield") {
                        SwitchRow(stringResource(R.string.form_battlefield), form.battlefieldBoard, { form = form.copy(battlefieldBoard = it) }, subtitle = stringResource(R.string.form_battlefield_about))
                    }
                }
            }
        }
        item("start") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (!rules.isComplete(form)) Text(stringResource(R.string.form_difficulty_needed), style = MaterialTheme.typography.bodyMedium)
                Button(enabled = rules.isComplete(form), onClick = { if (running == null) start() else asking = true }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                    Text(stringResource(R.string.form_start))
                }
            }
        }
    }
    if (picking) {
        ScenarioPicker(onClose = { picking = false }) { id ->
            form = rules.withScenario(form, id)
            picking = false
        }
    }
    if (asking && running != null) {
        AskDialog(
            title = stringResource(R.string.form_replace_title),
            text = stringResource(R.string.form_replace_text, running.title),
            confirm = stringResource(R.string.form_replace),
            onConfirm = start,
            onClose = { asking = false },
        )
    }
}

@Composable
private fun teamsName(teams: Teams): String = stringResource(
    when (teams) {
        Teams.EACH -> R.string.teams_each
        Teams.TWO -> R.string.teams_two
        Teams.TOGETHER -> R.string.teams_together
    },
)

@Composable
private fun ScenarioField(head: ScenarioHead?, title: String, onPick: () -> Unit) {
    val guide = LocalGuide.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Panel(onClick = onPick) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.form_scenario), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        head?.let { scenarioFacts(it) } ?: stringResource(R.string.form_free_about),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(stringResource(R.string.change), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
        }
        val missing = head?.let { guide.filter.missing(it.products) }.orEmpty()
        if (missing.isNotEmpty()) Banner(guide.products(missing), kind = BannerKind.CAUTION, title = stringResource(R.string.scenario_missing_title))
    }
}

@Composable
private fun scenarioFacts(head: ScenarioHead): String =
    listOfNotNull(modeName(head.mode), playersText(head.players), lengthText(head.length), LocalGuide.current.product(head.bookProduct)).distinct().joinToString(" · ")

@Composable
private fun ScenarioPicker(onClose: () -> Unit, onPick: (String?) -> Unit) {
    val guide = LocalGuide.current
    PickSheet(stringResource(R.string.form_scenario), stringResource(R.string.scenario_filter), onClose) { query ->
        if (query.isBlank()) {
            item("free") { NavRow(stringResource(R.string.form_free), { onPick(null) }, subtitle = stringResource(R.string.form_free_about), icon = "map") }
        }
        val found = guide.content.scenarioHeads.filter { containsWords(query, it.title, it.campaign?.name) }
        items(found, key = { it.id }) { head ->
            NavRow(head.title, { onPick(head.id) }, subtitle = scenarioFacts(head), icon = modeIcon(head.mode), muted = guide.filter.missing(head.products).isNotEmpty(), trailing = { MapPreview(head.id) })
        }
    }
}

/** Name, faction and Hero of one player. In the Introduction Scenario both sides are fixed. */
@Composable
private fun SeatPanel(rules: GameFormRules, form: GameForm, index: Int, seat: Seat, defaultName: String, fixed: Boolean, onChange: (GameForm) -> Unit) {
    val guide = LocalGuide.current
    val taken = rules.taken(form, index)
    Panel {
        OutlinedTextField(
            value = seat.name,
            onValueChange = { onChange(rules.withName(form, index, it)) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(defaultName) },
            placeholder = { Text(stringResource(R.string.form_name)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
        )
        val open = stringResource(R.string.form_open)
        val takenText = stringResource(R.string.form_taken)
        val notOwned = stringResource(R.string.not_owned)
        PickField(
            label = stringResource(R.string.form_faction),
            selected = seat.faction,
            options = guide.content.factions.map { it.first },
            name = { guide.faction(it).orEmpty() },
            none = open,
            onPick = { onChange(rules.withFaction(form, index, it)) },
            enabled = !fixed,
            sign = { FactionSign(it) },
            note = { faction -> if (faction in taken) takenText else notOwned.takeIf { !guide.filter.fits(guide.content.town(faction)?.product) } },
            isFree = { it !in taken },
        )
        if (seat.faction != null) {
            PickField(
                label = stringResource(R.string.hero),
                selected = seat.heroId,
                options = rules.heroes(form, seat).map { it.id },
                name = { guide.content.hero(it)?.name.orEmpty() },
                none = open,
                onPick = { onChange(rules.withHero(form, index, it)) },
                enabled = !fixed,
                sign = { id -> guide.content.hero(id)?.pics?.firstOrNull()?.let { SmallToken(it, size = 64.dp) } },
                note = { id -> guide.content.hero(id)?.let { "${it.heroClass} · ${it.specialty}" } },
            )
        }
    }
}

/** A faction by its Town Board, or by the colour of its cubes and models as long as that picture is not on the device. */
@Composable
private fun FactionSign(faction: String) {
    val cube = @Composable { Box(Modifier.size(24.dp).clip(MaterialTheme.shapes.extraSmall).background(factionColor(faction)).border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.extraSmall)) }
    val board = LocalGuide.current.content.town(faction)?.pics?.firstOrNull()
    if (board == null) cube() else SmallToken(board, size = 64.dp, instead = cube)
}

/** A free game can have a last round; a scenario brings its own. */
@Composable
private fun RoundsRow(form: GameForm, onChange: (GameForm) -> Unit) {
    val label = stringResource(R.string.last_round)
    Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        val rounds = form.rounds
        if (rounds == null) {
            TextButton(onClick = { onChange(form.copy(rounds = DEFAULT_ROUNDS)) }) { Text(stringResource(R.string.no_limit)) }
        } else {
            Stepper(rounds, label, { by -> onChange(form.copy(rounds = (rounds + by).takeIf { it > 0 })) }, min = 0, max = 30)
        }
    }
}

private const val DEFAULT_ROUNDS = 12
