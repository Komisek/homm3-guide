// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.scenarios

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.homm3guide.R
import cz.homm3guide.content.ScenarioHead
import cz.homm3guide.ui.GuideState
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.components.EmptyNote
import cz.homm3guide.ui.components.Expandable
import cz.homm3guide.ui.components.FilterChips
import cz.homm3guide.ui.components.FilterField
import cz.homm3guide.ui.components.GridTile
import cz.homm3guide.ui.components.Screen
import cz.homm3guide.ui.components.SectionTitle
import cz.homm3guide.ui.components.TagRow
import cz.homm3guide.ui.components.TileGrid
import cz.homm3guide.ui.components.containsWords
import cz.homm3guide.ui.nav.LocalNavigator
import cz.homm3guide.ui.nav.Route
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

enum class ScenarioOrder { BOOK, LENGTH, TITLE }

/** Groups of game lengths, by the longest printed number of rounds. */
enum class LengthRange(val rounds: IntRange) { SHORT(1..8), MEDIUM(9..12), LONG(13..99) }

/** Everything the list can be narrowed down by. */
@Serializable
data class ScenarioFilter(
    val text: String = "",
    val players: Int? = null,
    val mode: String? = null,
    val length: LengthRange? = null,
    val faction: String? = null,
    val onlyPlayable: Boolean = false,
    val order: ScenarioOrder = ScenarioOrder.BOOK,
) {
    fun apply(guide: GuideState): List<ScenarioHead> {
        val shown = guide.content.scenarioHeads.filter { head ->
            containsWords(text, head.title, head.campaign?.name) &&
                (players == null || head.players.contains(players)) &&
                (mode == null || head.mode == mode) &&
                (length == null || head.length?.longest?.let { it in length.rounds } == true) &&
                (faction == null || head.campaign?.faction == faction || guide.content.product(head.bookProduct)?.factions?.contains(faction) == true) &&
                (!onlyPlayable || guide.filter.missing(head.products).isEmpty())
        }
        return when (order) {
            ScenarioOrder.BOOK -> shown
            ScenarioOrder.LENGTH -> shown.sortedBy { it.length?.longest ?: Int.MAX_VALUE }
            ScenarioOrder.TITLE -> shown.sortedBy { it.title }
        }
    }

    companion object {
        val Saver: Saver<ScenarioFilter, String> = Saver({ Json.encodeToString(serializer(), it) }, { Json.decodeFromString(serializer(), it) })
    }
}

/** First screen of the tab. */
@Composable
fun ScenarioList() {
    val guide = LocalGuide.current
    val navigator = LocalNavigator.current
    var filter by rememberSaveable(stateSaver = ScenarioFilter.Saver) { mutableStateOf(ScenarioFilter()) }
    val shown = filter.apply(guide)
    Screen(title = stringResource(R.string.tab_scenarios), isTab = true, spacing = 4) {
        item("tiles") {
            TileGrid(
                listOf(
                    GridTile("flag", stringResource(R.string.tutorial)) { navigator.open(Route.Tutorial) },
                    GridTile("campaign", stringResource(R.string.campaigns)) { navigator.open(Route.Campaigns) },
                    GridTile("hex", stringResource(R.string.battlefield)) { navigator.open(Route.Battlefield) },
                    GridTile("trophy", stringResource(R.string.tournament)) { navigator.open(Route.Tournament) },
                ),
                Modifier.padding(bottom = 8.dp),
            )
        }
        item("filter") { Filters(filter) { filter = it } }
        item("count") {
            Text(
                pluralStringResource(R.plurals.scenarios, shown.size, shown.size),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (shown.isEmpty()) item("empty") { EmptyNote(stringResource(R.string.nothing_matches)) }
        if (filter.order == ScenarioOrder.BOOK) {
            for ((book, heads) in shown.groupBy { it.book }) {
                item("book/$book") { SectionTitle(guide.content.document(book)?.title?.get(guide.lang) ?: book) }
                items(heads, key = { it.id }) { ScenarioRow(it) }
            }
        } else {
            items(shown, key = { it.id }) { ScenarioRow(it) }
        }
    }
}

@Composable
private fun Filters(filter: ScenarioFilter, onChange: (ScenarioFilter) -> Unit) {
    val guide = LocalGuide.current
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        FilterField(filter.text, { onChange(filter.copy(text = it)) }, stringResource(R.string.scenario_filter))
        FilterChips((1..4).toList(), filter.players, { pluralStringResource(R.plurals.players, it, it) }, { onChange(filter.copy(players = it)) })
        FilterChips(guide.content.scenarioHeads.map { it.mode }.distinct(), filter.mode, { modeName(it) }, { onChange(filter.copy(mode = it)) })
        Expandable(stringResource(R.string.scenario_more_filters), icon = "tune") {
            if (guide.owned.isNotEmpty()) {
                FilterChip(filter.onlyPlayable, { onChange(filter.copy(onlyPlayable = !filter.onlyPlayable)) }, { Text(stringResource(R.string.scenario_only_playable)) })
            }
            Text(stringResource(R.string.scenario_length), style = MaterialTheme.typography.labelMedium)
            FilterChips(LengthRange.entries, filter.length, { lengthName(it) }, { onChange(filter.copy(length = it)) })
            Text(stringResource(R.string.term_faction), style = MaterialTheme.typography.labelMedium)
            FilterChips(guide.content.factions.map { it.first }, filter.faction, { guide.faction(it).orEmpty() }, { onChange(filter.copy(faction = it)) })
            Text(stringResource(R.string.scenario_order), style = MaterialTheme.typography.labelMedium)
            TagRow {
                for (order in ScenarioOrder.entries) FilterChip(filter.order == order, { onChange(filter.copy(order = order)) }, { Text(orderName(order)) })
            }
        }
    }
}

@Composable
private fun lengthName(range: LengthRange): String = when (range) {
    LengthRange.SHORT -> stringResource(R.string.length_short, range.rounds.last)
    LengthRange.MEDIUM -> pluralStringResource(R.plurals.rounds_range, range.rounds.last, range.rounds.first, range.rounds.last)
    LengthRange.LONG -> stringResource(R.string.length_long, range.rounds.first)
}

@Composable
private fun orderName(order: ScenarioOrder): String = stringResource(
    when (order) {
        ScenarioOrder.BOOK -> R.string.order_book
        ScenarioOrder.LENGTH -> R.string.scenario_length
        ScenarioOrder.TITLE -> R.string.order_title
    },
)
