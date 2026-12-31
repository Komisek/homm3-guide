// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.play

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cz.homm3guide.R
import cz.homm3guide.engine.GameSession
import cz.homm3guide.engine.LineKind
import cz.homm3guide.engine.PlannedLine
import cz.homm3guide.engine.PlannedPart
import cz.homm3guide.engine.PlannedStep
import cz.homm3guide.engine.PlannedTake
import cz.homm3guide.engine.SetupConfig
import cz.homm3guide.engine.SetupPlan
import cz.homm3guide.engine.SetupPlanner
import cz.homm3guide.engine.Stage
import cz.homm3guide.ui.LocalApp
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.boxes.TakeRow
import cz.homm3guide.ui.components.AskDialog
import cz.homm3guide.ui.components.Banner
import cz.homm3guide.ui.components.BannerKind
import cz.homm3guide.ui.components.Bullet
import cz.homm3guide.ui.components.CiteChips
import cz.homm3guide.ui.components.CitedText
import cz.homm3guide.ui.components.EmptyNote
import cz.homm3guide.ui.components.GuideIcon
import cz.homm3guide.ui.components.LinkRow
import cz.homm3guide.ui.components.NumberBadge
import cz.homm3guide.ui.components.ProgressLine
import cz.homm3guide.ui.components.RulingCard
import cz.homm3guide.ui.components.Screen
import cz.homm3guide.ui.nav.LocalNavigator
import cz.homm3guide.ui.nav.Route
import cz.homm3guide.ui.text
import cz.homm3guide.ui.theme.LocalGameColors

/** The setup list for a game, with the places of the storage profile in use. */
@Composable
fun rememberSetupPlan(config: SetupConfig): SetupPlan {
    val guide = LocalGuide.current
    return remember(guide.content, config, guide.profile, guide.owned) { SetupPlanner(guide.content, guide.profile, guide.owned).plan(config) }
}

/** The setup as a list to tick off. One step is open at a time; when it is done, the next one opens. */
@Composable
fun SetupScreen() {
    val session = runningGame() ?: return NoGame()
    val app = LocalApp.current
    val navigator = LocalNavigator.current
    val plan = rememberSetupPlan(session.config)
    val closed = session.setupDone + session.setupSkipped
    fun isClosed(step: PlannedStep) = step.parts.all { it.id in closed }
    fun nextOpen() = plan.steps.firstOrNull { !isClosed(it) }?.id
    var open by rememberSaveable { mutableStateOf(nextOpen()) }
    var asking by rememberSaveable { mutableStateOf(false) }
    // Whoever comes back finds the open step, with the last finished one above it.
    val state = rememberLazyListState(initialFirstVisibleItemIndex = (plan.steps.indexOfFirst { it.id == open } - 1).coerceAtLeast(0))
    // A finished step makes room for the next one, which should then be in view.
    var goTo by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(goTo) {
        val index = plan.steps.indexOfFirst { it.id == goTo }
        if (index >= 0) state.animateScrollToItem(index)
        goTo = null
    }
    val change = { step: PlannedStep, transform: (GameSession) -> GameSession ->
        app.sessions.change(transform)
        val after = app.sessions.session.value
        if (after != null && step.parts.all { it.id in after.setupDone + after.setupSkipped }) {
            val next = plan.steps.firstOrNull { other -> other.parts.any { it.id !in after.setupDone + after.setupSkipped } }?.id
            open = next
            goTo = next
        }
    }
    val finish = {
        app.sessions.change { it.copy(stage = Stage.PLAYING) }
        navigator.replaceBy(Route.Game)
    }
    val doneSteps = plan.steps.count(::isClosed)
    Screen(
        title = session.title,
        state = state,
        spacing = 8,
        actions = { UndoButton() },
        header = {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(stringResource(R.string.setup) + ": " + stringResource(R.string.steps_done, doneSteps, plan.steps.size), style = MaterialTheme.typography.labelLarge)
                ProgressLine(doneSteps, plan.steps.size)
            }
        },
    ) {
        itemsIndexed(plan.steps, key = { _, step -> step.id }) { _, step ->
            StepCard(step, session, isOpen = open == step.id, onOpen = { open = if (open == step.id) null else step.id }, onChange = { change(step, it) })
        }
        item("start") {
            val left = plan.steps.size - doneSteps
            Column(Modifier.padding(top = 10.dp)) {
                Button(onClick = { if (session.stage != Stage.PLAYING && left > 0) asking = true else finish() }, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(if (session.stage == Stage.PLAYING) R.string.back_to_game else R.string.game_start))
                }
            }
        }
    }
    if (asking) {
        val left = plan.steps.size - doneSteps
        AskDialog(
            title = stringResource(R.string.game_start_title),
            text = pluralStringResource(R.plurals.steps_open, left, left),
            confirm = stringResource(R.string.game_start),
            onConfirm = finish,
            onClose = { asking = false },
        )
    }
}

/** For screens that need a running game, when there is none (any more). */
@Composable
fun NoGame() {
    val navigator = LocalNavigator.current
    Screen(title = stringResource(R.string.running_game)) {
        item { EmptyNote(stringResource(R.string.no_game), icon = "resource-die") }
        item { OutlinedButton(onClick = { navigator.replaceBy(Route.NewGame()) }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.new_game)) } }
    }
}

private fun GameSession.closed(parts: List<PlannedPart>, skipped: Boolean): GameSession {
    val ids = parts.map { it.id }.toSet()
    return if (skipped) copy(setupSkipped = setupSkipped + ids, setupDone = setupDone - ids) else copy(setupDone = setupDone + ids, setupSkipped = setupSkipped - ids)
}

private fun GameSession.reopened(parts: List<PlannedPart>): GameSession {
    val ids = parts.map { it.id }.toSet()
    return copy(setupDone = setupDone - ids, setupSkipped = setupSkipped - ids)
}

@Composable
private fun StepCard(step: PlannedStep, session: GameSession, isOpen: Boolean, onOpen: () -> Unit, onChange: ((GameSession) -> GameSession) -> Unit) {
    val done = step.parts.all { it.id in session.setupDone }
    val skipped = !done && step.parts.all { it.id in session.setupDone + session.setupSkipped }
    val expanded = stringResource(if (isOpen) R.string.expanded else R.string.collapsed)
    Card(
        Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(if (isOpen) 2.dp else 1.dp, if (isOpen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
    ) {
        Row(
            Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onOpen).semantics { stateDescription = expanded }.heightIn(min = 52.dp).padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (done) GuideIcon("check", label = stringResource(R.string.done), tint = LocalGameColors.current.good, size = 26.dp) else NumberBadge(step.number)
            Column(Modifier.weight(1f)) {
                Text(text(step.title), style = MaterialTheme.typography.titleSmall, color = if (done || skipped) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface)
                val count = step.parts.count { it.id in session.setupDone }
                val note = if (skipped) stringResource(R.string.skipped) else if (count in 1 until step.parts.size) stringResource(R.string.steps_done_short, count, step.parts.size) else null
                if (note != null) Text(note, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(if (isOpen) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown, contentDescription = null)
        }
        AnimatedVisibility(isOpen) { StepBody(step, session, onChange) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StepBody(step: PlannedStep, session: GameSession, onChange: ((GameSession) -> GameSession) -> Unit) {
    var why by rememberSaveable(step.id) { mutableStateOf(false) }
    // What is the same for all players is said once.
    val sharedLines = step.parts.first().lines.filter { line -> step.parts.all { line in it.lines } }
    val sharedTake = step.parts.first().take.filter { take -> step.parts.all { take in it.take } }
    Column(Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Lines(sharedLines)
        Takes(sharedTake)
        val single = step.parts.singleOrNull()
        if (single == null) {
            for (part in step.parts) PlayerPart(part, session, part.lines - sharedLines.toSet(), part.take - sharedTake.toSet(), onChange)
        }
        val isClosed = step.parts.all { it.id in session.setupDone + session.setupSkipped }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (isClosed) {
                OutlinedButton(onClick = { onChange { it.reopened(step.parts) } }) { Text(stringResource(R.string.reopen)) }
            } else {
                Button(onClick = { onChange { it.closed(step.parts, skipped = false) } }) { Text(stringResource(if (single == null) R.string.done_for_all else R.string.done)) }
                TextButton(onClick = { onChange { it.closed(step.parts, skipped = true) } }) { Text(stringResource(R.string.skip)) }
            }
            if (step.cites.isNotEmpty() || step.related.isNotEmpty() || step.rulings.isNotEmpty()) TextButton(onClick = { why = !why }) { Text(stringResource(R.string.why)) }
        }
        if (why) {
            CiteChips(step.cites)
            for (id in step.rulings) RulingCard(id)
            for (link in step.related) LinkRow(link)
        }
    }
}

@Composable
private fun PlayerPart(part: PlannedPart, session: GameSession, lines: List<PlannedLine>, take: List<PlannedTake>, onChange: ((GameSession) -> GameSession) -> Unit) {
    val name = part.seat?.let { session.players.getOrNull(it)?.name }.orEmpty()
    val done = part.id in session.setupDone
    Row(Modifier.fillMaxWidth()) {
        Checkbox(done, { checked -> onChange { if (checked) it.closed(listOf(part), skipped = false) else it.reopened(listOf(part)) } }, Modifier.semantics { contentDescription = name })
        Column(Modifier.weight(1f).padding(top = 13.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(name, style = MaterialTheme.typography.titleSmall)
            Lines(lines)
            Takes(take)
        }
    }
}

@Composable
private fun Takes(take: List<PlannedTake>) {
    for (item in take) TakeRow(item)
}

/** Rules are plain bullets. What belongs to this very game stands out. */
@Composable
private fun Lines(lines: List<PlannedLine>) {
    for (line in lines) {
        val value = text(line.text)
        val cites = listOfNotNull(line.cite)
        when (line.kind) {
            LineKind.GENERAL -> Bullet(value, cites = cites)
            LineKind.VALUE -> Bullet(value, cites = cites, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold))
            LineKind.SCENARIO -> Marked("map", stringResource(R.string.form_scenario)) { CitedText(value, cites) }
            LineKind.MISSING -> Marked("question", stringResource(R.string.unknown)) { CitedText(value, cites, style = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)) }
            LineKind.WARNING -> Banner("", kind = BannerKind.CAUTION) { CitedText(value, cites, style = MaterialTheme.typography.bodyMedium) }
        }
    }
}

@Composable
private fun Marked(icon: String, label: String, content: @Composable () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        GuideIcon(icon, label = label, tint = MaterialTheme.colorScheme.primary, size = 18.dp, modifier = Modifier.padding(top = 2.dp))
        content()
    }
}
