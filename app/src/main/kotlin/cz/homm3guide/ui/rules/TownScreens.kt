// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.rules

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import cz.homm3guide.content.UnitKind
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.components.Banner
import cz.homm3guide.ui.components.CiteChips
import cz.homm3guide.ui.components.CostLine
import cz.homm3guide.ui.components.Missing
import cz.homm3guide.ui.components.NavRow
import cz.homm3guide.ui.components.NumberBadge
import cz.homm3guide.ui.components.Panel
import cz.homm3guide.ui.components.ProductTags
import cz.homm3guide.ui.components.Screen
import cz.homm3guide.ui.components.SectionTitle
import cz.homm3guide.ui.components.TagRow
import cz.homm3guide.ui.components.relatedLinks
import cz.homm3guide.ui.nav.LocalNavigator
import cz.homm3guide.ui.nav.Route

@Composable
fun TownList() {
    val guide = LocalGuide.current
    val navigator = LocalNavigator.current
    Screen(title = stringResource(R.string.towns), spacing = 2) {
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
                icon = "town",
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
        if (town.income == null) item("income") { Banner(stringResource(R.string.town_income_unknown), title = stringResource(R.string.town_income)) }
        item("heroes") { SectionTitle(stringResource(R.string.heroes)) }
        items(guide.content.heroes.filter { it.faction == faction }, key = { it.id }) { HeroRow(it) }
        item("units") { SectionTitle(stringResource(R.string.units)) }
        items(guide.content.units.filter { it.kind == UnitKind.FACTION && it.faction == faction }, key = { it.id }) { UnitRow(it) }
        val tiles = guide.content.tiles.filter { it.group == faction }
        if (tiles.isNotEmpty()) {
            item("tiles") {
                SectionTitle(stringResource(R.string.map_tiles))
                NavRow(tiles.joinToString(", ") { it.id }, onClick = { navigator.open(Route.Tiles(tiles.first().id)) }, icon = "tiles")
            }
        }
        item("cites") {
            SectionTitle(stringResource(R.string.sources_of_text))
            CiteChips(town.cites)
        }
        relatedLinks(listOf(Link(Link.ARTICLE, "rules/town/build"), Link(Link.ARTICLE, "rules/setup/faction-kit")))
    }
}

@Composable
private fun BuildingRow(building: Building) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        building.slot?.let { NumberBadge(it) }
        Column(Modifier.weight(1f)) {
            Text(building.name, style = MaterialTheme.typography.bodyLarge)
            CostLine(building.cost)
        }
    }
}
