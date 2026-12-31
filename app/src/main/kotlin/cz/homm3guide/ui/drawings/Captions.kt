// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.drawings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import cz.homm3guide.R
import cz.homm3guide.content.Building
import cz.homm3guide.content.GameUnit
import cz.homm3guide.content.UnitType
import cz.homm3guide.engine.Space
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.pictures.Shown
import cz.homm3guide.ui.text

private val PLACE_TEXTS = mapOf(
    "combat-board" to R.string.drawing_combat_board, "neutral-decks" to R.string.drawing_neutral_decks, "shared-decks" to R.string.drawing_shared_decks, "decks" to R.string.drawing_shared_decks,
    "round-tracker" to R.string.drawing_round_tracker, "astrologers" to R.string.drawing_astrologers, "map" to R.string.drawing_map, "tokens" to R.string.drawing_tokens,
    "hero-card" to R.string.drawing_hero_card, "town-board" to R.string.drawing_town_board, "buildings" to R.string.drawing_buildings, "deck" to R.string.drawing_deck,
    "specialties" to R.string.drawing_specialties, "resources" to R.string.drawing_resources, "units" to R.string.drawing_units,
    "battlefield-board" to R.string.drawing_battlefield, "obstacles" to R.string.drawing_obstacles, "extra-decks" to R.string.drawing_extra_decks, "dice" to R.string.drawing_dice,
)

/** A drawing with its words below. Screen readers get them once, from the drawing. */
@Composable
fun CaptionedDrawing(id: String, modifier: Modifier = Modifier, maxWidth: Dp = 520.dp) {
    val words = drawingText(id)
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Drawing(Shown(id, words), words, maxWidth = maxWidth)
        Text(words, Modifier.clearAndSetSemantics {}, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** What a drawing shows, in words: the caption below it, and all there is for people who cannot see it. */
@Composable
fun drawingText(id: String): String {
    val content = LocalGuide.current.content
    if (id.startsWith("diagram/")) return DIAGRAMS[id.removePrefix("diagram/")]?.let { stringResource(it.caption) }.orEmpty()
    content.guardPlaces(id)?.let { return guardsText(it) }
    TableKind.of(id)?.let { (kind, spots) ->
        val whole = when (kind) {
            TableKind.TABLE -> R.string.drawing_table
            TableKind.AREA -> R.string.drawing_area
            TableKind.ARENA -> R.string.drawing_arena
        }
        return if (spots.isEmpty()) stringResource(whole) else spots.map { stringResource(PLACE_TEXTS.getValue(it)) }.joinToString(" ")
    }
    trackRound(id)?.let { return stringResource(R.string.drawing_track, it) }
    content.trayPlaces(id)?.let { return if (it.marked.isEmpty()) stringResource(R.string.drawing_tray) else stringResource(R.string.drawing_tray_marked, it.marked.joinToString(", ")) }
    content.levelTrack(id)?.let { track ->
        val level = LEVELS[track.level - 1]
        return if (track.hero == null) stringResource(R.string.drawing_level, level) else stringResource(R.string.drawing_level_of, track.hero.name, level)
    }
    content.townBoard(id)?.let { board ->
        val name = board.town?.let { text(content.factionName(it.faction)) }
        val built = board.built.map { (tile, reversed) -> buildingNames(tile, reversed) }.flatten()
        val income = board.income?.map { it?.toString() ?: "?" }
        return listOfNotNull(
            if (name == null) stringResource(R.string.drawing_town) else stringResource(R.string.drawing_town_of, name),
            if (built.isEmpty()) null else stringResource(R.string.drawing_built, built.joinToString(", ")),
            when {
                income == null -> null
                income.all { it == "?" } -> stringResource(R.string.drawing_income_unknown)
                else -> stringResource(R.string.drawing_income, income[0], income[1], income[2])
            },
        ).joinToString(" ")
    }
    return ""
}

/** The guards row by row, as they are placed. */
@Composable
private fun guardsText(places: Map<Space, GameUnit>): String {
    val rows = listOf(1 to R.string.drawing_guards_front, 0 to R.string.drawing_guards_back).mapNotNull { (row, text) ->
        val units = places.filterKeys { it.row == row }.toSortedMap(compareBy { it.column }).values.map { stringResource(R.string.drawing_guard, it.name, it.initiative ?: 0) }
        if (units.isEmpty()) null else stringResource(text, units.joinToString(", "))
    }
    val isTied = places.values.groupBy { Triple(it.type == UnitType.RANGED, it.initiative, it.tier) }.any { it.value.size > 1 }
    return (listOf(stringResource(R.string.drawing_guards)) + rows + listOfNotNull(if (isTied) stringResource(R.string.drawing_guards_tie) else null)).joinToString(" ")
}

private val LEVELS = listOf("I", "II", "III", "IV", "V", "VI", "VII")

/** What a Building tile stands for. A tile with two buildings shows only the first one on its reverse. */
@Composable
internal fun buildingNames(tile: Building, reversed: Boolean): List<String> {
    val kind = kindName(tile.kind)
    return if (kind == null) listOf(tile.name) else if (tile.double && !reversed) listOf(kind, tile.name) else listOf(kind)
}

/** The building that a sign on the tiles stands for, or null for a building that only one faction has. */
@Composable
internal fun kindName(kind: String): String? = when (kind) {
    "bronze" -> stringResource(R.string.building_bronze)
    "silver" -> stringResource(R.string.building_silver)
    "gold" -> stringResource(R.string.building_gold)
    "citadel" -> stringResource(R.string.building_citadel)
    "city-hall" -> stringResource(R.string.building_city_hall)
    "mage-guild" -> stringResource(R.string.building_mage_guild)
    else -> null
}
