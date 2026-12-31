// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.boxes

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import cz.homm3guide.R
import cz.homm3guide.content.Cite
import cz.homm3guide.content.ComponentIssue
import cz.homm3guide.content.ComponentItem
import cz.homm3guide.content.ComponentSection
import cz.homm3guide.content.Confidence
import cz.homm3guide.content.StorageFamily
import cz.homm3guide.engine.PlannedPlace
import cz.homm3guide.ui.GuideState
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.components.Banner
import cz.homm3guide.ui.components.BannerKind
import cz.homm3guide.ui.components.CiteChips
import cz.homm3guide.ui.components.EmptyNote
import cz.homm3guide.ui.components.Expandable
import cz.homm3guide.ui.components.Fact
import cz.homm3guide.ui.components.GuideIcon
import cz.homm3guide.ui.components.IconBadge
import cz.homm3guide.ui.components.Missing
import cz.homm3guide.ui.components.NavRow
import cz.homm3guide.ui.components.NotOwnedTag
import cz.homm3guide.ui.components.Panel
import cz.homm3guide.ui.components.ProductTags
import cz.homm3guide.ui.components.Screen
import cz.homm3guide.ui.components.SectionTitle
import cz.homm3guide.ui.components.TagRow
import cz.homm3guide.ui.components.asTitle
import cz.homm3guide.ui.components.rememberCatalogue
import cz.homm3guide.ui.nav.LocalNavigator
import cz.homm3guide.ui.nav.Route
import cz.homm3guide.ui.pictures.PictureHint
import cz.homm3guide.ui.pictures.PictureRow
import cz.homm3guide.ui.pictures.Shown
import cz.homm3guide.ui.pictures.Thumb
import cz.homm3guide.ui.pictures.shownAs
import cz.homm3guide.ui.text

/** The places of a family for all products or for one, ready to be shown. */
fun GuideState.placesOf(family: String, products: List<String>? = null): List<PlannedPlace> {
    val found = if (products == null) profile.family(family) else profile.places(family, products)
    return found.map { PlannedPlace(it, it.units.mapNotNull(profile::unit)) }
}

/** A family of components, for example the dice: where they are, how they look, and what the Content Guides list. */
@Composable
fun ComponentScreen(family: String) {
    val guide = LocalGuide.current
    val navigator = LocalNavigator.current
    val kind = guide.profile.kind(family) ?: return Missing()
    val entries = guide.profile.family(family)
    val catalogue = rememberCatalogue()
    val products = catalogue?.of(family).orEmpty()
    var recording by rememberSaveable { mutableStateOf(false) }
    Screen(title = text(kind.name)) {
        guide.content.figures["family/$family"]?.let { figures -> item("figures") { PictureRow(figures.map { Shown(it.pic, text(it.title)) }, height = 120.dp, icon = familyIcon(family), showTitles = true) } }
        kind.recognise?.let { item("recognise") { Fact(stringResource(R.string.component_recognise), text(it).asTitle()) } }
        item("places") { SectionTitle(stringResource(R.string.component_places)) }
        items(entries.size, key = { "place/$it" }) { index ->
            EntryCard(entries[index], showTitle = entries.size > 1 || entries[index].title != kind.name, general = kind.recognise?.let { text(it) })
        }
        item("record") {
            val known = guide.data.places.any { it.family == family }
            OutlinedButton(onClick = { recording = true }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(if (known) R.string.place_change else R.string.place_record)) }
        }
        if (products.isNotEmpty()) {
            item("parts") {
                Column {
                    SectionTitle(stringResource(R.string.component_parts))
                    Text(stringResource(R.string.component_parts_note), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            items(products, key = { "product/${it.product}" }) { product ->
                val pieces = product.sections.sumOf { it.pieces ?: 0 }
                val owned = stringResource(R.string.not_owned).takeIf { !guide.filter.fits(listOf(product.product)) }
                Expandable(
                    title = guide.product(product.product),
                    key = "product/${product.product}",
                    subtitle = listOfNotNull(pluralStringResource(R.plurals.pieces, pieces, pieces), owned).joinToString(" · "),
                    open = products.size == 1,
                ) {
                    for (section in product.sections) SectionRow(section, icon = false) { navigator.open(Route.CatalogueSection(section.id)) }
                }
            }
        }
    }
    if (recording) RecordPlaceSheet(family) { recording = false }
}

@Composable
private fun EntryCard(entry: StorageFamily, showTitle: Boolean, general: String?) {
    val profile = LocalGuide.current.profile
    val navigator = LocalNavigator.current
    Panel {
        if (showTitle) Text(text(entry.title).asTitle(), style = MaterialTheme.typography.titleSmall)
        if (entry.box == null && entry.confidence == Confidence.UNKNOWN) {
            Text(stringResource(R.string.component_no_place), style = MaterialTheme.typography.bodyMedium)
        } else {
            val box = profile.box(entry.box)
            val how = confidenceName(entry.confidence)
            for (unit in entry.units.mapNotNull(profile::unit)) {
                NavRow(text(unit.title), onClick = { navigator.open(Route.Place(unit.id)) }, subtitle = listOfNotNull(box?.let { text(it.title) }, how).joinToString(" · "), icon = "box")
            }
            if (entry.units.isEmpty() && box != null) {
                NavRow(text(box.title), onClick = { navigator.open(Route.Box(box.id)) }, subtitle = stringResource(R.string.place_unknown), icon = "box", muted = true)
            }
        }
        entry.recognise?.let { text(it) }?.takeIf { it != general }?.let { Fact(stringResource(R.string.component_recognise), it.asTitle()) }
        entry.note?.let { Text(text(it), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}

/** One heading of a Content Guide in a list. */
@Composable
private fun SectionRow(section: ComponentSection, icon: Boolean = true, onClick: () -> Unit) {
    val pieces = section.pieces?.let { pluralStringResource(R.plurals.pieces, it, it) } ?: stringResource(R.string.catalogue_no_count)
    val lines = section.items.size.takeIf { it > 1 && it != section.pieces }?.let { pluralStringResource(R.plurals.catalogue_lines, it, it) }
    NavRow(
        title = text(section.title),
        onClick = onClick,
        subtitle = listOfNotNull(pieces, lines).joinToString(" · "),
        leading = {
            val first = section.items.firstNotNullOfOrNull { it.pics.firstOrNull() }?.let { Shown(it, text(section.title)) }
            Thumb(first ?: familyPicture(section.family), familyIcon(section.family), width = 52.dp, height = 52.dp) { if (icon) IconBadge(familyIcon(section.family)) }
        },
        trailing = if (section.agree) null else ({ GuideIcon("question", label = stringResource(R.string.catalogue_differ)) }),
    )
}

/** What the official Content Guides list, product by product. */
@Composable
fun CatalogueScreen() {
    val guide = LocalGuide.current
    val navigator = LocalNavigator.current
    val catalogue = rememberCatalogue()
    val products = guide.content.products
    var chosen by rememberSaveable { mutableStateOf<String?>(null) }
    val product = products.firstOrNull { it.id == chosen } ?: products.firstOrNull { it.id in guide.owned } ?: products.first()
    Screen(
        title = stringResource(R.string.catalogue),
        spacing = 4,
        header = {
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (option in products) FilterChip(option.id == product.id, { chosen = option.id }, { Text(text(option.short)) })
            }
        },
    ) {
        item("about") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(stringResource(R.string.catalogue_about), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                SectionTitle(text(product.name))
                NotOwnedTag(products = listOf(product.id))
                CiteChips(listOf(Cite(product.guide, 1, 1)))
                if (catalogue != null) PictureHint(catalogue.products.first { it.product == product.id }.sections.mapNotNull { section -> section.items.firstOrNull { it.pics.isNotEmpty() }?.pics?.first() })
            }
        }
        if (catalogue != null) {
            items(catalogue.products.first { it.product == product.id }.sections, key = { it.id }) { section ->
                SectionRow(section) { navigator.open(Route.CatalogueSection(section.id)) }
            }
            slips(catalogue.issues.filter { it.product == product.id })
        }
    }
}

/** Where a guide is wrong about its own content. */
private fun LazyListScope.slips(issues: List<ComponentIssue>) {
    if (issues.isEmpty()) return
    item("slips") { SectionTitle(stringResource(R.string.catalogue_slips)) }
    items(issues.size, key = { "slip/$it" }) { index ->
        Banner(text(issues[index].text), Modifier.padding(bottom = 8.dp), BannerKind.CAUTION, title = stringResource(R.string.page_short, "${issues[index].page}").asTitle())
    }
}

/** One heading of a Content Guide with every line below it. */
@Composable
fun SectionScreen(id: String) {
    val guide = LocalGuide.current
    val navigator = LocalNavigator.current
    val catalogue = rememberCatalogue() ?: return Screen(title = stringResource(R.string.catalogue)) {}
    val section = guide.content.componentSection(id) ?: return Missing()
    Screen(title = text(section.title), spacing = 8) {
        item("about") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                TagRow { ProductTags(listOf(section.product)) }
                if (section.agree) {
                    section.pieces?.let { Text(pluralStringResource(R.plurals.pieces, it, it), style = MaterialTheme.typography.titleMedium) }
                } else {
                    Banner(
                        listOfNotNull(section.total?.let { stringResource(R.string.catalogue_printed, "$it") }, section.sum?.let { stringResource(R.string.catalogue_listed, "$it") }).joinToString(" · ").asTitle(),
                        kind = BannerKind.CAUTION,
                        title = stringResource(R.string.catalogue_differ),
                    )
                }
                section.size?.let { Fact(stringResource(R.string.catalogue_size), it) }
                PictureHint(section.items.mapNotNull { it.pics.firstOrNull() })
            }
        }
        slips(catalogue.issues(section))
        item("places") { SectionTitle(stringResource(R.string.component_places)) }
        items(section.families, key = { "family/$it" }) { family ->
            Panel {
                val kind = guide.profile.kind(family)
                NavRow(kind?.let { text(it.name) } ?: family, onClick = { navigator.open(Route.Component(family)) }, leading = { FamilyThumb(family) })
                PlaceLines(guide.placesOf(family, listOf(section.product)), family)
            }
        }
        if (section.items.isNotEmpty()) item("list") { SectionTitle(stringResource(R.string.catalogue_list)) }
        val pictures = section.items.flatMap { item -> item.pics.map { Shown(it, item.name[guide.lang].asTitle()) } }
        items(section.items.size, key = { "item/$it" }) { index ->
            ItemLine(section.items[index], pictures, familyIcon(section.items[index].family ?: section.family), showPage = section.cites.singleOrNull()?.let { cite -> cite.first == cite.last } != true)
        }
        if (section.items.isEmpty() && section.pieces == null) item("empty") { EmptyNote(stringResource(R.string.catalogue_no_count)) }
        item("cites") {
            SectionTitle(stringResource(R.string.sources_of_text))
            CiteChips(section.cites)
        }
    }
}

/** A part with its number. The [pictures] of the whole section follow the enlarged one. */
@Composable
private fun ItemLine(item: ComponentItem, pictures: List<Shown>, icon: String, showPage: Boolean) {
    val guide = LocalGuide.current
    val name = text(item.name)
    Row(Modifier.fillMaxWidth().heightIn(min = 32.dp).semantics(mergeDescendants = true) {}, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(item.count?.let { "$it×" } ?: "–", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.widthIn(min = 36.dp))
        Thumb(item.pics.shownAs(name.asTitle()), icon, width = 64.dp, height = 64.dp, list = pictures) {}
        Column(Modifier.weight(1f)) {
            Text(name.asTitle(), style = MaterialTheme.typography.bodyLarge)
            // The printed name helps with the English cards on the table.
            if (guide.settings.showOtherLanguage && item.name.en != name) Text(item.name.en, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (showPage && item.page != null) Text(stringResource(R.string.page_short, "${item.page}"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
