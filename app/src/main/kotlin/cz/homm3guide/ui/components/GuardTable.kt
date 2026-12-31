// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import cz.homm3guide.content.GuideTable
import cz.homm3guide.content.Tier
import cz.homm3guide.engine.Difficulty
import cz.homm3guide.engine.RuleTables
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.text

/** The id of the table that says which guards a field has. */
internal const val GUARD_TABLE = "field-difficulty"

/**
 * The guards of a field as one star for each card to draw. In words the table would be five times as long. Screen readers get the words of
 * the content.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun GuardTable(table: GuideTable, modifier: Modifier = Modifier, highlight: Int? = null) {
    val scheme = MaterialTheme.colorScheme
    val engine = LocalGuide.current.content.engine
    val rules = remember(engine) { RuleTables(engine) }
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(text(table.title), style = MaterialTheme.typography.titleSmall, modifier = Modifier.semantics { heading() })
        Column(Modifier.fillMaxWidth().clip(MaterialTheme.shapes.small).background(scheme.surfaceContainerLow)) {
            Row(Modifier.fillMaxWidth().background(scheme.primaryContainer).padding(8.dp)) {
                table.columns.forEachIndexed { index, column ->
                    Text(text(column), Modifier.weight(if (index == 0) FIRST else 1f), style = MaterialTheme.typography.labelMedium, color = scheme.onPrimaryContainer, textAlign = if (index == 0) TextAlign.Start else TextAlign.Center)
                }
            }
            table.rows.forEachIndexed { index, row ->
                if (index > 0) HorizontalDivider(color = scheme.outlineVariant)
                Row(
                    Modifier.fillMaxWidth().background(if (index == highlight) scheme.secondaryContainer else scheme.surfaceContainerLow).padding(horizontal = 8.dp, vertical = 9.dp).semantics(mergeDescendants = true) {},
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(text(row.first()), Modifier.weight(FIRST), style = MaterialTheme.typography.titleSmall)
                    Difficulty.entries.forEachIndexed { column, difficulty ->
                        val words = "${text(table.columns[column + 1])}: ${text(row[column + 1])}"
                        FlowRow(Modifier.weight(1f).clearAndSetSemantics { contentDescription = words }, horizontalArrangement = Arrangement.Center) {
                            for ((tier, count) in rules.guards(index + 1, difficulty)) repeat(count) { TierStar(tier, size = 18.dp) }
                        }
                    }
                }
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            for (tier in Tier.entries) {
                Row(Modifier.clearAndSetSemantics {}, horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    TierStar(tier, size = 18.dp)
                    Text(stringResource(tierName(tier)), style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
                }
            }
        }
        if (table.cites.isNotEmpty()) CiteChips(table.cites)
    }
}

/** The room of the first column, which holds only a numeral, against that of the others. */
private const val FIRST = 0.72f
