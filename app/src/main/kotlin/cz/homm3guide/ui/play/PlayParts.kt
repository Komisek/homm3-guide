// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.play

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cz.homm3guide.R
import cz.homm3guide.engine.Difficulty
import cz.homm3guide.engine.Experience
import cz.homm3guide.engine.GameSession
import cz.homm3guide.engine.PlayerState
import cz.homm3guide.engine.Purse
import cz.homm3guide.engine.Resource
import cz.homm3guide.engine.RoundType
import cz.homm3guide.engine.RuleTables
import cz.homm3guide.engine.Seat
import cz.homm3guide.engine.SetupConfig
import cz.homm3guide.engine.Stage
import cz.homm3guide.ui.LocalApp
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.components.IconValue
import cz.homm3guide.ui.icons.GuideIcons
import kotlinx.serialization.json.Json

/** The game that is set up or played, or null. */
@Composable
fun runningGame(): GameSession? {
    val session by LocalApp.current.sessions.session.collectAsStateWithLifecycle()
    return session
}

/** Nobody wants to unlock the phone in the middle of a turn. The settings can switch this off. */
@Composable
fun KeepScreenOn() {
    val view = LocalView.current
    val wanted = LocalGuide.current.settings.keepScreenOn
    DisposableEffect(view, wanted) {
        view.keepScreenOn = wanted
        onDispose { view.keepScreenOn = false }
    }
}

/** Takes back the last change of the running game. */
@Composable
fun UndoButton() {
    val sessions = LocalApp.current.sessions
    val canUndo by sessions.canUndo.collectAsStateWithLifecycle()
    IconButton(onClick = sessions::undo, enabled = canUndo) {
        Icon(GuideIcons["undo"], contentDescription = stringResource(R.string.undo))
    }
}

@Composable
fun difficultyName(difficulty: Difficulty): String = stringResource(
    when (difficulty) {
        Difficulty.EASY -> R.string.difficulty_easy
        Difficulty.NORMAL -> R.string.difficulty_normal
        Difficulty.HARD -> R.string.difficulty_hard
        Difficulty.IMPOSSIBLE -> R.string.difficulty_impossible
    },
)

@Composable
fun roundTypeName(type: RoundType): String = stringResource(
    when (type) {
        RoundType.NO_INCOME -> R.string.round_no_income
        RoundType.RESOURCE -> R.string.round_resource
        RoundType.ASTROLOGERS -> R.string.round_astrologers
    },
)

@Composable
fun resourceName(resource: Resource): String = stringResource(
    when (resource) {
        Resource.GOLD -> R.string.gold
        Resource.MATERIALS -> R.string.materials
        Resource.VALUABLES -> R.string.valuables
    },
)

fun resourceIcon(resource: Resource): String = when (resource) {
    Resource.GOLD -> "gold"
    Resource.MATERIALS -> "materials"
    Resource.VALUABLES -> "valuables"
}

/** All three resources in one line. */
@Composable
fun PurseLine(purse: Purse, modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        for (resource in Resource.entries) IconValue(resourceIcon(resource), "${purse[resource]}", resourceName(resource))
    }
}

private val SESSION_SAVER = Saver<GameSession, String>(
    save = { Json.encodeToString(GameSession.serializer(), it) },
    restore = { Json.decodeFromString(GameSession.serializer(), it) },
)

/** A pretended game for the tools, when no game is running. It is gone when the screen is closed. */
@Composable
fun rememberPractice(vararg names: String): MutableState<GameSession> {
    val difficulty = LocalGuide.current.settings.difficulty ?: Difficulty.NORMAL
    return rememberSaveable(stateSaver = SESSION_SAVER) {
        val seats = names.mapIndexed { index, name -> Seat(name, team = index) }
        mutableStateOf(GameSession("practice", 0, "", SetupConfig(seats = seats, difficulty = difficulty), Stage.PLAYING, players = seats.map { PlayerState(it.name, team = it.team) }))
    }
}

/** The seven field numbers in one line. */
@Composable
fun FieldNumbers(selected: Int?, onSelect: (Int) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp).selectableGroup(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        for (level in 1..Experience.MAX_LEVEL) {
            val isSelected = level == selected
            Surface(
                selected = isSelected,
                onClick = { onSelect(level) },
                modifier = Modifier.weight(1f).height(48.dp),
                shape = MaterialTheme.shapes.small,
                color = if (isSelected) scheme.secondaryContainer else scheme.surface,
                border = if (isSelected) null else BorderStroke(1.dp, scheme.outline),
            ) {
                Box(contentAlignment = Alignment.Center) { Text(RuleTables.roman(level), style = MaterialTheme.typography.labelLarge, maxLines = 1) }
            }
        }
    }
}
