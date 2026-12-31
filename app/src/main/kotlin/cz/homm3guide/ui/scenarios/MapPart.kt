// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.scenarios

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import cz.homm3guide.R
import cz.homm3guide.content.Cite
import cz.homm3guide.content.MarkKind
import cz.homm3guide.content.ScenarioMap
import cz.homm3guide.content.TileNeed
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.components.Bullet
import cz.homm3guide.ui.components.ChoiceChips
import cz.homm3guide.ui.components.CitedText
import cz.homm3guide.ui.components.Expandable
import cz.homm3guide.ui.components.SHORT_LINE
import cz.homm3guide.ui.components.lineWidth
import cz.homm3guide.ui.drawings.Drawing
import cz.homm3guide.ui.drawings.MapSketch
import cz.homm3guide.ui.drawings.MarkSign
import cz.homm3guide.ui.drawings.TileSign
import cz.homm3guide.ui.drawings.ZoneSign
import cz.homm3guide.ui.drawings.mapId
import cz.homm3guide.ui.drawings.ratio
import cz.homm3guide.ui.drawings.tileKind
import cz.homm3guide.ui.drawings.zoneSigns
import cz.homm3guide.ui.pictures.PictureRow
import cz.homm3guide.ui.pictures.Shown
import cz.homm3guide.ui.pictures.fit
import cz.homm3guide.ui.text

/** "2 players" or "2/3 players" for the numbers of players that a map is for. */
@Composable
private fun mapPlayers(map: ScenarioMap): String = map.players.joinToString("/").let { numbers ->
    pluralStringResource(R.plurals.players, map.players.last(), map.players.last()).replaceFirst("${map.players.last()}", numbers)
}

/**
 * The map of a scenario: our drawing, the key to it, the notes, the drawing of the book and the layout in words. With [players] only the
 * map for this number is shown, otherwise one can choose. Nothing is shown for a scenario without a printed map. With [hint] it tells how to
 * get the drawing of the book.
 */
@Composable
fun ScenarioMaps(scenario: String, title: String, modifier: Modifier = Modifier, players: Int? = null, hint: Boolean = true) {
    val maps = LocalGuide.current.content.maps[scenario].orEmpty()
    if (maps.isEmpty()) return
    val fixed = players?.let { number -> maps.indexOfFirst { number in it.players } } ?: -1
    var chosen by rememberSaveable(scenario, players) { mutableIntStateOf(maxOf(0, fixed)) }
    val map = maps[chosen]
    val name = mapPlayers(map)
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (players != null && fixed < 0) Text(stringResource(R.string.map_none_for_players), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (maps.size > 1 && fixed < 0) ChoiceChips(maps.indices.toList(), chosen, label = { mapPlayers(maps[it]) }, onSelect = { chosen = it ?: chosen })
        val official = Shown(map.pic, stringResource(R.string.map_official, map.page))
        Drawing(Shown(mapId(scenario, chosen), "$title: $name"), description(map, name), more = listOf(official))
        Key(map)
        map.note?.let { Text(text(it), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        PictureRow(listOf(official), height = 120.dp, icon = "map", showTitles = true, hint = hint)
        Layout(scenario)
    }
}

/** The shape of the map at the end of a line in a list, where there is room for it. Nothing for a scenario without a printed map. */
@Composable
fun MapPreview(scenario: String) {
    val map = LocalGuide.current.content.maps[scenario]?.firstOrNull() ?: return
    if (lineWidth() < SHORT_LINE) return
    Box(Modifier.size(PREVIEW), contentAlignment = Alignment.Center) { MapSketch(map, Modifier.size(fit(map.ratio, PREVIEW.width, PREVIEW.height))) }
}

private val PREVIEW = DpSize(64.dp, 52.dp)

/** Where every tile lies, in words. The drawings refer to it, for everybody who cannot see them. */
@Composable
private fun Layout(scenario: String) {
    val content = LocalGuide.current.content
    val words = content.scenario(scenario)?.let { found -> found.layout?.let { text(it) to found.layoutPage?.let { page -> Cite(found.book, page) } } }
    val tiles = if (scenario == content.tutorial.id) content.tutorial.tiles else emptyList()
    if (words == null && tiles.isEmpty()) return
    Expandable(stringResource(R.string.scenario_layout), icon = "tiles", key = "layout/$scenario") {
        words?.let { (layout, page) -> CitedText(layout, listOfNotNull(page)) }
        for (tile in tiles) Bullet("${tile.id}: ${text(tile.t)}")
    }
}

/** How many tiles of each kind lie on the map, in the order of their numbers. */
private fun counts(map: ScenarioMap): List<Pair<String, Int>> = map.tiles.groupingBy { it.back }.eachCount().toList().sortedWith(compareBy({ ORDER.indexOf(it.first.substringBefore('/')) }, { it.first }))

private val ORDER = listOf("I", "II-III", "IV-V", "VI-VII")

@Composable
private fun kindName(back: String, count: Int): String = stringResource(R.string.map_tiles_of, count, text(tileKind(LocalGuide.current.content, back)), back.substringBefore('/'))

@Composable
private fun description(map: ScenarioMap, players: String): String =
    stringResource(R.string.map_description, players, counts(map).map { (back, count) -> kindName(back, count) }.joinToString(", "))

@Composable
fun markName(kind: MarkKind): String = stringResource(
    when (kind) {
        MarkKind.HERO -> R.string.mark_hero
        MarkKind.BLOCKED -> R.string.mark_blocked
        MarkKind.GATE -> R.string.mark_gate
        MarkKind.WHIRLPOOL -> R.string.mark_whirlpool
        MarkKind.MONOLITH_ONE -> R.string.mark_monolith_one
        MarkKind.MONOLITH_TWO -> R.string.mark_monolith_two
        MarkKind.MONOLITH_ENTRY -> R.string.mark_monolith_entry
        MarkKind.MONOLITH_EXIT -> R.string.mark_monolith_exit
    },
)

/** What the colours and signs of the drawing mean. Only what is on this map is explained. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Key(map: ScenarioMap) {
    val signs = zoneSigns(map.zones)
    FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        for ((back, count) in counts(map)) KeyLine(kindName(back, count)) { TileSign(back) }
        map.tiles.firstOrNull { it.up }?.let { tile -> KeyLine(stringResource(R.string.map_face_up)) { TileSign(tile.back, isUp = true) } }
        for ((kind, marks) in map.marks.groupBy { it.kind }) KeyLine(markName(kind)) { MarkSign(kind, label = marks.firstNotNullOfOrNull { it.label }) }
        map.zones.forEachIndexed { index, zone -> KeyLine(text(zone.name)) { ZoneSign(zone, if (map.zones.size > 1) signs[index] else "") } }
    }
}

@Composable
private fun KeyLine(name: String, sign: @Composable () -> Unit) {
    Row(Modifier.semantics(mergeDescendants = true) {}, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        sign()
        Text(name, style = MaterialTheme.typography.bodyMedium)
    }
}

/** The sign for something that a scenario asks for: a tile with its back up, or a token. */
@Composable
fun NeedSign(need: TileNeed, modifier: Modifier = Modifier) {
    val back = need.drawnBack
    when {
        back != null -> TileSign(back, modifier)
        need.variant == "subterranean-gate-token" -> MarkSign(MarkKind.GATE, modifier, size = 32.dp)
        need.variant == "one-way-monolith" -> MarkSign(MarkKind.MONOLITH_ONE, modifier, size = 32.dp)
        need.variant == "two-way-monolith" -> MarkSign(MarkKind.MONOLITH_TWO, modifier, size = 32.dp)
    }
}
