// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.play

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.homm3guide.R
import cz.homm3guide.engine.GameSession
import cz.homm3guide.engine.Stage
import cz.homm3guide.ui.LocalApp
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.components.GuideIcon
import cz.homm3guide.ui.components.Screen
import cz.homm3guide.ui.theme.LocalGameColors

/** The running game: a page for the round and one for each player. The app reminds and counts, it never forbids. */
@Composable
fun GameScreen() {
    val session = runningGame() ?: return NoGame()
    if (session.stage == Stage.SETUP) return SetupScreen()
    val app = LocalApp.current
    KeepScreenOn()
    // Page 0 is the round, the others are the players in the order of their seats.
    var page by rememberSaveable { mutableIntStateOf(0) }
    val shown = page.coerceIn(0, session.players.size)
    val states = (0..session.players.size).map { key(it) { rememberLazyListState() } }
    // A new round is read from its beginning.
    var roundSeen by rememberSaveable { mutableIntStateOf(session.round) }
    LaunchedEffect(session.round) {
        if (roundSeen != session.round) states[0].scrollToItem(0)
        roundSeen = session.round
    }
    val change = { transform: (GameSession) -> GameSession -> app.sessions.change(transform) }
    Screen(
        title = session.title,
        state = states[shown],
        spacing = 10,
        actions = { UndoButton() },
        header = { Pages(session, shown) { page = it } },
    ) {
        if (shown == 0) {
            roundPage(session, change, onPlayer = { page = it + 1 })
        } else {
            playerPage(session, shown - 1, change, onNext = { next -> page = if (next == null) 0 else next + 1 })
        }
    }
}

@Composable
private fun Pages(session: GameSession, shown: Int, onSelect: (Int) -> Unit) {
    ScrollableTabRow(selectedTabIndex = shown, edgePadding = 8.dp, containerColor = MaterialTheme.colorScheme.surface, divider = {}) {
        Tab(shown == 0, { onSelect(0) }, text = { Text(stringResource(R.string.round_number, session.round)) })
        session.players.forEachIndexed { index, player ->
            Tab(
                selected = shown == index + 1,
                onClick = { onSelect(index + 1) },
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(player.name)
                        if (player.turnDone) GuideIcon("check", label = stringResource(R.string.turn_done), tint = LocalGameColors.current.good, size = 16.dp)
                    }
                },
            )
        }
    }
}

/** Faction and Hero of a player in one line. */
@Composable
fun heroLine(faction: String?, heroId: String?): String {
    val guide = LocalGuide.current
    return listOfNotNull(guide.faction(faction), heroId?.let(guide.content::hero)?.name).joinToString(" · ")
}
