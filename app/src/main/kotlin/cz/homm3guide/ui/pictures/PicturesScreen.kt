// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.pictures

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import cz.homm3guide.R
import cz.homm3guide.data.Settings
import cz.homm3guide.pictures.Pictures
import cz.homm3guide.ui.LocalApp
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.components.AskDialog
import cz.homm3guide.ui.components.GuideIcon
import cz.homm3guide.ui.components.Screen
import cz.homm3guide.ui.components.SectionTitle
import cz.homm3guide.ui.components.SwitchRow
import cz.homm3guide.ui.components.isLowWindow
import cz.homm3guide.ui.follow
import cz.homm3guide.ui.more.WebRow
import cz.homm3guide.ui.onMain
import cz.homm3guide.ui.text

/** The page of the publisher with all official PDFs. */
private const val DOWNLOADS = "archon-downloads"

/** Everything about the pictures: what they are, which ones to download, how it goes, and how to get rid of them. */
@Composable
fun PicturesScreen() {
    val app = LocalApp.current
    val guide = LocalGuide.current
    val pictures = app.pictures
    val packs = pictures.book.packs
    val withWeb = guide.settings.picturesFromWeb
    val status by pictures.status.follow()
    val available by LocalPictureIds.current
    val order = status.order
    val missing = remember(available, order.refused, withWeb) { packs.associate { it.id to pictures.missing(it, withWeb, available, order) } }
    var chosen by rememberSaveable { mutableStateOf(pictures.book.usualPacks(guide.owned) + order.packs) }
    var asking by rememberSaveable { mutableStateOf<String?>(null) }
    val change = { next: (Settings) -> Settings -> app.launch { settings.update(next) } }
    val wanted = chosen.filter { missing[it]?.count != 0 }.toSet()
    val start: (@Composable () -> Unit)? = if (order.isActive || wanted.isEmpty()) null else ({
        Button(onClick = { pictures.download(wanted, withWeb) }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.pictures_download, fileSize(wanted.sumOf { missing[it]?.bytes ?: 0 }))) }
    })
    // The button stays in sight while the choice above changes its size. In a low window the page needs the room.
    val isLow = isLowWindow()
    Screen(
        title = stringResource(R.string.pictures),
        spacing = 8,
        bottomBar = { if (start != null && !isLow) Surface(color = MaterialTheme.colorScheme.surfaceContainer) { Box(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) { start() } } },
    ) {
        item("about") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.pictures_about), style = MaterialTheme.typography.bodyLarge)
                Text(stringResource(R.string.pictures_optional), style = MaterialTheme.typography.bodyLarge)
                Text(stringResource(R.string.pictures_rights), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (order.isActive) {
            item("progress") {
                PictureProgress(status) { Text(stringResource(R.string.pictures_running_note), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
        } else if (order.problems.isNotEmpty()) {
            item("trouble") { PictureTroubles(order) }
        }
        item("what") { SectionTitle(stringResource(R.string.pictures_what)) }
        items(packs, key = { "pack/${it.id}" }) { pack ->
            val rest = missing.getValue(pack.id)
            val present = remember(available) { pictures.present(pack, available) }
            PackRow(
                name = packName(pack.id),
                state = packState(rest, present, pictures.count(pack, withWeb)),
                isChosen = pack.id in chosen,
                isDone = rest.count == 0,
                isFree = !order.isActive,
                onChoose = { on -> chosen = if (on) chosen + pack.id else chosen - pack.id },
                onDelete = if (present > 0 && !order.isActive) ({ asking = pack.id }) else null,
            )
        }
        item("settings") {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                for (site in pictures.book.sites) {
                    SwitchRow(stringResource(R.string.pictures_wiki), withWeb, { on -> change { it.copy(picturesFromWeb = on) } }, subtitle = stringResource(R.string.pictures_wiki_note, site.home.substringAfter("://").removeSuffix("/")))
                }
                SwitchRow(stringResource(R.string.pictures_only_wifi), guide.settings.picturesOnlyOnWifi, { on -> change { it.copy(picturesOnlyOnWifi = on) } }, subtitle = stringResource(R.string.pictures_only_wifi_note))
            }
        }
        if (start != null && isLow) item("start") { start() }
        if (available.isNotEmpty() && !order.isActive) item("stored") { Stored(onDelete = { asking = ALL }, onAgain = { asking = AGAIN }) }
        item("sources") {
            Column {
                SectionTitle(stringResource(R.string.pictures_sources))
                Text(stringResource(R.string.pictures_source_official_text), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 4.dp))
                guide.content.sources.links.firstOrNull { it.id == DOWNLOADS }?.let { WebRow(stringResource(R.string.pictures_source_official), it.url) }
            }
        }
        items(pictures.book.sites, key = { "site/${it.id}" }) { site ->
            Column {
                Text(text(site.note), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 4.dp))
                WebRow(site.name, site.home)
            }
        }
    }
    when (val what = asking) {
        null -> Unit
        ALL -> AskDialog(stringResource(R.string.pictures_delete_ask), stringResource(R.string.pictures_delete_text), stringResource(R.string.delete), { pictures.delete(packs.map { it.id }.toSet()) }, { asking = null })
        AGAIN -> {
            val present = packs.filter { pictures.present(it, available) > 0 }.map { it.id }.toSet()
            val bytes = packs.filter { it.id in present }.sumOf { pictures.missing(it, withWeb, emptySet(), order).bytes }
            AskDialog(stringResource(R.string.pictures_again_ask), stringResource(R.string.pictures_again_text, fileSize(bytes)), stringResource(R.string.pictures_again), { pictures.download(present, withWeb, again = true) }, { asking = null })
        }
        else -> AskDialog(
            stringResource(R.string.pictures_delete_pack_ask), packName(what) + ". " + stringResource(R.string.pictures_delete_text), stringResource(R.string.delete),
            onConfirm = {
                // Whoever throws it away does not want it back at once.
                chosen = chosen - what
                pictures.delete(setOf(what))
            },
            onClose = { asking = null },
        )
    }
}

private const val ALL = "*"
private const val AGAIN = "again"

@Composable
private fun packState(rest: Pictures.Missing, present: Int, all: Int): String = when {
    rest.count == 0 && present < all -> stringResource(R.string.pictures_pack_left_out)
    rest.count == 0 -> stringResource(R.string.pictures_pack_done)
    present == 0 -> fileSize(rest.bytes)
    else -> stringResource(R.string.pictures_pack_rest, fileSize(rest.bytes))
}

/** One product. While something of it is missing it can be chosen; what is there can be deleted. */
@Composable
private fun PackRow(name: String, state: String, isChosen: Boolean, isDone: Boolean, isFree: Boolean, onChoose: (Boolean) -> Unit, onDelete: (() -> Unit)?) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        val choice = if (isDone) Modifier.semantics(mergeDescendants = true) {} else Modifier.toggleable(isChosen, enabled = isFree, role = Role.Checkbox, onValueChange = onChoose)
        Row(
            Modifier.weight(1f).then(choice).heightIn(min = 56.dp).padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (isDone) GuideIcon("check", tint = MaterialTheme.colorScheme.primary) else Checkbox(isChosen, onCheckedChange = null, enabled = isFree)
            Column(Modifier.weight(1f)) {
                Text(name, style = MaterialTheme.typography.bodyLarge)
                Text(state, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (onDelete != null) IconButton(onDelete) { Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.pictures_delete_pack, name), tint = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}

/** How much room the pictures take, and what can be done about it. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Stored(onDelete: () -> Unit, onAgain: () -> Unit) {
    Column {
        Text(picturesInUse(), style = MaterialTheme.typography.bodyLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onAgain) { Text(stringResource(R.string.pictures_again)) }
            TextButton(onDelete) { Text(stringResource(R.string.pictures_delete)) }
        }
    }
}

/** The state of the pictures in a few words, for the rows that lead to the page about them. */
@Composable
fun picturesInUse(): String {
    val pictures = LocalApp.current.pictures
    val available by LocalPictureIds.current
    val status by pictures.status.follow()
    if (status.order.isActive) return stringResource(R.string.pictures_running) + " · " + percent(status)
    // The folder is counted again when pictures have come or gone.
    val size by produceState(0L, available) { onMain { value = pictures.size() } }
    return if (available.isEmpty()) stringResource(R.string.pictures_none) else pluralStringResource(R.plurals.pictures_on_device, available.size, available.size, fileSize(size))
}
