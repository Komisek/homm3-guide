// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.rules

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import cz.homm3guide.R
import cz.homm3guide.content.Ruling
import cz.homm3guide.engine.RulingChoice
import cz.homm3guide.engine.RulingSource
import cz.homm3guide.engine.RulingState
import cz.homm3guide.ui.LocalApp
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.components.AskDialog
import cz.homm3guide.ui.components.Banner
import cz.homm3guide.ui.components.Bullet
import cz.homm3guide.ui.components.CiteChips
import cz.homm3guide.ui.components.CitedText
import cz.homm3guide.ui.components.Expandable
import cz.homm3guide.ui.components.Missing
import cz.homm3guide.ui.components.NavRow
import cz.homm3guide.ui.components.Panel
import cz.homm3guide.ui.components.ProductTags
import cz.homm3guide.ui.components.Screen
import cz.homm3guide.ui.components.SectionTitle
import cz.homm3guide.ui.components.StatusBanner
import cz.homm3guide.ui.components.Tag
import cz.homm3guide.ui.components.TagRow
import cz.homm3guide.ui.components.relatedLinks
import cz.homm3guide.ui.components.rulingSource
import cz.homm3guide.ui.components.shareText
import cz.homm3guide.ui.nav.LocalNavigator
import cz.homm3guide.ui.nav.Route
import cz.homm3guide.ui.text

/** All open points: first the ones a table has to decide, then the ones that a later text has answered. */
@Composable
fun RulingList() {
    val guide = LocalGuide.current
    val context = LocalContext.current
    val (choosable, answered) = guide.rulings.all().partition { it.ruling.options.isNotEmpty() }
    Screen(
        title = stringResource(R.string.rulings),
        spacing = 4,
        actions = {
            IconButton(onClick = { shareText(context, guide.rulings.export(guide.lang)) }) {
                Icon(Icons.Filled.Share, contentDescription = stringResource(R.string.ruling_share))
            }
        },
    ) {
        item("about") { Banner(stringResource(R.string.rulings_about)) }
        if (guide.rulings.all().any { it.source == RulingSource.TABLE }) item("reset") { ResetRulings() }
        item("choosable") { SectionTitle(stringResource(R.string.rulings_choosable)) }
        items(choosable, key = { it.ruling.id }) { RulingRow(it) }
        item("answered") { SectionTitle(stringResource(R.string.rulings_answered)) }
        items(answered, key = { it.ruling.id }) { RulingRow(it) }
    }
}

/** Drops every decision of the table at once. */
@Composable
private fun ResetRulings() {
    val app = LocalApp.current
    var asking by rememberSaveable { mutableStateOf(false) }
    TextButton(onClick = { asking = true }) { Text(stringResource(R.string.rulings_reset)) }
    if (asking) {
        AskDialog(
            title = stringResource(R.string.rulings_reset_ask),
            text = stringResource(R.string.rulings_unchanged),
            confirm = stringResource(R.string.rulings_reset),
            onConfirm = { app.launch { user.resetRulings() } },
            onClose = { asking = false },
        )
    }
}

@Composable
private fun RulingRow(state: RulingState) {
    val navigator = LocalNavigator.current
    NavRow(
        title = "${state.ruling.id}: ${text(state.ruling.title)}",
        onClick = { navigator.open(Route.Ruling(state.ruling.id)) },
        subtitle = rulingSource(state),
        icon = when (state.source) {
            RulingSource.TABLE -> "people"
            RulingSource.PROPOSED -> "check"
            RulingSource.OPEN -> "question"
            RulingSource.TEXT -> "book"
        },
        muted = !LocalGuide.current.filter.fits(state.ruling.products),
    )
}

@Composable
fun RulingScreen(id: String) {
    val guide = LocalGuide.current
    val app = LocalApp.current
    val state = guide.rulings.state(id) ?: return Missing()
    val ruling = state.ruling
    val save = { choice: RulingChoice -> app.launch { user.save(id, choice) } }
    Screen(title = stringResource(R.string.ruling_title, ruling.id)) {
        item("title") { Text(text(ruling.title), style = MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { heading() }) }
        item("status") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TagRow {
                    if (state.source != RulingSource.TEXT) Tag(rulingSource(state))
                    ProductTags(ruling.products)
                }
                StatusBanner(ruling.status)
            }
        }
        item("short") { CitedText(text(ruling.short), emptyList(), style = MaterialTheme.typography.titleMedium) }
        if (ruling.claims.isNotEmpty()) {
            item("claims") { SectionTitle(stringResource(R.string.ruling_claims)) }
            items(ruling.claims) { claim -> Bullet(text(claim.t), cites = listOf(claim.c)) }
        }
        if (ruling.options.isNotEmpty()) item("options") { Options(state, save) }
        if (ruling.notes.isNotEmpty()) {
            item("notes") { SectionTitle(stringResource(R.string.notes)) }
            items(ruling.notes) { Bullet(text(it)) }
        }
        item("own") { OwnWords(state, save) }
        if (ruling.cites.isNotEmpty()) {
            item("cites") {
                SectionTitle(stringResource(R.string.sources_of_text))
                CiteChips(ruling.cites)
            }
        }
        relatedLinks(ruling.related)
    }
}

/** The documented readings. Choosing one makes it a ruling of this table, never an official one. */
@Composable
private fun Options(state: RulingState, save: (RulingChoice) -> Unit) {
    val ruling = state.ruling
    SectionTitle(stringResource(R.string.ruling_options))
    Panel {
        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            for (option in ruling.options) {
                val selected = option.id == state.option?.id && state.ownText == null
                Row(
                    Modifier.fillMaxWidth().selectable(selected, role = Role.RadioButton) { save(choiceOf(ruling, option.id)) }.padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    RadioButton(selected = selected, onClick = null)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        CitedText(text(option.t), option.c)
                        if (option.id == ruling.default) {
                            Text(stringResource(R.string.ruling_our_proposal), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
            Text(rulingSource(state), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (state.source == RulingSource.TABLE) TextButton(onClick = { save(RulingChoice()) }) { Text(stringResource(R.string.ruling_reset)) }
        }
    }
}

/** Taking the proposal is the same as deciding nothing, so that a better proposal of a later version can take effect. */
private fun choiceOf(ruling: Ruling, option: String) = if (option == ruling.default) RulingChoice() else RulingChoice(option = option)

@Composable
private fun OwnWords(state: RulingState, save: (RulingChoice) -> Unit) {
    Expandable(stringResource(R.string.ruling_own), open = state.ownText != null, subtitle = stringResource(R.string.ruling_own_hint), icon = "note") {
        var own by rememberSaveable(state.ownText) { mutableStateOf(state.ownText.orEmpty()) }
        OutlinedTextField(own, { own = it }, Modifier.fillMaxWidth(), label = { Text(stringResource(R.string.ruling_own_label)) }, minLines = 2)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { save(RulingChoice(text = own.trim())) }, enabled = own.trim() != state.ownText.orEmpty()) { Text(stringResource(R.string.save)) }
            if (state.ownText != null) TextButton(onClick = { save(RulingChoice()) }) { Text(stringResource(R.string.ruling_reset)) }
        }
    }
}
