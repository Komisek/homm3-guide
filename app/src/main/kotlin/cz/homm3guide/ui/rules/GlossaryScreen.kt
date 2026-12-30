// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.rules

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.homm3guide.R
import cz.homm3guide.content.Lang
import cz.homm3guide.content.Term
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.components.Banner
import cz.homm3guide.ui.components.EmptyNote
import cz.homm3guide.ui.components.FilterChips
import cz.homm3guide.ui.components.FilterField
import cz.homm3guide.ui.components.GuideIcon
import cz.homm3guide.ui.components.NavRow
import cz.homm3guide.ui.components.Screen
import cz.homm3guide.ui.components.containsWords
import cz.homm3guide.ui.nav.LocalNavigator
import java.text.Collator
import java.util.Locale

/** The terms of the game in both languages. [term] opens the list on one entry. */
@Composable
fun GlossaryScreen(term: String?) {
    val guide = LocalGuide.current
    val terms = guide.content.glossary.terms
    var query by rememberSaveable { mutableStateOf(term?.let(guide.content::term)?.get(guide.lang).orEmpty()) }
    var category by rememberSaveable { mutableStateOf<String?>(null) }
    val sorted = remember(terms, guide.lang) {
        val collator = Collator.getInstance(Locale.forLanguageTag(guide.lang.code))
        terms.sortedWith { a, b -> collator.compare(a[guide.lang], b[guide.lang]) }
    }
    val shown = sorted.filter { (category == null || it.category == category) && containsWords(query, it.en, it.cs) }
    Screen(title = stringResource(R.string.glossary), spacing = 2) {
        item("filter") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterField(query, { query = it }, stringResource(R.string.glossary_filter))
                FilterChips(terms.map { it.category }.distinct(), category, { categoryName(it) }, { category = it })
            }
        }
        if (guide.lang == Lang.CS) item("about") { Banner(stringResource(R.string.glossary_about)) }
        if (shown.isEmpty()) item("empty") { EmptyNote(stringResource(R.string.nothing_matches)) }
        items(shown, key = { it.id }) { TermRow(it) }
    }
}

@Composable
private fun TermRow(term: Term) {
    val guide = LocalGuide.current
    val navigator = LocalNavigator.current
    val other = term[guide.lang.other].takeIf { it != term[guide.lang] }
    val details = listOfNotNull(
        other,
        stringResource(R.string.term_unverified).takeIf { term.cs == null },
        term.product?.let(guide::product),
        term.page?.let { stringResource(R.string.term_page, it) },
        term.pageCs?.let { stringResource(R.string.term_page_cs, it) },
    ).joinToString(" · ")
    val link = term.link
    NavRow(
        title = term[guide.lang],
        onClick = link?.let { { navigator.open(it) } },
        subtitle = details,
        trailing = { if (link != null) GuideIcon("book", tint = MaterialTheme.colorScheme.primary) },
    )
}

@Composable
private fun categoryName(id: String): String = when (id) {
    "component" -> stringResource(R.string.term_component)
    "mode" -> stringResource(R.string.term_mode)
    "flow" -> stringResource(R.string.term_flow)
    "hero" -> stringResource(R.string.heroes)
    "card" -> stringResource(R.string.faq_cards)
    "resource" -> stringResource(R.string.term_resource)
    "town" -> stringResource(R.string.faq_town)
    "faction" -> stringResource(R.string.term_faction)
    "location-category" -> stringResource(R.string.term_location_category)
    "location" -> stringResource(R.string.locations)
    "unit" -> stringResource(R.string.units)
    "combat" -> stringResource(R.string.faq_combat)
    "unit-name" -> stringResource(R.string.term_unit_name)
    "module" -> stringResource(R.string.term_module)
    "battlefield" -> stringResource(R.string.battlefield)
    "tournament" -> stringResource(R.string.tournament)
    else -> id
}
