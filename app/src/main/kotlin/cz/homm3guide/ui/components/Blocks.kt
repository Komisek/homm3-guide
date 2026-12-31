// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import cz.homm3guide.content.Block
import cz.homm3guide.content.BlockKind
import cz.homm3guide.content.Cite
import cz.homm3guide.content.GuideTable
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.drawings.Diagram
import cz.homm3guide.ui.nav.LocalNavigator
import cz.homm3guide.ui.text

/** Turns the marks for bold print into real bold print. */
fun richText(text: String): AnnotatedString = buildAnnotatedString { appendRich(text) }

private fun AnnotatedString.Builder.appendRich(text: String) {
    text.split("**").forEachIndexed { index, part ->
        if (index % 2 == 1) withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append(part) } else append(part)
    }
}

/** A text followed by small links to its sources. */
@Composable
fun CitedText(value: String, cites: List<Cite>, modifier: Modifier = Modifier, style: TextStyle = MaterialTheme.typography.bodyLarge) {
    if (cites.isEmpty()) {
        Text(richText(value), modifier, style = style)
        return
    }
    val navigator = LocalNavigator.current
    val names = cites.map { it to citeName(it) }
    val color = MaterialTheme.colorScheme.primary
    val linked = buildAnnotatedString {
        appendRich(value)
        for ((cite, name) in names) {
            append(" ")
            withLink(
                LinkAnnotation.Clickable(
                    tag = cite.toString(),
                    styles = TextLinkStyles(SpanStyle(color = color, fontSize = 0.78.em, fontWeight = FontWeight.Medium)),
                    linkInteractionListener = { navigator.open(cite) },
                ),
            ) {
                // No line break inside one reference.
                append("[" + name.replace(' ', '\u00A0') + "]")
            }
        }
    }
    Text(linked, modifier, style = style)
}

/** Draws the blocks of an article, a location, a storage unit and so on, one below the other. */
@Composable
fun BlockList(blocks: List<Block>, modifier: Modifier = Modifier, showCites: Boolean = true) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        for (block in blocks) BlockView(block, showCites = showCites)
    }
}

@Composable
fun BlockView(block: Block, modifier: Modifier = Modifier, showCites: Boolean = true) {
    val value = block.t?.let { text(it) }.orEmpty()
    val cites = if (showCites) block.c else emptyList()
    when (block.k) {
        BlockKind.SUMMARY -> CitedText(value, cites, modifier, MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium))
        BlockKind.PARAGRAPH -> CitedText(value, cites, modifier)
        BlockKind.BULLET -> Bullet(value, modifier, cites)
        BlockKind.HEADING -> Text(value, modifier.padding(top = 8.dp).semantics { heading() }, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        BlockKind.CAUTION -> Banner("", modifier, BannerKind.CAUTION) { CitedText(value, cites, style = MaterialTheme.typography.bodyMedium) }
        BlockKind.STEP -> NumberedLine(block.n ?: 0, modifier) { CitedText(value, cites) }
        BlockKind.TABLE -> block.id?.let(LocalGuide.current.content::table)?.let { TableView(it, modifier) }
        BlockKind.DIAGRAM -> block.id?.let { Diagram(it, modifier) }
    }
}

@Composable
fun Bullet(value: String, modifier: Modifier = Modifier, cites: List<Cite> = emptyList(), style: TextStyle = MaterialTheme.typography.bodyLarge) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(Modifier.padding(top = 10.dp, start = 2.dp).size(6.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
        CitedText(value, cites, Modifier.weight(1f), style)
    }
}

@Composable
fun NumberedLine(number: Int, modifier: Modifier = Modifier, strong: Boolean = false, content: @Composable () -> Unit) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        NumberBadge(number, strong = strong)
        Box(Modifier.weight(1f).padding(top = 1.dp)) { content() }
    }
}

/** A number in a circle. [strong] is for coloured cards, where the soft colour would not be seen. */
@Composable
fun NumberBadge(number: Int, modifier: Modifier = Modifier, strong: Boolean = false) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier.defaultMinSize(26.dp, 26.dp).clip(CircleShape).background(if (strong) scheme.primary else scheme.primaryContainer).padding(horizontal = 5.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text("$number", style = MaterialTheme.typography.labelLarge, color = if (strong) scheme.onPrimary else scheme.onPrimaryContainer)
    }
}

/** A table of the Rulebook. The first column names the row. */
@Composable
fun TableView(table: GuideTable, modifier: Modifier = Modifier, highlight: Int? = null) {
    // Sentences do not fit into four columns side by side, and on a short line not even words do. Such a table is read row by row.
    val sentences = (1..table.columns.lastIndex).count { column -> table.rows.any { text(it[column]).length > 20 } }
    val isShort = lineWidth() < SHORT_LINE && table.columns.size > 2
    if (sentences > 1 || isShort) RowByRow(table, modifier, highlight) else Grid(table, modifier, highlight)
}

@Composable
private fun RowByRow(table: GuideTable, modifier: Modifier, highlight: Int?) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(text(table.title), style = MaterialTheme.typography.titleSmall, modifier = Modifier.semantics { heading() })
        table.rows.forEachIndexed { index, row ->
            Panel(color = if (index == highlight) MaterialTheme.colorScheme.secondaryContainer else null) {
                Text(text(row.first()), style = MaterialTheme.typography.titleSmall)
                for (column in 1..row.lastIndex) Fact(text(table.columns[column]), text(row[column]))
            }
        }
        if (table.cites.isNotEmpty()) CiteChips(table.cites)
    }
}

@Composable
private fun Grid(table: GuideTable, modifier: Modifier, highlight: Int?) {
    val scheme = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(text(table.title), style = MaterialTheme.typography.titleSmall, modifier = Modifier.semantics { heading() })
        Column(Modifier.fillMaxWidth().clip(MaterialTheme.shapes.small).background(scheme.surfaceContainerLow)) {
            // A long first column (sentences) gets more room than a short one (numbers).
            val wide = table.rows.maxOf { text(it.first()).length } > 24
            fun weight(column: Int) = if (column > 0) 1f else if (wide) 3.2f else 1f
            Row(Modifier.fillMaxWidth().background(scheme.primaryContainer).padding(horizontal = 8.dp, vertical = 8.dp)) {
                table.columns.forEachIndexed { index, column ->
                    Text(
                        text(column),
                        Modifier.weight(weight(index)).padding(horizontal = 3.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = scheme.onPrimaryContainer,
                        textAlign = if (index == 0) TextAlign.Start else TextAlign.Center,
                    )
                }
            }
            table.rows.forEachIndexed { index, row ->
                if (index > 0) HorizontalDivider(color = scheme.outlineVariant)
                Row(
                    Modifier.fillMaxWidth().background(if (index == highlight) scheme.secondaryContainer else scheme.surfaceContainerLow)
                        .padding(horizontal = 8.dp, vertical = 7.dp).semantics(mergeDescendants = true) {},
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    row.forEachIndexed { column, cell ->
                        Text(
                            richText(text(cell)),
                            Modifier.weight(weight(column)).padding(horizontal = 3.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (column == 0) FontWeight.Medium else null,
                            textAlign = if (column == 0) TextAlign.Start else TextAlign.Center,
                        )
                    }
                }
            }
        }
        if (table.cites.isNotEmpty()) CiteChips(table.cites)
    }
}
