// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.homm3guide.R
import cz.homm3guide.content.TextNormalizer

/** True when every word of the query begins a word of the texts. Case and diacritics do not matter. */
fun containsWords(query: String, vararg texts: String?): Boolean {
    val wanted = TextNormalizer.fold(query).split(' ').filter { it.isNotEmpty() }
    if (wanted.isEmpty()) return true
    val folded = texts.filterNotNull().joinToString(" ", prefix = " ") { TextNormalizer.fold(it) }
    return wanted.all { word -> folded.contains(" $word") || folded.contains("-$word") || folded.contains("($word") || folded.contains("„$word") }
}

/** One row of chips that scrolls sideways. The first chip, "All", takes the filter away. */
@Composable
fun <T> FilterChips(options: List<T>, selected: T?, label: @Composable (T) -> String, onSelect: (T?) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected == null, { onSelect(null) }, { Text(stringResource(R.string.all)) })
        for (option in options) {
            FilterChip(option == selected, { onSelect(if (option == selected) null else option) }, { Text(label(option)) })
        }
    }
}
