// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.rules

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.homm3guide.R
import cz.homm3guide.content.GameSymbol
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.components.Banner
import cz.homm3guide.ui.components.CitedText
import cz.homm3guide.ui.components.NotOwnedTag
import cz.homm3guide.ui.components.Panel
import cz.homm3guide.ui.components.Screen
import cz.homm3guide.ui.components.SectionTitle
import cz.homm3guide.ui.pictures.PictureHint
import cz.homm3guide.ui.pictures.Thumb
import cz.homm3guide.ui.pictures.shownAs
import cz.homm3guide.ui.text

/** What the symbols on cards, tiles and dice mean. Those that are not on the device yet are drawn for this app and only resemble the idea. */
@Composable
fun SymbolsScreen(id: String?) {
    val groups = LocalGuide.current.content.symbols.groupBy { it.group }
    val wanted = id?.let { wanted ->
        var index = 1
        groups.values.firstNotNullOfOrNull { symbols ->
            index++
            val position = symbols.indexOfFirst { it.id == wanted }
            if (position < 0) null.also { index += symbols.size } else index + position
        }
    }
    Screen(title = stringResource(R.string.symbols), spacing = 8, state = rememberLazyListState(initialFirstVisibleItemIndex = wanted ?: 0)) {
        item("about") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Banner(stringResource(R.string.symbols_about))
                PictureHint(groups.values.flatten().mapNotNull { it.pics.firstOrNull() })
            }
        }
        for ((group, symbols) in groups) {
            item("group/$group") { SectionTitle(groupName(group)) }
            items(symbols, key = { it.id }) { SymbolRow(it, highlight = it.id == id) }
        }
    }
}

@Composable
private fun SymbolRow(symbol: GameSymbol, highlight: Boolean) {
    val content: @Composable () -> Unit = {
        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Thumb(symbol.pics.shownAs(text(symbol.name)), symbol.icon, height = 44.dp)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(text(symbol.name), style = MaterialTheme.typography.titleSmall)
                CitedText(text(symbol.text), symbol.cites, style = MaterialTheme.typography.bodyMedium)
                NotOwnedTag(products = symbol.products)
            }
        }
    }
    if (highlight) Panel(color = MaterialTheme.colorScheme.secondaryContainer) { content() } else content()
}

@Composable
private fun groupName(id: String): String = when (id) {
    "card" -> stringResource(R.string.symbols_cards)
    "hero" -> stringResource(R.string.symbols_hero)
    "unit" -> stringResource(R.string.symbols_unit)
    "resource" -> stringResource(R.string.term_resource)
    "map" -> stringResource(R.string.symbols_map)
    "combat" -> stringResource(R.string.faq_combat)
    "town" -> stringResource(R.string.faq_town)
    "school" -> stringResource(R.string.symbols_school)
    else -> id
}
