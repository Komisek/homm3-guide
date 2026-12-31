// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.pictures

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import cz.homm3guide.R
import cz.homm3guide.content.KitPart
import cz.homm3guide.content.drawnBack
import cz.homm3guide.ui.LocalApp
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.boxes.familyIcon
import cz.homm3guide.ui.drawings.TileSign
import cz.homm3guide.ui.nav.LocalNavigator
import cz.homm3guide.ui.nav.Navigator
import cz.homm3guide.ui.text

/** A part as it is shown: its picture, its name with the number, and whether the picture is on the device. */
private class Piece(val shown: Shown, val name: String, val count: Int?, val isThere: Boolean, val ratio: Float)

@Composable
private fun piece(part: KitPart): Piece {
    val name = text(part.name)
    val book = LocalApp.current.pictures.book
    val other = part.instead
    // The other side of the same card is better than nothing, but it has to say so.
    val isOther = other != null && !isOnDevice(part.pic) && isOnDevice(other)
    val pic = if (isOther) other!! else part.pic
    val full = if (isOther) name + " " + stringResource(R.string.part_other_side) else name
    return Piece(Shown(pic, numbered(part.count, full)), full, part.count, isOther || isOnDevice(part.pic), book.ratio(pic) ?: 1f)
}

private fun numbered(count: Int?, name: String) = if (count == null) name else "$count× $name"

/**
 * Parts to take, each with its picture, number and name. A few parts have a name each. Many stand close together with all names
 * below, and of a whole set only the first ones are shown. A tap enlarges a picture and leads to all others. Parts without a picture
 * on the device have a stand-in, or only their name when there are many.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PartPictures(parts: List<KitPart>, family: String, modifier: Modifier = Modifier) {
    val pieces = parts.map { part -> key(part.pic, part.name) { piece(part) } }
    val gallery = pieces.filter { it.isThere }.map { it.shown }.distinctBy { it.id }
    val navigator = LocalNavigator.current
    if (pieces.size <= FEW) {
        FlowRow(modifier, horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (piece in pieces) Named(piece, family, navigator, gallery, isAlone = pieces.size == 1)
        }
        return
    }
    val shown = pieces.filter { it.isThere }.let { if (it.size > MANY) it.take(MANY - 1) else it }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (shown.isNotEmpty()) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                for (piece in shown) Counted(piece, navigator, gallery)
                val rest = gallery.size - shown.size
                if (rest > 0) Rest(rest) { navigator.open(Gallery(gallery, shown.size)) }
            }
        }
        if (pieces.size <= MANY) {
            // With all pictures there, screen readers have already heard the names.
            val words = if (shown.size == pieces.size) Modifier.clearAndSetSemantics {} else Modifier
            Text(
                pieces.joinToString(" · ") { if (it.count == 1) it.name else it.shown.title },
                words,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun Navigator.open(gallery: List<Shown>, piece: Piece) = open(Gallery(gallery, gallery.indexOfFirst { it.id == piece.shown.id }.coerceAtLeast(0)))

/** One of a few parts: the picture with the number and the name below, or beside it when there is no other part. */
@Composable
private fun Named(piece: Piece, family: String, navigator: Navigator, gallery: List<Shown>, isAlone: Boolean) {
    val tap = Modifier.clip(MaterialTheme.shapes.extraSmall).clickable(onClickLabel = stringResource(R.string.picture_enlarge), role = Role.Button) { navigator.open(gallery, piece) }
    val whole = (if (piece.isThere) tap else Modifier).semantics(mergeDescendants = true) {}
    val place = if (piece.isThere) fit(piece.ratio, 110.dp, LARGE) else fit(piece.ratio, 60.dp, SMALL)
    val picture = @Composable { if (piece.isThere) CutOut(piece.shown.id, place) else Missing(piece, place, family) }
    if (isAlone) {
        Row(whole, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            picture()
            Text(piece.shown.title, Modifier.weight(1f, fill = false), style = MaterialTheme.typography.bodyMedium)
        }
    } else {
        // Wide enough that no word breaks, also with large letters.
        val room = maxOf(place.width, NARROWEST * LocalDensity.current.fontScale)
        Column(whole, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
            picture()
            Text(piece.shown.title, Modifier.widthIn(max = room), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        }
    }
}

/** Our own sign for a part. Map tiles can be drawn, everything else has a pictogram. */
@Composable
private fun Missing(piece: Piece, place: DpSize, family: String) {
    val content = LocalGuide.current.content
    val id = piece.shown.id
    val back = content.backOf(id)
    val face = if (back == null && family == "map-tiles") content.tiles.firstOrNull { it.pics.firstOrNull() == id } else null
    when {
        back != null -> TileSign(back, width = place.width)
        face != null -> TileSign(face.drawnBack, width = place.width, isUp = true)
        else -> StandIn(id, place, partIcon(id, family))
    }
}

/** One of many parts: the picture with the number in its corner. */
@Composable
private fun Counted(piece: Piece, navigator: Navigator, gallery: List<Shown>) {
    val label = piece.shown.title
    Box(
        Modifier.clickable(onClickLabel = stringResource(R.string.picture_enlarge), role = Role.Button) { navigator.open(gallery, piece) }.semantics(mergeDescendants = true) { contentDescription = label },
        contentAlignment = Alignment.BottomEnd,
    ) {
        CutOut(piece.shown.id, fit(piece.ratio, 90.dp, MEDIUM))
        if (piece.count != null && piece.count > 1) {
            Text(
                "${piece.count}×",
                Modifier.clearAndSetSemantics {}.clip(MaterialTheme.shapes.extraSmall).background(MaterialTheme.colorScheme.primaryContainer).padding(horizontal = 4.dp),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
    }
}

/** The way to the pictures that found no room here. */
@Composable
private fun Rest(count: Int, onClick: () -> Unit) {
    val label = pluralStringResource(R.plurals.part_more, count, count)
    Box(
        Modifier.clip(MaterialTheme.shapes.extraSmall).background(MaterialTheme.colorScheme.surfaceVariant).clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label }.heightIn(min = MEDIUM).widthIn(min = 48.dp).padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center,
    ) { Text("+$count", Modifier.clearAndSetSemantics {}, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant) }
}

/** The pictogram for a part that has no picture on the device: what the part itself is about, or else its kind. */
internal fun partIcon(picture: String, family: String): String {
    val name = picture.substringAfterLast('/')
    return ICONS[family]?.firstOrNull { (word, _) -> word in name }?.second ?: familyIcon(family)
}

private val ICONS: Map<String, List<Pair<String, String>>> = mapOf(
    "tokens" to listOf(
        "gold" to "gold", "building" to "materials", "valuable" to "valuables", "damage" to "drop", "movement" to "boot", "morale" to "morale-up", "paralysis" to "shield",
        "build-" to "hammer", "population" to "people", "book" to "book", "attack" to "sword", "time" to "clock", "gate" to "gate", "monolith" to "portal", "whirpool" to "whirlpool",
    ),
    "dice" to listOf("attack" to "attack-die", "resource" to "resource-die", "treasure" to "treasure-die"),
    "might-magic-cards" to listOf("attack" to "sword", "defense" to "shield", "power" to "wand", "knowledge" to "book", "arrow" to "bolt"),
    "neutral-cards" to listOf("bronze" to "star-bronze", "silver" to "star-silver", "gold" to "star-gold", "azure" to "star-azure"),
    "fortification" to listOf("gate" to "gate", "wall" to "stone", "tower" to "tower"),
    "map-tiles" to listOf("subterranean-gate" to "gate", "monolith" to "portal"),
)

/** So many parts have a name each. */
private const val FEW = 4

/** So many pictures stand side by side. The rest is one tap away. */
private const val MANY = 10

private val LARGE: Dp = 64.dp
/** Seven Unit cards of one player fit side by side on a usual phone. */
private val MEDIUM: Dp = 52.dp
private val SMALL: Dp = 42.dp
