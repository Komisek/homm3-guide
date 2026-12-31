// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.play

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.homm3guide.R
import cz.homm3guide.content.Link
import cz.homm3guide.data.ProfileChoice
import cz.homm3guide.engine.GameSession
import cz.homm3guide.engine.Stage
import cz.homm3guide.ui.LocalApp
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.components.AskDialog
import cz.homm3guide.ui.components.GridTile
import cz.homm3guide.ui.components.LinkRow
import cz.homm3guide.ui.components.NavRow
import cz.homm3guide.ui.components.Panel
import cz.homm3guide.ui.components.Screen
import cz.homm3guide.ui.components.SectionTitle
import cz.homm3guide.ui.components.TileGrid
import cz.homm3guide.ui.follow
import cz.homm3guide.ui.more.PresetChips
import cz.homm3guide.ui.more.ProductPreset
import cz.homm3guide.ui.more.with
import cz.homm3guide.ui.nav.LocalNavigator
import cz.homm3guide.ui.nav.Route
import cz.homm3guide.ui.nav.Tab
import cz.homm3guide.ui.pictures.PictureCard
import cz.homm3guide.ui.pictures.isNoteworthy

/** The first screen: go on with the running game, start a new one, or use a tool on its own. */
@Composable
fun PlayHome() {
    val guide = LocalGuide.current
    val navigator = LocalNavigator.current
    val session = runningGame()
    val pictures by LocalApp.current.pictures.status.follow()
    Screen(title = stringResource(R.string.app_name), isTab = true) {
        val isNew = !guide.settings.welcomeDone && guide.settings.owned.isEmpty()
        if (isNew) item("welcome") { WelcomeCard() }
        // One question after the other: the boxes decide which pictures are worth the download.
        if (pictures.isNoteworthy && (!isNew || pictures.order.wasAsked)) item("pictures") { PictureCard() }
        if (session != null) item("running") { RunningGame(session) }
        item("new") {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                SectionTitle(stringResource(R.string.new_game))
                NavRow(stringResource(R.string.play_new), { navigator.open(Route.NewGame()) }, subtitle = stringResource(R.string.play_new_about), icon = "setup")
                NavRow(stringResource(R.string.tutorial), { navigator.open(Route.Tutorial) }, subtitle = stringResource(R.string.play_tutorial_about), icon = "flag")
                NavRow(stringResource(R.string.play_browse), { navigator.open(Tab.SCENARIOS) }, subtitle = stringResource(R.string.play_browse_about), icon = "map")
            }
        }
        item("tools") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionTitle(stringResource(R.string.tools))
                TileGrid(
                    listOf(
                        GridTile("swords", stringResource(R.string.combat_guide)) { navigator.open(Route.Combat) },
                        GridTile("guard", stringResource(R.string.guards)) { navigator.open(Route.Guards) },
                        GridTile("trade", stringResource(R.string.trade)) { navigator.open(Route.Trade) },
                        GridTile("score", stringResource(R.string.score)) { navigator.open(Route.Score) },
                        GridTile("find", stringResource(R.string.find_component)) { navigator.open(Route.FindComponent) },
                        GridTile("box", stringResource(R.string.put_away)) { navigator.open(Route.PutAway) },
                    ),
                )
            }
        }
        item("rules") {
            Column {
                SectionTitle(stringResource(R.string.quick_rules))
                for (id in listOf("rules/rounds/turn", "rules/rounds/movement-points", "rules/combat/round", "rules/map/fields")) LinkRow(Link(Link.ARTICLE, id))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WelcomeCard() {
    val app = LocalApp.current
    val guide = LocalGuide.current
    val navigator = LocalNavigator.current
    Panel(color = MaterialTheme.colorScheme.primaryContainer) {
        Text(stringResource(R.string.welcome_title), style = MaterialTheme.typography.titleMedium)
        Text(stringResource(R.string.welcome_text), style = MaterialTheme.typography.bodyMedium)
        Text(stringResource(R.string.welcome_unofficial), style = MaterialTheme.typography.bodyMedium)
        val products = guide.content.products
        PresetChips(guide.settings, products) { preset ->
            app.launch {
                settings.update {
                    // The example describes the big storage boxes, which nobody has with the Core Game alone.
                    it.with(preset, products).copy(profile = if (preset == ProductPreset.CORE) ProfileChoice.NONE else it.profile)
                }
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = { navigator.open(Route.Products) }) { Text(stringResource(R.string.preset_choose)) }
            TextButton(onClick = { app.launch { settings.update { it.copy(welcomeDone = true) } } }) { Text(stringResource(R.string.later)) }
        }
    }
}

/** Where the game stands, in words. */
@Composable
fun stageText(session: GameSession): String = when (session.stage) {
    Stage.SETUP -> stringResource(R.string.setup)
    Stage.PLAYING -> stringResource(R.string.round_number, session.round)
    Stage.PUT_AWAY -> stringResource(R.string.put_away)
}

private fun GameSession.route(): Route = when (stage) {
    Stage.SETUP -> Route.Setup
    Stage.PLAYING -> Route.Game
    Stage.PUT_AWAY -> Route.PutAway
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RunningGame(session: GameSession) {
    val app = LocalApp.current
    val navigator = LocalNavigator.current
    var asking by rememberSaveable { mutableStateOf(false) }
    Panel {
        Text(stringResource(R.string.running_game), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text(session.title, style = MaterialTheme.typography.titleLarge)
        Text(
            listOf(stageText(session), session.players.joinToString(", ") { it.name }).joinToString(" · "),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Button(onClick = { navigator.open(session.route()) }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.continue_)) }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (session.stage != Stage.PUT_AWAY) {
                TextButton(onClick = {
                    app.sessions.change { it.copy(stage = Stage.PUT_AWAY) }
                    navigator.open(Route.PutAway)
                }) { Text(stringResource(R.string.put_away)) }
            }
            TextButton(onClick = { asking = true }) { Text(stringResource(R.string.game_end)) }
        }
    }
    if (asking) EndGameDialog { asking = false }
}

/** Ends the game after a question. [then] runs when the game is gone. */
@Composable
fun EndGameDialog(then: () -> Unit = {}, onClose: () -> Unit) {
    val sessions = LocalApp.current.sessions
    AskDialog(
        title = stringResource(R.string.game_end_title),
        text = stringResource(R.string.game_end_text),
        confirm = stringResource(R.string.game_end),
        onConfirm = {
            sessions.end()
            then()
        },
        onClose = onClose,
    )
}
