// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.search

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cz.homm3guide.R
import cz.homm3guide.content.DocType
import cz.homm3guide.content.Snippet
import cz.homm3guide.data.SearchHit
import cz.homm3guide.data.SearchResult
import cz.homm3guide.ui.LocalApp
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.components.Banner
import cz.homm3guide.ui.components.BannerKind
import cz.homm3guide.ui.components.EmptyNote
import cz.homm3guide.ui.components.FilterField
import cz.homm3guide.ui.components.IconBadge
import cz.homm3guide.ui.components.Panel
import cz.homm3guide.ui.components.Screen
import cz.homm3guide.ui.components.Tag
import cz.homm3guide.ui.components.TagRow
import cz.homm3guide.ui.components.asTitle
import cz.homm3guide.ui.components.rememberListFor
import cz.homm3guide.ui.components.rememberResult
import cz.homm3guide.ui.nav.LocalNavigator
import cz.homm3guide.ui.nav.Navigator
import cz.homm3guide.ui.text
import kotlinx.coroutines.delay

/** Full-text search. It always looks into both languages; the language of the content only decides the order. */
@Composable
fun SearchScreen(initial: String) {
    val guide = LocalGuide.current
    val app = LocalApp.current
    var query by rememberSaveable { mutableStateOf(initial) }
    var type by rememberSaveable { mutableStateOf<DocType?>(null) }
    var onlyOwned by rememberSaveable { mutableStateOf(false) }
    val focus = remember { FocusRequester() }
    val result: SearchResult? = rememberResult(listOf(query, onlyOwned, guide)) {
        if (query.isBlank()) return@rememberResult null
        delay(TYPING_PAUSE)
        app.search.find(query, guide.lang, guide.profile, guide.filter, onlyOwned)
    }
    LaunchedEffect(Unit) { if (query.isEmpty()) focus.requestFocus() }
    Screen(
        title = stringResource(R.string.search),
        showSearch = false,
        state = rememberListFor("$query/$type/$onlyOwned"),
        spacing = 8,
        header = {
            Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                FilterField(query, { query = it }, stringResource(R.string.search_hint), Modifier.focusRequester(focus).testTag("query"))
                result?.takeIf { it.hits.isNotEmpty() || onlyOwned }?.let { found ->
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (guide.owned.isNotEmpty()) FilterChip(onlyOwned, { onlyOwned = !onlyOwned }, { Text(stringResource(R.string.search_only_owned)) })
                        for ((name, count) in found.counts) {
                            FilterChip(type == name, { type = if (type == name) null else name }, { Text("${typeTitle(name)} $count") })
                        }
                    }
                }
            }
        },
    ) {
        val found = result
        when {
            query.isBlank() -> item("examples") { Examples { query = it } }
            found == null -> item("wait") { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            found.failed -> item("failed") { Banner(stringResource(R.string.search_failed), kind = BannerKind.CAUTION) }
            found.hits.isEmpty() -> item("empty") { EmptyNote(stringResource(R.string.search_empty), icon = "find") }
            else -> {
                if (found.partial) item("partial") { Banner(stringResource(R.string.search_partial)) }
                val shown = found.hits.filter { type == null || it.type == type || type !in found.counts }
                items(shown, key = { "${it.type}/${it.ref}" }) { HitCard(it) }
            }
        }
    }
}

/** So long the search waits for the next letter. */
private const val TYPING_PAUSE = 180L

@Composable
private fun Examples(onChoose: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(stringResource(R.string.search_about), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        TagRow { for (example in stringArrayResource(R.array.search_examples)) SuggestionChip({ onChoose(example) }, { Text(example) }) }
    }
}

@Composable
private fun HitCard(hit: SearchHit) {
    val navigator = LocalNavigator.current
    Panel(onClick = { navigator.open(Navigator.route(hit.type, hit.ref)) }) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            IconBadge(typeIcon(hit.type), muted = !hit.owned)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(text(hit.title).asTitle(), style = MaterialTheme.typography.titleSmall)
                Text(
                    listOfNotNull(typeTitle(hit.type), hit.subtitle?.let { text(it) }).joinToString(" · "),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (hit.snippet.text.isNotBlank()) Text(marked(hit.snippet), style = MaterialTheme.typography.bodyMedium, maxLines = 3)
                if (!hit.owned) Tag(stringResource(R.string.not_owned))
            }
        }
    }
}

@Composable
private fun marked(snippet: Snippet) = buildAnnotatedString {
    append(snippet.text)
    val style = SpanStyle(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
    for (range in snippet.marks) addStyle(style, range.first, range.last + 1)
}

@Composable
private fun typeTitle(type: DocType): String = stringResource(
    when (type) {
        DocType.ARTICLE -> R.string.tab_rules
        DocType.RULING -> R.string.rulings
        DocType.TERM -> R.string.glossary
        DocType.SYMBOL -> R.string.symbols
        DocType.LOCATION -> R.string.locations
        DocType.FAQ -> R.string.search_faq
        DocType.SCENARIO -> R.string.tab_scenarios
        DocType.UNIT -> R.string.units
        DocType.HERO -> R.string.heroes
        DocType.BUILDING -> R.string.search_buildings
        DocType.TILE -> R.string.map_tiles
        DocType.STORAGE -> R.string.tab_boxes
        DocType.COMPONENT -> R.string.catalogue
    },
)

private fun typeIcon(type: DocType): String = when (type) {
    DocType.ARTICLE -> "book"
    DocType.RULING -> "question"
    DocType.TERM -> "letters"
    DocType.SYMBOL -> "star-circle"
    DocType.LOCATION -> "obelisk"
    DocType.FAQ -> "faq"
    DocType.SCENARIO -> "map"
    DocType.UNIT -> "people"
    DocType.HERO -> "helmet"
    DocType.BUILDING -> "town"
    DocType.TILE -> "tiles"
    DocType.STORAGE -> "box"
    DocType.COMPONENT -> "table"
}
