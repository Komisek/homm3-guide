// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.boxes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cz.homm3guide.R
import cz.homm3guide.content.Cavity
import cz.homm3guide.content.Cite
import cz.homm3guide.content.ContentRepository
import cz.homm3guide.content.Tray
import cz.homm3guide.ui.GuideState
import cz.homm3guide.ui.LocalApp
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.components.Banner
import cz.homm3guide.ui.components.BannerKind
import cz.homm3guide.ui.components.CiteChips
import cz.homm3guide.ui.components.GuideIcon
import cz.homm3guide.ui.components.GuideSheet
import cz.homm3guide.ui.components.Missing
import cz.homm3guide.ui.components.NavRow
import cz.homm3guide.ui.components.ProductTags
import cz.homm3guide.ui.components.Screen
import cz.homm3guide.ui.components.SectionTitle
import cz.homm3guide.ui.components.Tag
import cz.homm3guide.ui.components.TagRow
import cz.homm3guide.ui.components.asTitle
import cz.homm3guide.ui.drawings.Drawing
import cz.homm3guide.ui.drawings.drawingText
import cz.homm3guide.ui.drawings.trayId
import cz.homm3guide.ui.nav.LocalNavigator
import cz.homm3guide.ui.nav.Route
import cz.homm3guide.ui.pictures.CutOut
import cz.homm3guide.ui.pictures.PictureHint
import cz.homm3guide.ui.pictures.PictureRow
import cz.homm3guide.ui.pictures.Shown
import cz.homm3guide.ui.pictures.fit
import cz.homm3guide.ui.pictures.isOnDevice
import cz.homm3guide.ui.pictures.shownAs
import cz.homm3guide.ui.text

/** A heading of the tray and one row of its compartments below it. */
private data class TrayRow(val group: String, val isFirst: Boolean, val cavities: List<Cavity>)

/** A tray from above, then its compartments as fields in the order of their codes. The one with the [code] is marked in both and comes first. */
@Composable
fun TrayScreen(id: String, code: String?) {
    val guide = LocalGuide.current
    val navigator = LocalNavigator.current
    val tray = guide.content.tray(id) ?: return Missing()
    val columns = columnsOf(CELL_WIDTH)
    val rows = remember(tray, columns, guide.lang) {
        tray.cavities.groupBy { guide.groupOf(it) }.flatMap { (group, cavities) ->
            cavities.chunked(columns).mapIndexed { index, row -> TrayRow(group, index == 0, row) }
        }
    }
    val unit = guide.profile.unitOfTray(id)
    var open by rememberSaveable { mutableStateOf<String?>(null) }
    val wanted = tray.cavities.firstOrNull { it.code == code }
    Screen(title = trayTitle(tray), spacing = 8) {
        item("about") {
            Column {
                if (unit != null) {
                    NavRow(text(unit.title), onClick = { navigator.open(Route.Place(unit.id)) }, subtitle = guide.profile.boxOfUnit(unit.id)?.let { text(it.title) }, icon = "tray")
                } else {
                    Text(stringResource(R.string.tray_not_in_profile), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                val map = trayId(tray.id, listOfNotNull(wanted?.code))
                val words = drawingText(map)
                Drawing(Shown(map, words), words, Modifier.padding(vertical = 6.dp), maxWidth = 640.dp)
                if (wanted != null) CavityCell(wanted, marked = true, Modifier.fillMaxWidth().padding(bottom = 6.dp)) { open = wanted.code }
                PictureHint(listOfNotNull(tray.pic))
                Text(stringResource(R.string.tray_order), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                CiteChips(listOf(Cite(tray.guide, tray.page, tray.page)))
            }
        }
        items(rows, key = { it.cavities.first().code }) { row ->
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (row.isFirst) SectionTitle(row.group)
                Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (cavity in row.cavities) CavityCell(cavity, marked = cavity.code == code, Modifier.weight(1f).fillMaxHeight()) { open = cavity.code }
                    repeat(columns - row.cavities.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
    tray.cavities.firstOrNull { it.code == open }?.let { cavity -> CavitySheet(tray, cavity) { open = null } }
}

private const val CELL_WIDTH = 104

/** How many cells of a [width] stand side by side. Larger letters need wider cells. */
@Composable
private fun columnsOf(width: Int): Int {
    val room = minOf(LocalConfiguration.current.screenWidthDp, 760) - 32
    return (room / (width * LocalDensity.current.fontScale)).toInt().coerceIn(1, 6)
}

/** The faction, or the heading of the Trays Guide. */
private fun GuideState.groupOf(cavity: Cavity): String = cavity.groupName?.get(lang) ?: faction(cavity.group).orEmpty()

@Composable
private fun CavityCell(cavity: Cavity, marked: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val muted = !LocalGuide.current.filter.fits(listOfNotNull(cavity.product))
    Surface(
        onClick = onClick,
        modifier = modifier.semantics { selected = marked },
        shape = MaterialTheme.shapes.medium,
        color = if (marked) scheme.primaryContainer else scheme.surfaceContainerLow,
        contentColor = if (marked) scheme.onPrimaryContainer else if (muted) scheme.onSurfaceVariant else scheme.onSurface,
        border = BorderStroke(if (marked) 2.dp else 1.dp, if (marked) scheme.primary else scheme.outlineVariant),
    ) {
        Column(Modifier.fillMaxWidth().heightIn(min = 72.dp).padding(8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(cavity.code, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                if (cavity.note != null) GuideIcon("question", size = 16.dp, tint = scheme.secondary, label = stringResource(R.string.tray_slip))
                GuideIcon(kindIcon(cavity.kind), size = 16.dp, tint = scheme.outline)
            }
            Text(text(cavity.name).asTitle(), style = MaterialTheme.typography.labelMedium)
            CavityThumbs(cavity)
        }
    }
}

/** The model of a compartment, or both when the guides do not say which of two Heroes stands there. Units without a picture of their model show their card. */
@Composable
private fun CavityThumbs(cavity: Cavity) {
    val pictures = LocalGuide.current.content.picturesOf(cavity).filter { isOnDevice(it) }
    if (pictures.isEmpty()) return
    val book = LocalApp.current.pictures.book
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally)) {
        for (picture in pictures) CutOut(picture, fit(book.ratio(picture) ?: 1f, if (pictures.size == 1) 80.dp else 38.dp, 56.dp))
    }
}

/** What there is to show for a compartment: its model, or the card of the unit. */
private fun ContentRepository.picturesOf(cavity: Cavity): List<String> = cavity.pics.ifEmpty { cavity.unit?.let(::unit)?.pics?.take(1).orEmpty() }

private fun kindIcon(kind: String): String = when (kind) {
    "hero" -> "helmet"
    "town" -> "town"
    "war_machine" -> "machine"
    "location_model" -> "obelisk"
    else -> "people"
}

@Composable
private fun kindName(kind: String): String = stringResource(
    when (kind) {
        "hero" -> R.string.kind_hero
        "town" -> R.string.kind_town
        "war_machine" -> R.string.kind_machine
        "location_model" -> R.string.kind_location
        else -> R.string.kind_unit
    },
)

/** What stands in a compartment. */
@Composable
private fun CavitySheet(tray: Tray, cavity: Cavity, onClose: () -> Unit) {
    val guide = LocalGuide.current
    val navigator = LocalNavigator.current
    val name = text(cavity.name)
    val other = cavity.name[guide.lang.other]
    GuideSheet("${cavity.code}: $name", onClose) {
        if (guide.settings.showOtherLanguage && other != name) Text(other.asTitle(), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        TagRow {
            Tag(kindName(cavity.kind), icon = kindIcon(cavity.kind))
            guide.groupOf(cavity).takeIf { it != cavity.product?.let(guide::product) }?.let { Tag(it) }
            ProductTags(listOfNotNull(cavity.product))
        }
        cavity.note?.let { Banner(text(it), kind = BannerKind.CAUTION, title = stringResource(R.string.tray_slip)) }
        val unit = cavity.unit?.let(guide.content::unit)
        val card = unit?.pics?.shownAs(stringResource(R.string.cavity_card_picture))
        PictureRow(cavity.pics.map { Shown(it, name) } + listOfNotNull(card), height = 150.dp, icon = "tray", showTitles = false)
        if (cavity.pics.size > 1) Text(stringResource(R.string.cavity_either), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        val map = trayId(tray.id, listOf(cavity.code))
        val words = drawingText(map)
        Drawing(Shown(map, words), words, maxWidth = 340.dp)
        cavity.unit?.let { unit ->
            Button(onClick = {
                onClose()
                navigator.open(Route.UnitCard(unit))
            }) { Text(stringResource(R.string.cavity_card)) }
        }
    }
}
