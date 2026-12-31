// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.more

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.homm3guide.R
import cz.homm3guide.content.Cite
import cz.homm3guide.content.Product
import cz.homm3guide.content.SourceDocument
import cz.homm3guide.content.SourceLink
import cz.homm3guide.data.Settings
import cz.homm3guide.engine.RulingSource
import cz.homm3guide.ui.LocalApp
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.boxes.profileTitle
import cz.homm3guide.ui.components.ChoiceChips
import cz.homm3guide.ui.components.GuideIcon
import cz.homm3guide.ui.components.NavRow
import cz.homm3guide.ui.components.Screen
import cz.homm3guide.ui.components.SectionTitle
import cz.homm3guide.ui.components.SwitchRow
import cz.homm3guide.ui.components.rememberLinkOpener
import cz.homm3guide.ui.nav.LocalNavigator
import cz.homm3guide.ui.nav.Route
import cz.homm3guide.ui.pictures.picturesInUse
import cz.homm3guide.ui.text
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/** First screen of the tab: everything about the app itself. */
@Composable
fun MoreHome() {
    val navigator = LocalNavigator.current
    Screen(title = stringResource(R.string.tab_more), isTab = true, spacing = 4) {
        item("settings") { NavRow(stringResource(R.string.settings), { navigator.open(Route.Settings) }, subtitle = stringResource(R.string.settings_about), icon = "gear") }
        item("pictures") { NavRow(stringResource(R.string.pictures), { navigator.open(Route.Pictures) }, subtitle = picturesInUse(), icon = "picture") }
        item("products") { NavRow(stringResource(R.string.products), { navigator.open(Route.Products) }, subtitle = productsInUse(), icon = "box") }
        item("rulings") { NavRow(stringResource(R.string.rulings), { navigator.open(Route.Rulings) }, subtitle = rulingsInUse(), icon = "question") }
        item("profile") { NavRow(stringResource(R.string.profile), { navigator.open(Route.Profile) }, subtitle = profileTitle(), icon = "tray") }
        item("sources") { NavRow(stringResource(R.string.sources), { navigator.open(Route.Sources) }, subtitle = stringResource(R.string.sources_subtitle), icon = "book") }
        item("about") { NavRow(stringResource(R.string.about), { navigator.open(Route.About) }, subtitle = stringResource(R.string.about_subtitle), icon = "info") }
        item("attribution") {
            Text(stringResource(R.string.attribution_translated), Modifier.padding(top = 16.dp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** "7 of 12", or that nothing was chosen yet. */
@Composable
fun productsInUse(): String {
    val guide = LocalGuide.current
    val owned = guide.settings.owned.size
    return if (owned == 0) stringResource(R.string.products_not_chosen) else stringResource(R.string.products_owned, "$owned", "${guide.content.products.size}")
}

/** How many open points the table has decided for itself. */
@Composable
fun rulingsInUse(): String {
    val changed = LocalGuide.current.rulings.all().count { it.source == RulingSource.TABLE }
    return if (changed == 0) stringResource(R.string.rulings_unchanged) else stringResource(R.string.rulings_changed, "$changed")
}

enum class Ownership(val label: Int) { YES(R.string.owned_yes), NO(R.string.owned_no), UNCLEAR(R.string.owned_unclear) }

fun Settings.ownership(product: String): Ownership = when (product) {
    in owned -> Ownership.YES
    in unconfirmed -> Ownership.UNCLEAR
    else -> Ownership.NO
}

fun Settings.with(product: String, state: Ownership): Settings = copy(
    owned = if (state == Ownership.YES) owned + product else owned - product,
    unconfirmed = if (state == Ownership.UNCLEAR) unconfirmed + product else unconfirmed - product,
    welcomeDone = true,
)

/** Which products are in the collection. Everything else is only marked, never hidden. */
@Composable
fun ProductsScreen() {
    val app = LocalApp.current
    val guide = LocalGuide.current
    val products = guide.content.products
    val change = { next: (Settings) -> Settings -> app.launch { settings.update(next) } }
    // A product without a place in the two storage boxes was sold on its own.
    val (boxed, apart) = products.partition { it.exampleBox != null }
    Screen(title = stringResource(R.string.products), spacing = 4) {
        item("about") { Text(stringResource(R.string.products_about), style = MaterialTheme.typography.bodyLarge) }
        item("quick") {
            Column {
                SectionTitle(stringResource(R.string.products_quick))
                PresetChips(guide.settings, products) { preset -> change { it.with(preset, products) } }
            }
        }
        for ((wave, title) in listOf(1 to R.string.products_wave_1, 2 to R.string.products_wave_2)) {
            item("wave/$wave") { SectionTitle(stringResource(title)) }
            items(boxed.filter { it.wave == wave }, key = { it.id }) { product ->
                val state = guide.settings.ownership(product.id)
                SwitchRow(
                    title = text(product.name),
                    checked = state == Ownership.YES,
                    onChange = { owned -> change { it.with(product.id, if (owned) Ownership.YES else Ownership.NO) } },
                    subtitle = text(product.about),
                )
            }
        }
        if (apart.isNotEmpty()) item("apart") { SectionTitle(stringResource(R.string.products_apart)) }
        items(apart, key = { it.id }) { product -> ApartProduct(product, guide.settings.ownership(product.id).takeIf { guide.settings.owned.isNotEmpty() }) { state -> change { it.with(product.id, state) } } }
        if (guide.settings.owned.isNotEmpty()) {
            item("clear") { TextButton(onClick = { change { it.copy(owned = emptySet(), unconfirmed = emptySet()) } }) { Text(stringResource(R.string.products_clear)) } }
        }
    }
}

@Composable
private fun ApartProduct(product: Product, state: Ownership?, onChange: (Ownership) -> Unit) {
    Column(Modifier.padding(horizontal = 4.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(text(product.name), style = MaterialTheme.typography.bodyLarge)
        Text(text(product.about), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        ChoiceChips(Ownership.entries, state, { stringResource(it.label) }, { choice -> choice?.let(onChange) })
        Text(stringResource(R.string.owned_unclear_note), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private val DOCUMENT_KINDS = listOf(
    "rules" to R.string.sources_rules,
    "clarifications" to R.string.sources_clarifications,
    "mission_book" to R.string.sources_mission_books,
    "content_guide" to R.string.sources_content_guides,
    "tray_guide" to R.string.sources_tray_guides,
)

/** Every official document behind the content, then pages by players in a block of their own. */
@Composable
fun SourcesScreen() {
    val sources = LocalGuide.current.content.sources
    Screen(title = stringResource(R.string.sources), spacing = 4) {
        item("about") {
            Column {
                Text(stringResource(R.string.sources_about), style = MaterialTheme.typography.bodyLarge)
                Text(stringResource(R.string.sources_checked, longDate(sources.checked)), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        for ((kind, title) in DOCUMENT_KINDS) {
            item("kind/$kind") { SectionTitle(stringResource(title)) }
            items(sources.documents.filter { it.kind == kind }, key = { "document/${it.id}" }) { DocumentRow(it) }
        }
        val (official, community) = sources.links.partition { it.kind == "official" }
        links(R.string.sources_publisher, null, official)
        links(R.string.sources_community, R.string.sources_community_note, community)
    }
}

private fun LazyListScope.links(title: Int, note: Int?, links: List<SourceLink>) {
    item("links/$title") {
        Column {
            SectionTitle(stringResource(title))
            if (note != null) Text(stringResource(note), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    items(links, key = { "link/${it.id}" }) { WebRow(text(it.title), it.url) }
}

@Composable
private fun DocumentRow(document: SourceDocument) {
    val navigator = LocalNavigator.current
    val pages = pluralStringResource(R.plurals.source_pages, document.pages, document.pages)
    val languages = stringResource(if (document.urlCs != null) R.string.source_languages else R.string.source_only_english)
    NavRow(text(document.title), onClick = { navigator.open(Cite(document.id, 1, 1)) }, subtitle = "$pages · $languages", icon = "book")
}

/** A page on the internet. It opens in the browser of the user. */
@Composable
fun WebRow(title: String, url: String) {
    val open = rememberLinkOpener()
    NavRow(title, onClick = { open(url) }, subtitle = url.substringAfter("://").removeSuffix("/"), trailing = { GuideIcon("link", tint = MaterialTheme.colorScheme.primary, size = 20.dp) })
}

/** An ISO date in the words of the user, for example "30 December 2026". */
@Composable
fun longDate(iso: String): String = LocalDate.parse(iso).format(DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG).withLocale(LocalConfiguration.current.locales[0]))
