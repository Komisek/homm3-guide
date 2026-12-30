// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.boxes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.homm3guide.R
import cz.homm3guide.content.ComponentKind
import cz.homm3guide.content.Part
import cz.homm3guide.ui.LocalApp
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.components.EmptyNote
import cz.homm3guide.ui.components.FilterField
import cz.homm3guide.ui.components.IconBadge
import cz.homm3guide.ui.components.Panel
import cz.homm3guide.ui.components.Screen
import cz.homm3guide.ui.components.SectionTitle
import cz.homm3guide.ui.components.TagRow
import cz.homm3guide.ui.components.asTitle
import cz.homm3guide.ui.components.containsWords
import cz.homm3guide.ui.components.rememberListFor
import cz.homm3guide.ui.components.rememberResult
import cz.homm3guide.ui.nav.LocalNavigator
import cz.homm3guide.ui.nav.Route
import cz.homm3guide.ui.text
import kotlinx.coroutines.delay

private class Found(val query: String, val kinds: List<ComponentKind>, val parts: List<Part>)

/** So many results are enough for one look. */
private const val SHOWN = 40
private const val TYPING_PAUSE = 150L

/** "Where is the dice bag?" Finds groups of components, models with their codes and every line of the Content Guides. */
@Composable
fun FindScreen() {
    val app = LocalApp.current
    val guide = LocalGuide.current
    var query by rememberSaveable { mutableStateOf("") }
    val found = rememberResult(query) {
        if (query.isBlank()) return@rememberResult null
        delay(TYPING_PAUSE)
        app.inBackground {
            val kinds = guide.profile.kinds.filter { kind ->
                containsWords(query, kind.name.en, kind.name.cs, *guide.profile.family(kind.id).flatMap { listOf(it.title.en, it.title.cs) }.toTypedArray())
            }
            Found(query, kinds, app.parts.find(query))
        }
    }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { if (query.isEmpty()) focus.requestFocus() }
    Screen(
        title = stringResource(R.string.find_component),
        showSearch = false,
        state = rememberListFor(query),
        spacing = 8,
        header = {
            Box(Modifier.padding(horizontal = 16.dp)) {
                FilterField(query, { query = it }, stringResource(R.string.find_field), Modifier.focusRequester(focus).testTag("query"))
            }
        },
    ) {
        if (query.isBlank()) {
            item("about") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(stringResource(R.string.find_about), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    TagRow { for (example in stringArrayResource(R.array.find_examples)) SuggestionChip({ query = example }, { Text(example) }) }
                }
            }
            return@Screen
        }
        if (found == null) return@Screen
        if (found.kinds.isEmpty() && found.parts.isEmpty()) item("empty") { EmptyNote(stringResource(R.string.find_empty), icon = "find") }
        if (found.kinds.isNotEmpty()) {
            item("kinds") { SectionTitle(stringResource(R.string.find_families)) }
            items(found.kinds.size, key = { "kind/${found.kinds[it].id}" }) { KindCard(found.kinds[it]) }
        }
        if (found.parts.isNotEmpty()) {
            item("parts") { SectionTitle(stringResource(R.string.find_parts)) }
            items(minOf(SHOWN, found.parts.size), key = { "part/$it" }) { PartCard(found.parts[it]) }
        }
        val more = found.parts.size - SHOWN
        if (more > 0) item("more") { Text(pluralStringResource(R.plurals.find_more, more, more), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}

@Composable
private fun KindCard(kind: ComponentKind) {
    val guide = LocalGuide.current
    val navigator = LocalNavigator.current
    Panel(onClick = { navigator.open(Route.Component(kind.id)) }) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            IconBadge(familyIcon(kind.id))
            Column(Modifier.weight(1f)) {
                Text(text(kind.name).asTitle(), style = MaterialTheme.typography.titleSmall)
                PlaceLines(guide.placesOf(kind.id), kind.id)
            }
        }
    }
}

@Composable
private fun PartCard(part: Part) {
    val guide = LocalGuide.current
    val navigator = LocalNavigator.current
    val section = part.section
    val spot = part.spot
    val owned = guide.filter.fits(listOf(part.product))
    val details = listOfNotNull(
        guide.product(part.product),
        if (section != null) text(section.title) else stringResource(R.string.find_model),
        part.page?.let { stringResource(R.string.page_short, "$it") },
        stringResource(R.string.not_owned).takeIf { !owned },
    )
    Panel(onClick = {
        when {
            spot != null -> navigator.open(Route.Tray(spot.tray.id, spot.cavity.code))
            section != null -> navigator.open(Route.CatalogueSection(section.id))
        }
    }) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            IconBadge(familyIcon(part.family), muted = !owned)
            Column(Modifier.weight(1f)) {
                val name = text(part.name).asTitle()
                Text(part.count?.let { "$it× $name" } ?: name, style = MaterialTheme.typography.titleSmall)
                if (guide.settings.showOtherLanguage && part.name.en != text(part.name)) Text(part.name.en, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(details.joinToString(" · "), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                PlaceLines(guide.placesOf(part), part.family)
            }
        }
    }
}
