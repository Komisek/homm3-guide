// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.rules

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.homm3guide.R
import cz.homm3guide.content.Building
import cz.homm3guide.content.Link
import cz.homm3guide.content.Town
import cz.homm3guide.content.UnitKind
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.components.Banner
import cz.homm3guide.ui.components.CiteChips
import cz.homm3guide.ui.components.CitedText
import cz.homm3guide.ui.components.CostLine
import cz.homm3guide.ui.components.GuideIcon
import cz.homm3guide.ui.components.Missing
import cz.homm3guide.ui.components.NavRow
import cz.homm3guide.ui.components.NumberBadge
import cz.homm3guide.ui.components.Panel
import cz.homm3guide.ui.components.ProductTags
import cz.homm3guide.ui.components.Screen
import cz.homm3guide.ui.components.SectionTitle
import cz.homm3guide.ui.components.TagRow
import cz.homm3guide.ui.components.relatedLinks
import cz.homm3guide.ui.drawings.Drawing
import cz.homm3guide.ui.drawings.buildingNames
import cz.homm3guide.ui.drawings.buildingSign
import cz.homm3guide.ui.nav.LocalNavigator
import cz.homm3guide.ui.nav.Route
import cz.homm3guide.ui.pictures.PictureHint
import cz.homm3guide.ui.pictures.Shown
import cz.homm3guide.ui.pictures.Thumb
import cz.homm3guide.ui.pictures.shownAs

@Composable
fun TownList() {
    val guide = LocalGuide.current
    val navigator = LocalNavigator.current
    Screen(title = stringResource(R.string.towns), spacing = 2) {
        item("hint") { PictureHint(guide.content.towns.filter { guide.filter.fits(it.product) }.mapNotNull { it.pics.firstOrNull() }) }
        items(guide.content.towns, key = { it.faction }) { town ->
            val owned = guide.filter.fits(town.product)
            NavRow(
                title = town[guide.lang],
                onClick = { navigator.open(Route.Town(town.faction)) },
                subtitle = listOfNotNull(
                    town[guide.lang.other].takeIf { it != town[guide.lang] },
                    pluralStringResource(R.plurals.buildings, town.buildings.size, town.buildings.size),
                    stringResource(R.string.not_owned).takeIf { !owned },
                ).joinToString(" · "),
                leading = { Thumb(town.pics.shownAs(town[guide.lang]), "town", width = 72.dp, height = 52.dp, muted = !owned) },
                muted = !owned,
            )
        }
    }
}

/** A faction: the seven building tiles with their prices, its Heroes, units and map tiles. */
@Composable
fun TownScreen(faction: String) {
    val guide = LocalGuide.current
    val navigator = LocalNavigator.current
    val town = guide.content.town(faction) ?: return Missing()
    Screen(title = town[guide.lang], spacing = 6) {
        item("tags") { TagRow { ProductTags(listOf(town.product)) } }
        item("board") { Board(town) }
        item("buildings") {
            SectionTitle(stringResource(R.string.town_buildings))
            Panel {
                town.buildings.forEachIndexed { index, building ->
                    if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    BuildingRow(building)
                }
            }
        }
        if (town.buildings.any { it.uncertain.isNotEmpty() }) item("uncertain") { Banner(stringResource(R.string.uncertain_values)) }
        item("effects") { Banner(stringResource(R.string.town_effects)) }
        item("income") {
            SectionTitle(stringResource(R.string.town_income))
            CitedText(stringResource(R.string.town_income_scale), town.cites)
        }
        item("heroes") { SectionTitle(stringResource(R.string.heroes)) }
        items(guide.content.heroes.filter { it.faction == faction }, key = { it.id }) { HeroRow(it) }
        item("units") { SectionTitle(stringResource(R.string.units)) }
        items(guide.content.units.filter { it.kind == UnitKind.FACTION && it.faction == faction }, key = { it.id }) { UnitRow(it) }
        val tiles = guide.content.tiles.filter { it.group == faction }
        if (tiles.isNotEmpty()) {
            item("tiles") {
                SectionTitle(stringResource(R.string.map_tiles))
                NavRow(tiles.joinToString(", ") { it.id }, onClick = { navigator.open(Route.Tiles(tiles.first().id)) }, leading = { Thumb(tiles.first().pics.shownAs(tiles.first().id), "tiles") })
            }
        }
        item("cites") {
            SectionTitle(stringResource(R.string.sources_of_text))
            CiteChips(town.cites)
        }
        relatedLinks(listOf(Link(Link.ARTICLE, "rules/town/build"), Link(Link.ARTICLE, "rules/setup/faction-kit")))
    }
}

/** The Town Board, or our sketch of it: the places of the seven Building tiles, the income tracks and the tokens. */
@Composable
private fun Board(town: Town) {
    val id = "town/${town.faction}/-/-"
    val name = stringResource(R.string.drawing_town_of, town[LocalGuide.current.lang])
    val sides = listOf(R.string.town_board_front, R.string.town_board_reverse)
    val official = town.pics.zip(sides).map { (pic, title) -> Shown(pic, stringResource(title)) }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Drawing(Shown(id, name), name, more = official)
        PictureHint(town.pics + town.buildings.flatMap { it.pics })
    }
}

/** A Building tile with the number of its place from the left, both sides if it holds two buildings, and what the sign on it means. */
@Composable
private fun BuildingRow(building: Building) {
    val kinds = buildingNames(building, reversed = false)
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        building.slot?.let { NumberBadge(it) }
        val single = stringResource(R.string.town_tile_reverse, kinds.first())
        val sides = building.pics.zip(listOf(building.name, single)).take(if (building.double) 2 else 1).map { (pic, title) -> Shown(pic, title) }
        for (side in sides) Thumb(side, buildingSign(building.kind), width = 34.dp, height = 72.dp) { }
        Column(Modifier.weight(1f)) {
            Text(building.name, style = MaterialTheme.typography.bodyLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                GuideIcon(buildingSign(building.kind), size = 16.dp, tint = MaterialTheme.colorScheme.primary)
                val words = when {
                    building.double -> stringResource(R.string.town_tile_double, kinds.joinToString(" + "))
                    building.kind == "faction" -> stringResource(R.string.town_tile_faction)
                    else -> kinds.single()
                }
                Text(words, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            CostLine(building.cost)
        }
    }
}
