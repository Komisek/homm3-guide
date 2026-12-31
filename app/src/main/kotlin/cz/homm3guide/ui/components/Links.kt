// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.components

import androidx.activity.ComponentActivity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import cz.homm3guide.R
import cz.homm3guide.content.Link
import cz.homm3guide.content.RuleStatus
import cz.homm3guide.engine.RulingSource
import cz.homm3guide.engine.RulingState
import cz.homm3guide.ui.GuideState
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.nav.LocalNavigator
import cz.homm3guide.ui.nav.Route
import cz.homm3guide.ui.pictures.SmallToken
import cz.homm3guide.ui.text

/** The activity behind the screens, for the few things that need one. */
@Composable
fun currentActivity(): ComponentActivity? = LocalContext.current as? ComponentActivity

/** What a link of the content leads to: an icon and a title. Null when the target does not exist. */
@Composable
fun linkLabel(link: Link): Pair<String, String>? {
    val content = LocalGuide.current.content
    return when (link.kind) {
        Link.ARTICLE -> content.article(link.target)?.let { "book" to text(it.title) }
        Link.RULING -> content.ruling(link.target)?.let { "faq" to "${it.id}: ${text(it.title)}" }
        Link.FAQ -> content.faqEntry(link.target)?.let { "faq" to text(it.q ?: it.a) }
        Link.LOCATION -> content.location(link.target)?.let { it.icon to text(it.name) }
        Link.SCREEN -> when (link.target) {
            "symbols" -> "star-circle" to stringResource(R.string.symbols)
            "locations" -> "map" to stringResource(R.string.locations)
            "units" -> "people" to stringResource(R.string.units)
            "towns" -> "town" to stringResource(R.string.towns)
            "tiles" -> "tiles" to stringResource(R.string.map_tiles)
            "campaigns" -> "campaign" to stringResource(R.string.campaigns)
            "heroes" -> "helmet" to stringResource(R.string.heroes)
            "tutorial" -> "flag" to stringResource(R.string.tutorial)
            "glossary" -> "letters" to stringResource(R.string.glossary)
            "scenarios" -> "map" to stringResource(R.string.tab_scenarios)
            else -> null
        }
        else -> null
    }
}

@Composable
fun LinkRow(link: Link, modifier: Modifier = Modifier) {
    val (icon, title) = linkLabel(link) ?: return
    val navigator = LocalNavigator.current
    NavRow(title, onClick = { navigator.open(link) }, modifier = modifier, icon = icon)
}

/** The section "Related" at the end of a screen. */
fun LazyListScope.relatedLinks(links: List<Link>) {
    if (links.isEmpty()) return
    item("related") { SectionTitle(stringResource(R.string.related)) }
    items(links.size, key = { "related/${links[it]}" }) { LinkRow(links[it]) }
}

/** An open point of the rules, with the reading that is in force at this table. */
@Composable
fun RulingCard(id: String, modifier: Modifier = Modifier) {
    val state = LocalGuide.current.rulings.state(id) ?: return
    val navigator = LocalNavigator.current
    Banner(
        text = rulingReading(state),
        modifier = modifier,
        kind = BannerKind.RULING,
        title = "${state.ruling.id}: ${text(state.ruling.title)}",
        onClick = { navigator.open(Route.Ruling(id)) },
    ) {
        Text(rulingSource(state), style = MaterialTheme.typography.labelMedium)
    }
}

/** The reading in force in words. */
@Composable
fun rulingReading(state: RulingState): String =
    listOfNotNull(state.option?.let { text(it.t) }, state.ownText).joinToString(" ").ifEmpty { text(state.ruling.short) }

/** Who says so: never leaves the impression that a choice of the table is official. */
@Composable
fun rulingSource(state: RulingState): String = when (state.source) {
    RulingSource.TABLE -> stringResource(R.string.ruling_from_table)
    RulingSource.PROPOSED -> stringResource(R.string.ruling_proposed)
    RulingSource.OPEN -> stringResource(R.string.ruling_open)
    RulingSource.TEXT -> stringResource(statusTitle(state.ruling.status) ?: R.string.status_official)
}

fun statusTitle(status: RuleStatus): Int? = when (status) {
    RuleStatus.OFFICIAL -> null
    RuleStatus.LATER_TEXT -> R.string.status_later
    RuleStatus.CONFLICT -> R.string.status_conflict
    RuleStatus.UNDEFINED -> R.string.status_undefined
    RuleStatus.SCENARIO_SLIP -> R.string.status_slip
    RuleStatus.OUR_READING -> R.string.status_our_reading
}

fun statusText(status: RuleStatus): Int? = when (status) {
    RuleStatus.OFFICIAL -> null
    RuleStatus.LATER_TEXT -> R.string.status_later_text
    RuleStatus.CONFLICT -> R.string.status_conflict_text
    RuleStatus.UNDEFINED -> R.string.status_undefined_text
    RuleStatus.SCENARIO_SLIP -> R.string.status_slip_text
    RuleStatus.OUR_READING -> R.string.status_our_reading_text
}

/** Tells how sure a rule is. Ordinary rules show nothing. */
@Composable
fun StatusBanner(status: RuleStatus, modifier: Modifier = Modifier) {
    val title = statusTitle(status) ?: return
    Banner(stringResource(statusText(status) ?: return), modifier, BannerKind.INFO, stringResource(title))
}

/** Marks content of products that are not in the collection. It is never hidden, only marked. */
@Composable
fun NotOwnedTag(guide: GuideState = LocalGuide.current, products: List<String>) {
    if (!guide.filter.fits(products)) Tag(stringResource(R.string.not_owned))
}

/** The products that a rule or a component belongs to. The Core Game goes without saying. */
@Composable
fun ProductTags(products: List<String>) {
    val guide = LocalGuide.current
    for (product in products) Tag(guide.product(product), icon = "box")
    NotOwnedTag(guide, products)
}

/** An entrance, perhaps with a second line. The [token] is a small picture in front of that line, when it is on the device. A [muted] tile still opens. */
data class GridTile(val icon: String, val title: String, val subtitle: String? = null, val token: String? = null, val muted: Boolean = false, val onClick: () -> Unit)

/** Entrances side by side, two in a row where their names fit. Tiles of one row are equally high. */
@Composable
fun TileGrid(tiles: List<GridTile>, modifier: Modifier = Modifier) {
    val columns = if (lineWidth() < VERY_SHORT_LINE) 1 else 2
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        for (row in tiles.chunked(columns)) {
            Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                for (tile in row) TileCard(tile, Modifier.weight(1f).fillMaxHeight())
                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun TileCard(tile: GridTile, modifier: Modifier) {
    Card(
        onClick = tile.onClick,
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
    ) {
        Row(
            Modifier.fillMaxSize().heightIn(min = 60.dp).padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            GuideIcon(tile.icon, tint = if (tile.muted) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.primary)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(tile.title, style = MaterialTheme.typography.titleSmall, color = if (tile.muted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface)
                if (tile.subtitle != null) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        tile.token?.let { SmallToken(it) }
                        Text(tile.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

/** A search field that filters the list below it. With [opensKeyboard] one can type at once when the page opens with an empty field. */
@Composable
fun FilterField(value: String, onChange: (String) -> Unit, label: String, modifier: Modifier = Modifier, opensKeyboard: Boolean = false) {
    val manager = LocalFocusManager.current
    val focus = remember { FocusRequester() }
    // This belongs next to the field. The header of a page is composed later than the page, so a page could ask for the focus too early and crash.
    if (opensKeyboard) LaunchedEffect(Unit) { if (value.isEmpty()) focus.requestFocus() }
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        modifier = modifier.fillMaxWidth().focusRequester(focus),
        placeholder = { Text(label) },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        trailingIcon = {
            if (value.isNotEmpty()) {
                IconButton(onClick = { onChange("") }) { Icon(Icons.Filled.Clear, contentDescription = stringResource(R.string.clear)) }
            }
        },
        singleLine = true,
        shape = MaterialTheme.shapes.large,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { manager.clearFocus() }),
    )
}

/** For a link that leads nowhere, for example after an update removed the entry. */
@Composable
fun Missing() {
    Screen(title = stringResource(R.string.missing_title)) {
        item { EmptyNote(stringResource(R.string.missing_text)) }
    }
}
