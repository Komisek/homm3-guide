// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.rules

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import cz.homm3guide.R
import cz.homm3guide.content.Link
import cz.homm3guide.content.MapTile
import cz.homm3guide.ui.GuideState
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.WithTextSize
import cz.homm3guide.ui.components.CiteChips
import cz.homm3guide.ui.components.Fact
import cz.homm3guide.ui.components.Panel
import cz.homm3guide.ui.components.ProductTags
import cz.homm3guide.ui.components.Screen
import cz.homm3guide.ui.components.SectionTitle
import cz.homm3guide.ui.components.TagRow
import cz.homm3guide.ui.components.relatedLinks
import cz.homm3guide.ui.text

/** All tile codes by the number on the back, then by the set they belong to. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TilesScreen(id: String?) {
    val guide = LocalGuide.current
    var open by rememberSaveable { mutableStateOf(id) }
    val backs = guide.content.tiles.groupBy { it.back }
    Screen(title = stringResource(R.string.map_tiles)) {
        for ((back, tiles) in backs) {
            item("back/$back") { SectionTitle(backName(back)) }
            items(tiles.groupBy { it.group }.toList(), key = { "$back/${it.first}" }) { (group, codes) ->
                Panel {
                    Text(group?.let { groupTitle(guide, it) } ?: stringResource(R.string.tile_no_group), style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (tile in codes) FilterChip(selected = tile.id == open, onClick = { open = tile.id }, label = { Text(tile.id) })
                    }
                    if (!guide.filter.fits(codes.first().product)) TagRow { ProductTags(listOf(codes.first().product)) }
                }
            }
        }
        relatedLinks(listOf(Link(Link.ARTICLE, "rules/map/tiles"), Link(Link.ARTICLE, "rules/map/discover-place")))
    }
    open?.let(guide.content::tile)?.let { tile -> TileSheet(tile) { open = null } }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TileSheet(tile: MapTile, onClose: () -> Unit) {
    val guide = LocalGuide.current
    ModalBottomSheet(onDismissRequest = onClose) {
        WithTextSize {
            Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(start = 24.dp, end = 24.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(stringResource(R.string.tile_title, tile.id), style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
                Fact(stringResource(R.string.tile_back), backName(tile.back))
                tile.group?.let { Fact(stringResource(R.string.tile_set), groupTitle(guide, it)) }
                tile.element?.let { Fact(stringResource(R.string.tile_element), elementName(it)) }
                TagRow { ProductTags(listOf(tile.product)) }
                tile.note?.let { Text(text(it), style = MaterialTheme.typography.bodyMedium) }
                CiteChips(tile.cites)
            }
        }
    }
}

private fun groupTitle(guide: GuideState, group: String): String = if (guide.content.town(group) != null) guide.faction(group).orEmpty() else group

@Composable
fun backName(back: String): String = when (back) {
    "I" -> stringResource(R.string.back_starting)
    "II-III" -> stringResource(R.string.back_far)
    "IV-V" -> stringResource(R.string.back_near)
    "VI-VII" -> stringResource(R.string.back_center)
    "subterranean" -> stringResource(R.string.back_subterranean)
    "sea" -> stringResource(R.string.back_sea)
    else -> back
}

@Composable
private fun elementName(id: String): String = when (id) {
    "fire" -> stringResource(R.string.element_fire)
    "water" -> stringResource(R.string.element_water)
    "air" -> stringResource(R.string.element_air)
    "earth" -> stringResource(R.string.element_earth)
    else -> id
}
