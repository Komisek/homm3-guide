// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.boxes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.homm3guide.R
import cz.homm3guide.content.StorageGap
import cz.homm3guide.data.ProfileChoice
import cz.homm3guide.data.ProfileFile
import cz.homm3guide.ui.LocalApp
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.components.ChoiceRow
import cz.homm3guide.ui.components.EmptyNote
import cz.homm3guide.ui.components.Fact
import cz.homm3guide.ui.components.LocalSnackbar
import cz.homm3guide.ui.components.NavRow
import cz.homm3guide.ui.components.Panel
import cz.homm3guide.ui.components.Screen
import cz.homm3guide.ui.components.SectionTitle
import cz.homm3guide.ui.components.asTitle
import cz.homm3guide.ui.components.rememberFileOpener
import cz.homm3guide.ui.components.rememberFileSaver
import cz.homm3guide.ui.components.tell
import cz.homm3guide.ui.nav.LocalNavigator
import cz.homm3guide.ui.nav.Route
import cz.homm3guide.ui.text

/** What the profile does not know, why that matters and what would help. */
@Composable
fun GapsScreen() {
    val guide = LocalGuide.current
    val navigator = LocalNavigator.current
    val profile = guide.profile
    val without = profile.kinds.filter { kind -> profile.family(kind.id).all { it.units.isEmpty() } }
    Screen(title = stringResource(R.string.gaps), spacing = 8) {
        if (without.isEmpty() && profile.gaps.isEmpty()) {
            item("none") { EmptyNote(stringResource(R.string.gaps_none), icon = "check") }
            return@Screen
        }
        item("about") { Text(stringResource(R.string.gaps_about), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        if (without.isNotEmpty()) {
            item("without") {
                Column {
                    SectionTitle(stringResource(R.string.gaps_without_place))
                    Text(stringResource(R.string.gaps_without_note), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            items(without, key = { "without/${it.id}" }) { kind ->
                NavRow(text(kind.name), onClick = { navigator.open(Route.Component(kind.id)) }, leading = { FamilyThumb(kind.id) })
            }
        }
        for ((box, gaps) in profile.gaps.groupBy { it.box }) {
            item("box/$box") { SectionTitle(profile.box(box)?.let { text(it.title) } ?: stringResource(R.string.gap_general)) }
            items(gaps.size, key = { "gap/$box/$it" }) { GapCard(gaps[it]) }
        }
    }
}

@Composable
private fun GapCard(gap: StorageGap) {
    Panel {
        Text(text(gap.gap).asTitle(), style = MaterialTheme.typography.titleSmall)
        Fact(stringResource(R.string.gap_why), text(gap.why).asTitle())
        Fact(stringResource(R.string.gap_fix), text(gap.fix).asTitle())
    }
}

/** Which profile says where things are: none, the example, or a file from another owner. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen() {
    val app = LocalApp.current
    val guide = LocalGuide.current
    val snackbar = LocalSnackbar.current
    val own = guide.data.ownProfile
    val loaded = stringResource(R.string.profile_imported)
    val failed = stringResource(R.string.profile_import_failed)
    val load = rememberFileOpener { text ->
        val profile = app.inBackground { ProfileFile.parse(text) }
        when {
            profile == null -> snackbar.tell(failed)
            app.succeeds { user.save(profile); settings.update { it.copy(profile = ProfileChoice.OWN) } } -> snackbar.tell(loaded)
        }
    }
    val save = rememberFileSaver("homm3-guide-boxes.json") {
        val title = if (guide.data.places.isEmpty()) guide.profile.title else guide.content.phrase("storage.own")
        ProfileFile(profile = guide.profile.published(title)).toJson()
    }
    var changing by rememberSaveable { mutableStateOf<String?>(null) }
    Screen(title = stringResource(R.string.profile)) {
        item("about") { Text(stringResource(R.string.profile_about), style = MaterialTheme.typography.bodyLarge) }
        item("choice") {
            Column(Modifier.selectableGroup()) {
                val choose = { choice: ProfileChoice -> app.launch { settings.update { it.copy(profile = choice) } } }
                ChoiceRow(stringResource(R.string.profile_none), guide.settings.profile == ProfileChoice.NONE, { choose(ProfileChoice.NONE) }, subtitle = stringResource(R.string.profile_none_about))
                ChoiceRow(stringResource(R.string.profile_example), guide.settings.profile == ProfileChoice.EXAMPLE, { choose(ProfileChoice.EXAMPLE) }, subtitle = stringResource(R.string.profile_example_about))
                ChoiceRow(
                    title = stringResource(R.string.profile_own),
                    selected = guide.settings.profile == ProfileChoice.OWN,
                    onSelect = { choose(ProfileChoice.OWN) },
                    subtitle = own?.let { text(it.title) } ?: stringResource(R.string.profile_own_missing),
                    enabled = own != null,
                )
            }
        }
        item("files") {
            Column {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = load) { Text(stringResource(R.string.profile_import)) }
                    OutlinedButton(onClick = save, enabled = guide.profile.boxes.isNotEmpty()) { Text(stringResource(R.string.profile_export)) }
                }
                Text(stringResource(R.string.profile_export_note), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item("recorded") {
            Column {
                SectionTitle(stringResource(R.string.profile_recorded))
                if (guide.data.places.isEmpty()) Text(stringResource(R.string.profile_recorded_none), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        items(guide.data.places, key = { "place/${it.family}" }) { place ->
            NavRow(
                title = guide.profile.kind(place.family)?.let { text(it.name) } ?: place.family,
                onClick = { changing = place.family },
                subtitle = "${place.box} › ${place.place}",
                leading = { FamilyThumb(place.family) },
            )
        }
    }
    changing?.let { RecordPlaceSheet(it) { changing = null } }
}
