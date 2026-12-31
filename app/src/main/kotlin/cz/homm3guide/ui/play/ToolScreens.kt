// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.play

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cz.homm3guide.R
import cz.homm3guide.content.BlockKind
import cz.homm3guide.content.Link
import cz.homm3guide.engine.Difficulty
import cz.homm3guide.engine.Experience
import cz.homm3guide.engine.Resource
import cz.homm3guide.engine.RuleTables
import cz.homm3guide.engine.ScoreTable
import cz.homm3guide.engine.Stage
import cz.homm3guide.ui.LocalApp
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.components.BlockList
import cz.homm3guide.ui.components.Bullet
import cz.homm3guide.ui.components.ChoiceChips
import cz.homm3guide.ui.components.GuideIcon
import cz.homm3guide.ui.components.LinkRow
import cz.homm3guide.ui.components.Panel
import cz.homm3guide.ui.components.RulingCard
import cz.homm3guide.ui.components.Screen
import cz.homm3guide.ui.components.SectionTitle
import cz.homm3guide.ui.components.Stepper
import cz.homm3guide.ui.components.TableView
import cz.homm3guide.ui.text

/** Which guards a field has, and what a victory over them is worth. */
@Composable
fun GuardsScreen() {
    val guide = LocalGuide.current
    val session = runningGame()
    var level by rememberSaveable { mutableIntStateOf(1) }
    var chosen by rememberSaveable { mutableStateOf<Difficulty?>(null) }
    val difficulty = chosen ?: session?.config?.difficulty ?: guide.settings.difficulty ?: Difficulty.NORMAL
    Screen(title = stringResource(R.string.guards)) {
        item("choice") {
            Column {
                SectionTitle(stringResource(R.string.field_number))
                FieldNumbers(level) { level = it }
                SectionTitle(stringResource(R.string.form_difficulty))
                DifficultyChips(difficulty) { chosen = it }
            }
        }
        item("guards") { GuardsPanel(level, difficulty) }
        item("worth") {
            Panel {
                Text(stringResource(R.string.guards_worth), style = MaterialTheme.typography.titleSmall)
                if (level > 1) Bullet(stringResource(R.string.guards_worth_two, level))
                Bullet(stringResource(R.string.guards_worth_one, level))
                if (level < Experience.MAX_LEVEL) Bullet(stringResource(R.string.guards_worth_none, level + 1))
            }
        }
        item("table") { guide.content.table("field-difficulty")?.let { TableView(it, highlight = level - 1) } }
        item("links") {
            Column { for (id in listOf("rules/combat/neutral-setup", "rules/combat/quick-combat", "rules/heroes/experience")) LinkRow(Link(Link.ARTICLE, id)) }
        }
    }
}

/** What a trade costs. With a running game it can be booked right away. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TradeScreen() {
    val app = LocalApp.current
    val content = LocalGuide.current.content
    val session = runningGame()?.takeIf { it.stage == Stage.PLAYING }
    val tables = remember(content) { RuleTables(content.engine) }
    var seat by rememberSaveable { mutableIntStateOf(session?.active ?: 0) }
    var sell by rememberSaveable { mutableStateOf(Resource.GOLD) }
    var buy by rememberSaveable { mutableStateOf(Resource.VALUABLES) }
    var times by rememberSaveable(sell, buy) { mutableIntStateOf(1) }
    val player = session?.players?.getOrNull(seat)
    Screen(title = stringResource(R.string.trade), actions = { if (session != null) UndoButton() }) {
        if (session != null && player != null) {
            item("player") {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (session.players.size > 1) ChoiceChips(session.players.indices.toList(), seat, { session.players[it].name }, { if (it != null) seat = it })
                    PurseLine(player.pool)
                }
            }
        }
        item("choice") {
            Column {
                SectionTitle(stringResource(R.string.trade_give))
                ChoiceChips(Resource.entries, sell, { resourceName(it) }, { choice ->
                    if (choice != null) {
                        if (choice == buy) buy = sell
                        sell = choice
                    }
                })
                SectionTitle(stringResource(R.string.trade_get))
                ChoiceChips(Resource.entries, buy, { resourceName(it) }, { if (it != null) buy = it }, enabled = { it != sell })
            }
        }
        item("rate") {
            val rate = tables.rate(sell, buy)
            if (rate != null) {
                Panel(color = MaterialTheme.colorScheme.primaryContainer) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Amount(sell, rate.give * times)
                        // Not the icon with two arrows: the way back has another rate.
                        Text("→", style = MaterialTheme.typography.headlineSmall)
                        Amount(buy, rate.get * times)
                    }
                    val label = stringResource(R.string.trade_times)
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                        Stepper(times, label, { times += it }, min = 1, max = 99)
                    }
                    if (player != null) {
                        val possible = tables.tradesPossible(sell, buy, player.pool[sell])
                        Button(
                            enabled = times <= possible,
                            onClick = {
                                app.sessions.change { game -> game.player(seat) { it.copy(pool = tables.trade(it.pool, sell, buy, times)) } }
                                times = 1
                            },
                        ) { Text(stringResource(R.string.trade_do, player.name)) }
                        if (times > possible) Text(pluralStringResource(R.plurals.trade_possible, possible, possible), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
        item("rules") {
            val article = content.article("rules/resources/trade")
            if (article != null) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionTitle(text(article.title))
                    BlockList(article.blocks.filter { it.k != BlockKind.TABLE })
                    LinkRow(Link(Link.ARTICLE, article.id))
                }
            }
        }
        item("table") { content.table("trade")?.let { TableView(it) } }
    }
}

@Composable
private fun Amount(resource: Resource, count: Int) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        GuideIcon(resourceIcon(resource), size = 26.dp)
        Text("$count", style = MaterialTheme.typography.headlineSmall)
        Text(resourceName(resource), style = MaterialTheme.typography.bodyMedium)
    }
}

/** Counts Victory Points by the printed table, for a Tournament or for any game that wants a winner on points. */
@Composable
fun ScoreScreen() {
    val app = LocalApp.current
    val content = LocalGuide.current.content
    val running = runningGame()
    var practice by rememberPractice(stringResource(R.string.form_seat, 1), stringResource(R.string.form_seat, 2))
    val session = running ?: practice
    val change: Change = { transform -> if (running != null) app.sessions.change(transform) else practice = transform(practice) }
    val rows = content.engine.victoryPoints
    val table = remember(content) { ScoreTable(content.engine.victoryPoints) }
    val counts = session.players.indices.map { session.score.getOrElse(it) { emptyMap() } }
    val leaders = table.leaders(counts)
    Screen(
        title = stringResource(R.string.score),
        actions = { if (running != null) UndoButton() },
        header = {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                session.players.forEachIndexed { index, player ->
                    Column(Modifier.weight(1f)) {
                        Text(player.name, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                        Text(
                            "${table.total(counts[index])}",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = if (leaders == listOf(index)) FontWeight.Bold else null,
                            color = if (leaders == listOf(index)) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        },
    ) {
        item("note") { Text(stringResource(R.string.score_note), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        itemsIndexed(rows, key = { index, _ -> "row/$index" }) { row, entry ->
            Panel {
                val worth = pluralStringResource(R.plurals.points, entry.points, entry.points)
                Text(text(entry.text), style = MaterialTheme.typography.titleSmall)
                Text(worth, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                session.players.forEachIndexed { index, player ->
                    val count = counts[index][row] ?: 0
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(player.name, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                        Text("= ${table.points(row, count)}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Stepper(count, "${player.name}, ${text(entry.text)}", { by -> change { it.scored(index, row, by) } }, max = if (entry.once) 1 else 99)
                    }
                }
            }
        }
        if (leaders.size > 1 && counts.any { table.total(it) > 0 }) item("tie") { RulingCard("R-37") }
        item("links") { LinkRow(Link(Link.ARTICLE, "rules/tournament/scoring")) }
    }
}
