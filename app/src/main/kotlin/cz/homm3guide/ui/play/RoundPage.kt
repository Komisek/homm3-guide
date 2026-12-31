// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.play

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import cz.homm3guide.R
import cz.homm3guide.content.BlockKind
import cz.homm3guide.content.Cite
import cz.homm3guide.content.Link
import cz.homm3guide.content.Scenario
import cz.homm3guide.content.ScenarioEvent
import cz.homm3guide.content.ScenarioHead
import cz.homm3guide.engine.Countdown
import cz.homm3guide.engine.GameKind
import cz.homm3guide.engine.GameSession
import cz.homm3guide.engine.GameSummary
import cz.homm3guide.engine.PlayerState
import cz.homm3guide.engine.RoundGuide
import cz.homm3guide.engine.RoundTask
import cz.homm3guide.engine.RoundTaskKind
import cz.homm3guide.engine.RoundType
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.components.AskDialog
import cz.homm3guide.ui.components.Banner
import cz.homm3guide.ui.components.BannerKind
import cz.homm3guide.ui.components.BlockList
import cz.homm3guide.ui.components.CitedText
import cz.homm3guide.ui.components.Expandable
import cz.homm3guide.ui.components.GuideIcon
import cz.homm3guide.ui.components.GuideSheet
import cz.homm3guide.ui.components.IconBadge
import cz.homm3guide.ui.components.LinkRow
import cz.homm3guide.ui.components.NavRow
import cz.homm3guide.ui.components.NumberBadge
import cz.homm3guide.ui.components.Panel
import cz.homm3guide.ui.components.SHORT_LINE
import cz.homm3guide.ui.components.SectionTitle
import cz.homm3guide.ui.components.Spoiler
import cz.homm3guide.ui.components.Stepper
import cz.homm3guide.ui.components.Tag
import cz.homm3guide.ui.components.lineWidth
import cz.homm3guide.ui.components.shareText
import cz.homm3guide.ui.drawings.Drawing
import cz.homm3guide.ui.drawings.drawingText
import cz.homm3guide.ui.nav.LocalNavigator
import cz.homm3guide.ui.nav.Route
import cz.homm3guide.ui.pictures.Figures
import cz.homm3guide.ui.pictures.Shown
import cz.homm3guide.ui.pictures.Thumb
import cz.homm3guide.ui.pictures.shownAs
import cz.homm3guide.ui.text
import cz.homm3guide.ui.theme.LocalGameColors

typealias Change = ((GameSession) -> GameSession) -> Unit

/** The page of the round: what happens at its start, who plays, what the scenario wants. */
fun LazyListScope.roundPage(session: GameSession, change: Change, onPlayer: (Int) -> Unit) {
    item("head") { RoundHead(session, change) }
    item("special") { KindCard(session) }
    item("tasks") { StartOfRound(session, change) }
    item("order") { TurnOrder(session, change, onPlayer) }
    item("events") { WaitingEvents(session, change) }
    item("countdowns") { Countdowns(session, change) }
    item("notes") { Notes(session, change) }
    item("share") { ShareGame(session) }
    item("links") { GameLinks(session) }
    item("next") { NextRound(session, change) }
}

/** What the content knows about the scenario of the game. */
class GameContent(val head: ScenarioHead?, val scenario: Scenario?) {
    val kind = GameKind.of(head)
    val guide = RoundGuide(kind, scenario)
}

@Composable
fun gameContent(session: GameSession): GameContent {
    val content = LocalGuide.current.content
    val id = session.config.scenarioId
    return remember(content, id) { GameContent(id?.let(content::scenarioHead), id?.let(content::scenario)) }
}

@Composable
private fun RoundHead(session: GameSession, change: Change) {
    val game = gameContent(session)
    var editing by rememberSaveable { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            IconBadge(if (session.roundType == RoundType.ASTROLOGERS) "star" else if (session.roundType == RoundType.RESOURCE) "valuables" else "clock")
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.round_number, session.round), style = MaterialTheme.typography.headlineSmall)
                val last = session.lastRound
                val left = when {
                    last == null -> null
                    session.isLastRound -> stringResource(R.string.last_round)
                    else -> stringResource(R.string.last_round_is, last)
                }
                val type = if (game.kind == GameKind.SKIRMISH) null else roundTypeName(session.roundType)
                Text(listOfNotNull(type, left).joinToString(" · "), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            TextButton(onClick = { editing = true }) { Text(stringResource(R.string.change)) }
        }
        // Where the black cube should lie now. A game that goes on after the last space has no place for it.
        if (game.kind != GameKind.SKIRMISH) {
            val track = "track/${session.round}"
            val words = drawingText(track)
            Drawing(Shown(track, words), words, maxWidth = 440.dp)
        }
        if (session.isLastRound) {
            Banner(game.scenario?.limit?.let { text(it) } ?: stringResource(R.string.last_round_text), kind = BannerKind.CAUTION, title = stringResource(R.string.last_round_title))
        }
    }
    if (editing) RoundSheet(session, change) { editing = false }
}

/** For a miscounted round, or when the players agree on another end. */
@Composable
private fun RoundSheet(session: GameSession, change: Change, onClose: () -> Unit) {
    GuideSheet(stringResource(R.string.round_correct), onClose) {
        val round = stringResource(R.string.round_current)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(round, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
            Stepper(session.round, round, { by -> change { it.copy(round = (it.round + by).coerceAtLeast(1)) } }, min = 1, max = 99)
        }
        val last = stringResource(R.string.last_round)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(last, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
            val limit = session.lastRound
            if (limit == null) {
                TextButton(onClick = { change { it.copy(lastRound = it.round) } }) { Text(stringResource(R.string.no_limit)) }
            } else {
                Stepper(limit, last, { by -> change { it.copy(lastRound = (limit + by).takeIf { value -> value > 0 }) } }, min = 0, max = 99)
            }
        }
        Text(stringResource(R.string.round_correct_note), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Button(onClick = onClose) { Text(stringResource(R.string.done)) }
    }
}

/** What is special about the Introduction Scenario and the Battlefield modes. */
@Composable
private fun KindCard(session: GameSession) {
    val game = gameContent(session)
    val navigator = LocalNavigator.current
    when (game.kind) {
        GameKind.TUTORIAL -> Panel(color = MaterialTheme.colorScheme.primaryContainer) {
            Text(stringResource(R.string.round_tutorial), style = MaterialTheme.typography.bodyLarge)
            Button(onClick = { navigator.open(Route.Tutorial) }) { Text(stringResource(if (session.round == 1) R.string.round_tutorial_open else R.string.tutorial_deviations)) }
        }
        GameKind.SKIRMISH -> Panel(color = MaterialTheme.colorScheme.primaryContainer) {
            Text(stringResource(R.string.round_skirmish), style = MaterialTheme.typography.bodyLarge)
            Button(onClick = { navigator.open(Route.Combat) }) { Text(stringResource(R.string.combat_start)) }
        }
        GameKind.ADVENTURE -> if (session.isLastRound) Button(onClick = { navigator.open(Route.Combat) }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.combat_final)) }
        GameKind.STANDARD -> Unit
    }
}

// ------------------------------------------------------------------------------------------------ start of the round

@Composable
private fun StartOfRound(session: GameSession, change: Change) {
    val game = gameContent(session)
    if (game.kind == GameKind.SKIRMISH) return
    val tasks = game.guide.tasks(session)
    val navigator = LocalNavigator.current
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        SectionTitle(stringResource(R.string.round_start)) {
            TextButton(onClick = { navigator.open(Route.Article("rules/rounds/start-of-round")) }) { Text(stringResource(R.string.why)) }
        }
        if (tasks.isEmpty()) Text(stringResource(R.string.round_first), style = MaterialTheme.typography.bodyLarge)
        for (task in tasks) TaskRow(task, session, game, change)
        Figures(tasks.mapNotNull { it.kind.figures }, Modifier.padding(top = 4.dp), hint = true)
        game.guide.nextEvent(session.round)?.let {
            Text(stringResource(R.string.round_next_event, it), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
        }
    }
}

private val RoundTaskKind.icon: String
    get() = when (this) {
        RoundTaskKind.TRACKER -> "clock"
        RoundTaskKind.REFRESH -> "loop"
        RoundTaskKind.INCOME -> "gold"
        RoundTaskKind.ASTROLOGERS -> "star"
        RoundTaskKind.RAISE_INCOME -> "plus"
        RoundTaskKind.EVENT -> "campaign"
        RoundTaskKind.ADVENTURE_CARDS -> "cards"
        RoundTaskKind.LAST_PURCHASES -> "trade"
    }

/** The place in figures.json with the pictures of the books for this task. */
private val RoundTaskKind.figures: String?
    get() = when (this) {
        RoundTaskKind.TRACKER -> "play/round-end"
        RoundTaskKind.REFRESH -> "play/round-start"
        RoundTaskKind.INCOME -> "play/round-resource"
        RoundTaskKind.ASTROLOGERS -> "play/round-astrologers"
        else -> null
    }

@Composable
private fun TaskRow(task: RoundTask, session: GameSession, game: GameContent, change: Change) {
    val done = task.id in session.roundTasks
    val names = session.turnOrder().map { session.players[it].name }
    val label = when (task.kind) {
        RoundTaskKind.TRACKER -> stringResource(R.string.task_tracker, session.round)
        RoundTaskKind.REFRESH -> stringResource(R.string.task_refresh)
        RoundTaskKind.INCOME -> stringResource(R.string.task_income)
        RoundTaskKind.ASTROLOGERS -> stringResource(R.string.task_astrologers)
        RoundTaskKind.RAISE_INCOME -> stringResource(R.string.task_raise_income)
        RoundTaskKind.ADVENTURE_CARDS -> stringResource(R.string.task_adventure_cards, names.first(), names.last())
        RoundTaskKind.LAST_PURCHASES -> stringResource(R.string.task_last_purchases)
        RoundTaskKind.EVENT -> task.event?.let { text(it.time) }.orEmpty()
    }
    Row(Modifier.fillMaxWidth()) {
        Checkbox(done, { change { it.toggledTask(task.id) } }, Modifier.semantics { contentDescription = label })
        GuideIcon(task.kind.icon, Modifier.padding(top = 12.dp, end = 10.dp), size = 22.dp, tint = if (done) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.primary)
        Column(Modifier.weight(1f).padding(top = 12.dp, bottom = 4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            val color = if (done) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.onSurface
            if (task.kind == RoundTaskKind.EVENT) {
                Text(label, style = MaterialTheme.typography.labelLarge, color = if (done) color else MaterialTheme.colorScheme.primary)
                task.event?.let { event -> CitedText(text(event.t), listOfNotNull(game.head?.let { Cite(it.book, it.firstPage, it.lastPage) }), style = MaterialTheme.typography.bodyLarge.copy(color = color)) }
            } else {
                Text(label, style = MaterialTheme.typography.bodyLarge, color = color)
            }
            if (task.kind == RoundTaskKind.INCOME) IncomeForAll(session, change)
        }
    }
}

@Composable
private fun IncomeForAll(session: GameSession, change: Change) {
    for (player in session.players) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(player.name, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            PurseLine(player.income)
            if (player.incomeTaken) GuideIcon("check", label = stringResource(R.string.income_taken), tint = LocalGameColors.current.good, size = 18.dp)
        }
    }
    if (session.players.any { !it.incomeTaken }) {
        OutlinedButton(onClick = {
            change { game -> game.incomeForAll().copy(roundTasks = game.roundTasks + RoundTaskKind.INCOME.name.lowercase()) }
        }) { Text(stringResource(R.string.income_for_all)) }
    }
}

// ------------------------------------------------------------------------------------------------ who plays

private const val AI_TASK = "ai"

@Composable
private fun TurnOrder(session: GameSession, change: Change, onPlayer: (Int) -> Unit) {
    val game = gameContent(session)
    val guide = LocalGuide.current
    val order = session.turnOrder()
    val upNext = order.firstOrNull { !session.players[it].turnDone }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        SectionTitle(stringResource(if (game.kind == GameKind.SKIRMISH) R.string.form_players else R.string.turn_order))
        order.forEachIndexed { position, index ->
            val player = session.players[index]
            NavRow(
                title = player.name,
                onClick = { onPlayer(index) },
                subtitle = listOf(heroLine(player.faction, player.heroId), stringResource(R.string.level_short, player.level)).filter { it.isNotEmpty() }.joinToString(" · "),
                leading = { Place(position + 1, player) },
                trailing = {
                    when {
                        player.turnDone -> GuideIcon("check", label = stringResource(R.string.turn_done), tint = LocalGameColors.current.good)
                        index == upNext && game.kind != GameKind.SKIRMISH ->
                            Tag(stringResource(R.string.turn_now), color = MaterialTheme.colorScheme.primaryContainer, onColor = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                },
            )
        }
        if (session.players.groupBy { it.team }.let { teams -> teams.size == 2 && teams.values.any { it.size > 1 } }) {
            Text(stringResource(R.string.turn_teams), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        val ai = game.scenario?.ai
        if (ai != null) {
            Expandable(stringResource(R.string.ai_enemy), subtitle = stringResource(R.string.ai_after_you), icon = "machine", key = "ai") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val label = stringResource(R.string.ai_done)
                    Checkbox(AI_TASK in session.roundTasks, { change { it.toggledTask(AI_TASK) } }, Modifier.semantics { contentDescription = label })
                    Text(label, style = MaterialTheme.typography.bodyLarge)
                }
                guide.content.article("rules/solo/ai-movement")?.let { article ->
                    BlockList(article.blocks.filter { it.k == BlockKind.STEP || it.k == BlockKind.SUMMARY })
                    LinkRow(Link(Link.ARTICLE, article.id))
                }
                LinkRow(Link(Link.ARTICLE, "rules/solo/ai-combat"))
                Text(stringResource(R.string.scenario_ai), style = MaterialTheme.typography.titleSmall)
                Text(text(ai), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

/** The place in the order of turns, with the card of the Hero where the line has room for it. */
@Composable
private fun Place(number: Int, player: PlayerState) {
    val hero = player.heroId?.let(LocalGuide.current.content::hero)
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        NumberBadge(number)
        if (hero != null && lineWidth() >= SHORT_LINE) Thumb(hero.pics.shownAs(hero.name), "helmet", width = 60.dp, height = 44.dp) { }
    }
}

// ------------------------------------------------------------------------------------------------ scenario, countdowns, notes

@Composable
private fun WaitingEvents(session: GameSession, change: Change) {
    val waiting = gameContent(session).guide.waiting
    if (waiting.isEmpty()) return
    Expandable(
        stringResource(R.string.events_waiting),
        subtitle = stringResource(R.string.steps_done_short, waiting.count { it.index in session.eventsDone }, waiting.size),
        icon = "clock",
        key = "waiting",
    ) {
        for ((index, event) in waiting) {
            if (event.spoiler) Spoiler(text(event.time), "waiting/$index") { WaitingEvent(index, event, session, change) } else WaitingEvent(index, event, session, change)
        }
    }
}

@Composable
private fun WaitingEvent(index: Int, event: ScenarioEvent, session: GameSession, change: Change) {
    val time = text(event.time)
    Row(Modifier.fillMaxWidth()) {
        Checkbox(index in session.eventsDone, { change { it.toggledEvent(index) } }, Modifier.semantics { contentDescription = time })
        Column(Modifier.weight(1f).padding(top = 12.dp)) {
            Text(time, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Text(text(event.t), style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
private fun Countdowns(session: GameSession, change: Change) {
    var adding by rememberSaveable { mutableStateOf(false) }
    Expandable(
        stringResource(R.string.countdowns),
        subtitle = session.countdowns.joinToString(", ") { "${it.label}: ${it.roundsLeft}" }.ifEmpty { stringResource(R.string.countdowns_about) },
        icon = "clock",
        key = "countdowns",
    ) {
        for (countdown in session.countdowns) CountdownRow(countdown, change)
        OutlinedButton(onClick = { adding = true }) { Text(stringResource(R.string.countdown_add)) }
        LinkRow(Link(Link.RULING, "R-27"))
    }
    if (adding) CountdownSheet(change) { adding = false }
}

@Composable
private fun CountdownRow(countdown: Countdown, change: Change) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Column(Modifier.weight(1f)) {
            Text(countdown.label, style = MaterialTheme.typography.bodyLarge)
            if (countdown.roundsLeft == 0) Tag(stringResource(R.string.countdown_over), color = MaterialTheme.colorScheme.errorContainer, onColor = MaterialTheme.colorScheme.onErrorContainer)
            TextButton(onClick = { change { it.withoutCountdown(countdown.id) } }) { Text(stringResource(R.string.delete)) }
        }
        Stepper(countdown.roundsLeft, countdown.label, { by -> change { it.changedCountdown(countdown.id, by) } }, max = 99)
    }
}

@Composable
private fun CountdownSheet(change: Change, onClose: () -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    var rounds by rememberSaveable { mutableIntStateOf(1) }
    val fallback = stringResource(R.string.countdown_name)
    GuideSheet(stringResource(R.string.countdown_add), onClose) {
        OutlinedTextField(name, { name = it }, Modifier.fillMaxWidth(), label = { Text(stringResource(R.string.countdown_label)) }, singleLine = true)
        val label = stringResource(R.string.countdown_rounds)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
            Stepper(rounds, label, { rounds += it }, min = 1, max = 99)
        }
        Button(onClick = {
            change { it.withCountdown(name.trim().ifEmpty { fallback }, rounds) }
            onClose()
        }) { Text(stringResource(R.string.save)) }
    }
}

/** Sends the state of the game to another app as plain text. */
@Composable
private fun ShareGame(session: GameSession) {
    val guide = LocalGuide.current
    val context = LocalContext.current
    NavRow(
        stringResource(R.string.game_share),
        onClick = { shareText(context, GameSummary(guide.content, guide.lang).of(session)) },
        subtitle = stringResource(R.string.game_share_about),
        icon = "share",
    )
}

@Composable
private fun Notes(session: GameSession, change: Change) {
    var editing by rememberSaveable { mutableStateOf(false) }
    NavRow(
        stringResource(R.string.game_notes),
        onClick = { editing = true },
        subtitle = session.notes.ifBlank { stringResource(R.string.notes_empty) },
        icon = "note",
        muted = session.notes.isBlank(),
    )
    if (editing) {
        var value by rememberSaveable { mutableStateOf(session.notes) }
        GuideSheet(stringResource(R.string.game_notes), { editing = false }) {
            OutlinedTextField(value, { value = it }, Modifier.fillMaxWidth(), minLines = 5)
            Button(onClick = {
                change { it.copy(notes = value.trim()) }
                editing = false
            }) { Text(stringResource(R.string.save)) }
        }
    }
}

@Composable
private fun GameLinks(session: GameSession) {
    val navigator = LocalNavigator.current
    val game = gameContent(session)
    Column {
        if (game.scenario != null) NavRow(stringResource(R.string.scenario_page), { navigator.open(Route.Scenario(game.scenario.id)) }, subtitle = game.head?.title, icon = "map")
        NavRow(stringResource(R.string.setup), { navigator.open(Route.Setup) }, subtitle = stringResource(R.string.setup_reopen), icon = "setup")
        if (game.head?.kind == "tournament-scenario") NavRow(stringResource(R.string.score), { navigator.open(Route.Score) }, icon = "score")
    }
}

// ------------------------------------------------------------------------------------------------ end of the round

@Composable
private fun NextRound(session: GameSession, change: Change) {
    val game = gameContent(session)
    var asking by rememberSaveable { mutableStateOf(false) }
    var ending by rememberSaveable { mutableStateOf(false) }
    val next = { change { it.nextRound() } }
    val open = session.openTurns
    Column(Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        when {
            game.kind == GameKind.SKIRMISH -> Button(onClick = { ending = true }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.game_over)) }
            session.isLastRound -> {
                Button(onClick = { ending = true }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.game_over)) }
                TextButton(onClick = next, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.round_next_anyway)) }
            }
            else -> {
                Button(onClick = { if (open.isEmpty()) next() else asking = true }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.round_next, session.round + 1)) }
                TextButton(onClick = { ending = true }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.game_over)) }
            }
        }
    }
    if (asking) {
        AskDialog(
            title = stringResource(R.string.round_next_title),
            text = pluralStringResource(R.plurals.turns_open, open.size, open.joinToString(", ") { it.name }),
            confirm = stringResource(R.string.round_next, session.round + 1),
            onConfirm = next,
            onClose = { asking = false },
        )
    }
    if (ending) FinishSheet(session, game) { ending = false }
}
