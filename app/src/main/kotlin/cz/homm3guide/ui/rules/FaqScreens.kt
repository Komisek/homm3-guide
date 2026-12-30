// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.rules

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.homm3guide.R
import cz.homm3guide.content.FaqEntry
import cz.homm3guide.content.FaqRelation
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.components.Banner
import cz.homm3guide.ui.components.BannerKind
import cz.homm3guide.ui.components.Bullet
import cz.homm3guide.ui.components.CiteChips
import cz.homm3guide.ui.components.CitedText
import cz.homm3guide.ui.components.EmptyNote
import cz.homm3guide.ui.components.Expandable
import cz.homm3guide.ui.components.FilterChips
import cz.homm3guide.ui.components.FilterField
import cz.homm3guide.ui.components.Missing
import cz.homm3guide.ui.components.Screen
import cz.homm3guide.ui.components.SectionTitle
import cz.homm3guide.ui.components.containsWords
import cz.homm3guide.ui.text

/** The answers of the designers (questions) and the clarifications of the Introduction Scenario (statements). */
@Composable
fun FaqList() {
    val all = LocalGuide.current.content.faq
    var query by rememberSaveable { mutableStateOf("") }
    var section by rememberSaveable { mutableStateOf<String?>(null) }
    val sections = all.map { it.section }.distinct()
    val shown = all.filter { (section == null || it.section == section) && containsWords(query, it.q?.en, it.q?.cs, it.a.en, it.a.cs) }
    Screen(title = stringResource(R.string.faq), spacing = 8) {
        item("filter") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterField(query, { query = it }, stringResource(R.string.faq_filter))
                FilterChips(sections, section, { faqSection(it) }, { section = it })
            }
        }
        if (shown.isEmpty()) item("empty") { EmptyNote(stringResource(R.string.nothing_matches)) }
        for ((name, entries) in shown.groupBy { it.section }) {
            item("section/$name") { SectionTitle(faqSection(name)) }
            items(entries, key = { it.id }) { entry ->
                val question = entry.q
                if (question == null) {
                    Bullet(text(entry.a), cites = entry.cites)
                } else {
                    Expandable(text(question), key = entry.id) { Answer(entry) }
                }
            }
        }
    }
}

/** A single answer, opened from a link or a search result. */
@Composable
fun FaqScreen(id: String) {
    val entry = LocalGuide.current.content.faqEntry(id) ?: return Missing()
    Screen(title = faqSection(entry.section)) {
        entry.q?.let { question -> item("question") { Text(text(question), style = MaterialTheme.typography.titleMedium) } }
        item("answer") { Column(verticalArrangement = Arrangement.spacedBy(10.dp)) { Answer(entry) } }
    }
}

@Composable
private fun Answer(entry: FaqEntry) {
    CitedText(text(entry.a), entry.cites)
    when (entry.relation) {
        FaqRelation.CHANGES -> Banner(stringResource(R.string.faq_changes), kind = BannerKind.CAUTION)
        FaqRelation.CONFLICTS -> Banner(stringResource(R.string.faq_conflicts), kind = BannerKind.CAUTION)
        FaqRelation.NEW -> Banner(stringResource(R.string.faq_new))
        else -> Unit
    }
    if (entry.core.isNotEmpty()) {
        Text(stringResource(R.string.faq_core), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        CiteChips(entry.core)
    }
}

@Composable
private fun faqSection(id: String): String = when (id) {
    "game-mechanics" -> stringResource(R.string.faq_mechanics)
    "cards" -> stringResource(R.string.faq_cards)
    "combat" -> stringResource(R.string.faq_combat)
    "units" -> stringResource(R.string.units)
    "heroes" -> stringResource(R.string.heroes)
    "town" -> stringResource(R.string.faq_town)
    "solo-mode" -> stringResource(R.string.faq_solo)
    "differences-between-the-pc-and-the-board-games" -> stringResource(R.string.faq_pc)
    "introduction-scenario" -> stringResource(R.string.faq_introduction)
    else -> id
}
