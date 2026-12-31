// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.boxes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import cz.homm3guide.R
import cz.homm3guide.content.BlockKind
import cz.homm3guide.content.Confidence
import cz.homm3guide.content.PackingOrder
import cz.homm3guide.content.StorageBox
import cz.homm3guide.content.StorageFamily
import cz.homm3guide.content.StorageProfile
import cz.homm3guide.content.StorageUnit
import cz.homm3guide.content.Tray
import cz.homm3guide.data.ProfileChoice
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.components.Banner
import cz.homm3guide.ui.components.BlockList
import cz.homm3guide.ui.components.Expandable
import cz.homm3guide.ui.components.GridTile
import cz.homm3guide.ui.components.GuideIcon
import cz.homm3guide.ui.components.IconBadge
import cz.homm3guide.ui.components.Missing
import cz.homm3guide.ui.components.NavRow
import cz.homm3guide.ui.components.NumberedLine
import cz.homm3guide.ui.components.Panel
import cz.homm3guide.ui.components.ProductTags
import cz.homm3guide.ui.components.Screen
import cz.homm3guide.ui.components.SectionTitle
import cz.homm3guide.ui.components.Tag
import cz.homm3guide.ui.components.TagRow
import cz.homm3guide.ui.components.TileGrid
import cz.homm3guide.ui.components.asTitle
import cz.homm3guide.ui.drawings.Drawing
import cz.homm3guide.ui.drawings.drawingText
import cz.homm3guide.ui.drawings.trayId
import cz.homm3guide.ui.nav.LocalNavigator
import cz.homm3guide.ui.nav.Route
import cz.homm3guide.ui.pictures.PictureHint
import cz.homm3guide.ui.pictures.Shown
import cz.homm3guide.ui.pictures.Thumb
import cz.homm3guide.ui.pictures.shownAs
import cz.homm3guide.ui.text

/** First screen of the tab: finding a component, the boxes of the storage profile, the trays. */
@Composable
fun BoxesHome() {
    val guide = LocalGuide.current
    val navigator = LocalNavigator.current
    Screen(title = stringResource(R.string.tab_boxes), isTab = true) {
        item("find") {
            Panel(onClick = { navigator.open(Route.FindComponent) }) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    IconBadge("find")
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.find_component), style = MaterialTheme.typography.titleMedium)
                        Text(stringResource(R.string.find_hint), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        item("boxes") {
            Column {
                SectionTitle(stringResource(R.string.boxes_yours))
                Text(stringResource(R.string.boxes_profile, profileTitle()), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (guide.profile.boxes.isEmpty()) {
            item("none") {
                Banner(stringResource(R.string.boxes_none)) {
                    OutlinedButton(onClick = { navigator.open(Route.Profile) }) { Text(stringResource(R.string.profile_choose)) }
                }
            }
        }
        items(guide.profile.boxes, key = { "box/${it.id}" }) { box -> BoxCard(box) { navigator.open(Route.Box(box.id)) } }
        item("hint") { PictureHint(guide.profile.families.mapNotNull { familyPicture(it.family)?.id } + guide.content.trays.mapNotNull { it.pic }) }
        item("more") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionTitle(stringResource(R.string.boxes_more))
                TileGrid(
                    listOf(
                        GridTile("table", stringResource(R.string.catalogue)) { navigator.open(Route.Catalogue) },
                        GridTile("question", stringResource(R.string.gaps)) { navigator.open(Route.Gaps) },
                        GridTile("check", stringResource(R.string.put_away)) { navigator.open(Route.PutAway) },
                        GridTile("box", stringResource(R.string.profile)) { navigator.open(Route.Profile) },
                    ),
                )
            }
        }
        item("trays") {
            Column {
                SectionTitle(stringResource(R.string.trays))
                Text(stringResource(R.string.trays_note), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        items(guide.content.trays, key = { "tray/${it.id}" }) { tray ->
            val title = trayTitle(tray)
            NavRow(
                title = title,
                onClick = { navigator.open(Route.Tray(tray.id)) },
                subtitle = pluralStringResource(R.plurals.tray_count, tray.cavities.size, tray.cavities.size),
                leading = { Thumb(listOfNotNull(tray.pic).shownAs(title), "tray", width = 72.dp, height = 48.dp) },
            )
        }
    }
}

/** The name of the profile in use. */
@Composable
fun profileTitle(): String {
    val guide = LocalGuide.current
    return if (guide.settings.profile == ProfileChoice.NONE) stringResource(R.string.profile_none) else text(guide.profile.title)
}

/** "Box 1, tray TM1", as the Trays Guides of the publisher name them. */
@Composable
fun trayTitle(tray: Tray): String = stringResource(R.string.tray_title, tray.box.removePrefix("B"), tray.id.substringAfter('-'))

@Composable
private fun BoxCard(box: StorageBox, onClick: () -> Unit) {
    Panel(onClick = onClick) {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            IconBadge("box")
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(text(box.title), style = MaterialTheme.typography.titleMedium)
                box.blocks.firstOrNull { it.k == BlockKind.SUMMARY }?.t?.let { Text(text(it), style = MaterialTheme.typography.bodyMedium) }
                Text(
                    pluralStringResource(R.plurals.boxes_places, box.units.size, box.units.size),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Glance(LocalGuide.current.profile.families.filter { it.box == box.id })
            }
        }
    }
}

/** Small pictures or icons of all that lies in a box. The page of the box says it in words. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Glance(families: List<StorageFamily>) {
    FlowRow(Modifier.clearAndSetSemantics {}, horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        for (family in families.map { it.family }.distinct()) {
            val icon = familyIcon(family)
            Thumb(familyPicture(family), icon, width = 48.dp, height = 34.dp) { GuideIcon(icon, size = 20.dp, tint = MaterialTheme.colorScheme.outline) }
        }
    }
}

/** One box from the top to the bottom, with everything that lies in it. */
@Composable
fun BoxScreen(id: String) {
    val guide = LocalGuide.current
    val box = guide.profile.box(id) ?: return Missing()
    val (recorded, known) = box.units.partition { it.confidence == Confidence.USER }
    val (loose, layers) = known.partition { it.layer == 0 }
    Screen(title = text(box.title)) {
        if (box.products.isNotEmpty()) item("products") { TagRow { ProductTags(box.products) } }
        if (box.blocks.isNotEmpty()) item("about") { BlockList(box.blocks) }
        guide.profile.packing.firstOrNull { it.box == id }?.let { order -> item("packing") { PackingCard(order, guide.profile) } }
        places(R.string.box_top_down, layers.sortedBy { it.layer })
        places(R.string.box_loose, loose)
        places(R.string.box_recorded, recorded)
    }
}

private fun LazyListScope.places(title: Int, units: List<StorageUnit>) {
    if (units.isEmpty()) return
    item("title/$title") { SectionTitle(stringResource(title)) }
    items(units, key = { it.id }) { unit ->
        val navigator = LocalNavigator.current
        Panel(onClick = { navigator.open(Route.Place(unit.id)) }) {
            Text(text(unit.title).asTitle(), style = MaterialTheme.typography.titleMedium)
            UnitTags(unit)
            if (unit.blocks.isNotEmpty()) BlockList(unit.blocks)
            Contents(LocalGuide.current.profile.families.filter { unit.id in it.units })
            TrayView(unit)
        }
    }
}

/** Layer, how sure the record is, and whether the place still has to be opened. */
@Composable
private fun UnitTags(unit: StorageUnit) {
    TagRow {
        if (unit.layer in 1 until StorageProfile.USER_LAYER) Tag(stringResource(R.string.box_layer, "${unit.layer}"), icon = "box")
        Tag(confidenceName(unit.confidence))
        stateName(unit.state)?.let { Tag(it) }
    }
}

/** A tray for models from above. */
@Composable
private fun TrayView(unit: StorageUnit) {
    val id = trayId(unit.tray ?: return)
    val words = drawingText(id)
    Drawing(Shown(id, words), words, maxWidth = 420.dp)
}

@Composable
private fun PackingCard(order: PackingOrder, profile: StorageProfile) {
    Expandable(stringResource(R.string.box_pack), subtitle = stringResource(R.string.packing_box_note, confidenceName(order.confidence)), icon = "check") {
        order.steps.forEachIndexed { index, step -> NumberedLine(index + 1) { Text(text(step.t), style = MaterialTheme.typography.bodyLarge) } }
        BlockList(order.blocks.filter { it.k != BlockKind.SUMMARY })
        val left = profile.boxes.firstOrNull { it.id == order.box }?.units.orEmpty().filter { unit -> unit.confidence == Confidence.USER || order.steps.none { unit.id in it.units } }
        if (left.isNotEmpty()) {
            Text(stringResource(R.string.box_pack_left, left.map { text(it.title) }.joinToString(", ")), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** A tray, bag or layer of a box: what is written down about it and which components belong there. */
@Composable
fun PlaceScreen(id: String) {
    val guide = LocalGuide.current
    val navigator = LocalNavigator.current
    val unit = guide.profile.unit(id) ?: return Missing()
    val box = guide.profile.boxOfUnit(id) ?: return Missing()
    val families = guide.profile.families.filter { id in it.units }
    var changing by rememberSaveable { mutableStateOf<String?>(null) }
    Screen(title = text(unit.title)) {
        item("tags") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text(box.title), style = MaterialTheme.typography.titleMedium)
                UnitTags(unit)
            }
        }
        if (unit.blocks.isNotEmpty()) item("blocks") { BlockList(unit.blocks) }
        unit.tray?.let { tray ->
            item("tray") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TrayView(unit)
                    OutlinedButton(onClick = { navigator.open(Route.Tray(tray)) }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.place_tray_open)) }
                }
            }
        }
        if (families.isNotEmpty()) item("title") { SectionTitle(stringResource(R.string.place_contents)) }
        items(families, key = { "family/${it.box}/${it.family}" }) { family ->
            Column {
                NavRow(
                    title = text(family.title),
                    onClick = { navigator.open(Route.Component(family.family)) },
                    subtitle = family.recognise?.let { text(it).asTitle() },
                    leading = { FamilyThumb(family.family) },
                )
                if (family.confidence == Confidence.USER) {
                    TextButton(onClick = { changing = family.family }, modifier = Modifier.heightIn(min = 48.dp)) { Text(stringResource(R.string.place_change)) }
                }
            }
        }
        item("box") { NavRow(stringResource(R.string.place_open_box), onClick = { navigator.open(Route.Box(box.id)) }, subtitle = text(box.title), icon = "box") }
    }
    changing?.let { RecordPlaceSheet(it) { changing = null } }
}
