// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.play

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
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import cz.homm3guide.R
import cz.homm3guide.content.StorageUnit
import cz.homm3guide.data.ProfileChoice
import cz.homm3guide.engine.PutAwayPlanner
import cz.homm3guide.engine.Stage
import cz.homm3guide.engine.SweepItem
import cz.homm3guide.ui.LocalApp
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.boxes.Contents
import cz.homm3guide.ui.boxes.FamilyThumb
import cz.homm3guide.ui.boxes.RecordPlaceSheet
import cz.homm3guide.ui.boxes.confidenceName
import cz.homm3guide.ui.boxes.familyPicture
import cz.homm3guide.ui.boxes.placeName
import cz.homm3guide.ui.components.AskDialog
import cz.homm3guide.ui.components.Banner
import cz.homm3guide.ui.components.BlockList
import cz.homm3guide.ui.components.ProgressLine
import cz.homm3guide.ui.components.Screen
import cz.homm3guide.ui.components.SectionTitle
import cz.homm3guide.ui.nav.LocalNavigator
import cz.homm3guide.ui.nav.Route
import cz.homm3guide.ui.nav.Tab
import cz.homm3guide.ui.pictures.PictureHint
import cz.homm3guide.ui.text

/** The way back into the boxes: first the table is sorted, then each box is filled from the bottom to the top. */
@Composable
fun PutAwayScreen() {
    val app = LocalApp.current
    val guide = LocalGuide.current
    val navigator = LocalNavigator.current
    val session = runningGame()
    // With a game only its components are listed, without one everything.
    val setup = session?.let { rememberSetupPlan(it.config) }
    val plan = remember(guide.profile, setup) { PutAwayPlanner(guide.profile).plan(setup) }
    var local by rememberSaveable { mutableStateOf(emptyList<String>()) }
    val packed = session?.packed ?: local.toSet()
    val toggle = { id: String ->
        if (session != null) app.sessions.change { it.toggledPacked(id).copy(stage = Stage.PUT_AWAY) } else local = if (id in local) local - id else local + id
    }
    var asking by rememberSaveable { mutableStateOf(false) }
    val finish = {
        if (session != null) app.sessions.end() else local = emptyList()
        navigator.backToStart(Tab.PLAY)
    }
    val done = plan.ids.count { it in packed }
    val left = plan.ids.size - done
    Screen(
        title = stringResource(R.string.put_away),
        spacing = 4,
        actions = { if (session != null) UndoButton() },
        header = {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(stringResource(R.string.steps_done_short, done, plan.ids.size), style = MaterialTheme.typography.labelLarge)
                ProgressLine(done, plan.ids.size)
            }
        },
    ) {
        if (guide.settings.profile == ProfileChoice.NONE) {
            item("no-profile") {
                Banner(stringResource(R.string.packing_no_profile)) {
                    OutlinedButton(onClick = { navigator.open(Route.Profile) }) { Text(stringResource(R.string.profile_choose)) }
                }
            }
        }
        item("sweep") {
            Column {
                SectionTitle(stringResource(R.string.packing_sweep))
                Text(stringResource(R.string.packing_sweep_note), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                PictureHint(plan.sweep.mapNotNull { familyPicture(it.family.family)?.id })
            }
        }
        items(plan.sweep, key = { it.id }) { item -> SweepRow(item, item.id in packed) { toggle(item.id) } }
        for (list in plan.boxes) {
            item("box/${list.box.id}") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    SectionTitle(stringResource(R.string.packing_box, text(list.box.title)))
                    Text(stringResource(R.string.packing_box_note, confidenceName(list.confidence)), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            items(list.items, key = { it.id }) { item ->
                CheckLine(text(item.text), item.id in packed, { toggle(item.id) }) {
                    Contents(guide.profile.families.filter { family -> item.units.any { it.id in family.units } })
                    UnitLinks(item.units)
                }
            }
            if (list.notes.isNotEmpty()) item("notes/${list.box.id}") { BlockList(list.notes) }
        }
        item("finish") {
            Button(onClick = { if (left > 0) asking = true else finish() }, modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
                Text(stringResource(if (session != null) R.string.packing_end_game else R.string.packing_end))
            }
        }
        if (session?.stage == Stage.PUT_AWAY) {
            item("back") {
                TextButton(onClick = {
                    app.sessions.change { it.copy(stage = Stage.PLAYING) }
                    navigator.replaceBy(Route.Game)
                }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.back_to_game)) }
            }
        }
    }
    if (asking) {
        AskDialog(
            title = stringResource(R.string.packing_ask),
            text = pluralStringResource(R.plurals.lines_open, left, left),
            confirm = stringResource(if (session != null) R.string.packing_end_game else R.string.packing_end),
            onConfirm = finish,
            onClose = { asking = false },
        )
    }
}

@Composable
private fun CheckLine(label: String, done: Boolean, onToggle: () -> Unit, sign: @Composable () -> Unit = {}, more: @Composable () -> Unit = {}) {
    Row(Modifier.fillMaxWidth()) {
        Checkbox(done, { onToggle() }, Modifier.semantics { contentDescription = label })
        sign()
        Column(Modifier.weight(1f).padding(top = 12.dp, bottom = 4.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, style = MaterialTheme.typography.bodyLarge, color = if (done) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.onSurface)
            more()
        }
    }
}

@Composable
private fun SweepRow(item: SweepItem, done: Boolean, onToggle: () -> Unit) {
    var recording by rememberSaveable { mutableStateOf(false) }
    val family = item.family
    CheckLine(text(family.title), done, onToggle, sign = { Box(Modifier.padding(top = 8.dp, end = 12.dp)) { FamilyThumb(family.family) } }) {
        family.recognise?.let { Text(text(it), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        Text(
            placeName(family)?.let { "$it (${confidenceName(family.confidence)})" } ?: stringResource(R.string.place_unknown),
            style = MaterialTheme.typography.bodyMedium,
        )
        if (item.units.isEmpty()) TextButton(onClick = { recording = true }) { Text(stringResource(R.string.place_record)) }
    }
    if (recording) RecordPlaceSheet(family.family) { recording = false }
}

/** The trays and bags of one packing step, each leads to its page. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun UnitLinks(units: List<StorageUnit>) {
    val navigator = LocalNavigator.current
    if (units.isEmpty()) return
    FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        for (unit in units) TextButton(onClick = { navigator.open(Route.Place(unit.id)) }, modifier = Modifier.heightIn(min = 48.dp)) { Text(text(unit.title)) }
    }
}
