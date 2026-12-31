// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.boxes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import cz.homm3guide.R
import cz.homm3guide.content.Confidence
import cz.homm3guide.content.Part
import cz.homm3guide.content.StorageFamily
import cz.homm3guide.content.UserPlace
import cz.homm3guide.engine.PlannedPlace
import cz.homm3guide.engine.PlannedTake
import cz.homm3guide.ui.GuideState
import cz.homm3guide.ui.LocalApp
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.components.Banner
import cz.homm3guide.ui.components.BannerKind
import cz.homm3guide.ui.components.GuideIcon
import cz.homm3guide.ui.components.GuideSheet
import cz.homm3guide.ui.components.asTitle
import cz.homm3guide.ui.drawings.Drawing
import cz.homm3guide.ui.drawings.drawingText
import cz.homm3guide.ui.drawings.trayId
import cz.homm3guide.ui.nav.LocalNavigator
import cz.homm3guide.ui.nav.Route
import cz.homm3guide.ui.pictures.PartPictures
import cz.homm3guide.ui.pictures.Shown
import cz.homm3guide.ui.pictures.Thumb
import cz.homm3guide.ui.text

/** How sure a storage place is. The app never shows a place without it. */
@Composable
fun confidenceName(confidence: Confidence): String = stringResource(
    when (confidence) {
        Confidence.PHOTO -> R.string.confidence_photo
        Confidence.INVENTORY -> R.string.confidence_inventory
        Confidence.INFERRED -> R.string.confidence_inferred
        Confidence.UNKNOWN -> R.string.confidence_unknown
        Confidence.USER -> R.string.confidence_user
    },
)

@Composable
fun stateName(state: String?): String? = when (state) {
    "sealed" -> stringResource(R.string.state_sealed)
    "unpunched" -> stringResource(R.string.state_unpunched)
    else -> null
}

/** "Box 1 › Tray TM1", or null when the profile knows no box. */
@Composable
fun placeName(family: StorageFamily): String? {
    val profile = LocalGuide.current.profile
    val box = profile.box(family.box) ?: return null
    val units = family.units.mapNotNull(profile::unit)
    return listOfNotNull(text(box.title), units.map { text(it.title) }.joinToString(", ").ifEmpty { null }).joinToString(" › ")
}

/** Something to take: what, how many, from where, and how it looks. */
@Composable
fun TakeRow(take: PlannedTake) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GuideIcon(familyIcon(take.family), tint = MaterialTheme.colorScheme.primary, size = 22.dp, modifier = Modifier.padding(top = 1.dp))
            Column(Modifier.weight(1f)) {
                val label = text(take.label)
                Text(if (take.count == null) label else "${take.count} × $label", style = MaterialTheme.typography.bodyLarge)
                if (take.isAtHand) {
                    Text(stringResource(R.string.take_at_hand), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    PlaceLines(take.places)
                }
            }
        }
        for (place in take.places) TrayMap(place)
        for (group in take.groups) {
            group.owner?.let { Text(text(it), style = MaterialTheme.typography.labelLarge) }
            PartPictures(group.parts, take.family)
        }
        take.note?.let { Text(text(it), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}

/** The tray from above with the compartments of this [place], when the models lie in one. */
@Composable
fun TrayMap(place: PlannedPlace) {
    val tray = place.units.singleOrNull()?.tray ?: return
    val id = trayId(tray, place.cavity?.split(", ") ?: return)
    val words = drawingText(id)
    Drawing(Shown(id, words), words, maxWidth = 340.dp)
}

/** How a family of components looks: the first of its pictures. */
@Composable
fun familyPicture(family: String): Shown? = LocalGuide.current.content.figures["family/$family"]?.firstOrNull()?.let { Shown(it.pic, text(it.title)) }

/** The sign of a family of components in a list: how it looks, or our icon for it. */
@Composable
fun FamilyThumb(family: String, muted: Boolean = false) = Thumb(familyPicture(family), familyIcon(family), width = 64.dp, height = 52.dp, muted = muted)

/** What lies in a place, at one glance: a picture or an icon for every family of components, with its name. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Contents(families: List<StorageFamily>) {
    val kinds = families.distinctBy { it.family }
    if (kinds.isEmpty()) return
    val pictures = kinds.mapNotNull { familyPicture(it.family) }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        for (kind in kinds) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val icon = familyIcon(kind.family)
                Thumb(familyPicture(kind.family), icon, width = 52.dp, height = 40.dp, list = pictures) { GuideIcon(icon, size = 20.dp, tint = MaterialTheme.colorScheme.primary) }
                Text(text(kind.title).asTitle(), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

/**
 * The places of a component, each a link. Where nothing is recorded, the place can be written down; for that [family] names
 * the component when there is no place at all.
 */
@Composable
fun PlaceLines(places: List<PlannedPlace>, family: String? = null) {
    var recording by rememberSaveable { mutableStateOf<String?>(null) }
    for (place in places) PlaceLine(place, onRecord = { recording = place.family.family })
    if (places.isEmpty()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.place_unknown), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (family != null) TextButton(onClick = { recording = family }, modifier = Modifier.heightIn(min = 48.dp)) { Text(stringResource(R.string.place_record)) }
        }
    }
    recording?.let { RecordPlaceSheet(it) { recording = null } }
}

/** Where a part lies: its compartment when the profile has that tray, otherwise the places of its family. */
fun GuideState.placesOf(part: Part): List<PlannedPlace> {
    val spot = part.spot
    val unit = spot?.let { profile.unitOfTray(it.tray.id) }
    val models = if (unit == null) null else profile.family(part.family).firstOrNull { unit.id in it.units }
    if (spot != null && unit != null && models != null) return listOf(PlannedPlace(models, listOf(unit), spot.cavity.code))
    return profile.places(part.family, listOf(part.product)).map { PlannedPlace(it, it.units.mapNotNull(profile::unit)) }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlaceLine(place: PlannedPlace, onRecord: () -> Unit) {
    val navigator = LocalNavigator.current
    val profile = LocalGuide.current.profile
    val unit = place.units.singleOrNull()
    // The cavity codes belong to the tray, so only the place of that tray is named.
    val name = if (place.cavity != null && unit != null) {
        listOfNotNull(profile.box(place.family.box)?.let { text(it.title) }, text(unit.title), stringResource(R.string.place_cavity, place.cavity.orEmpty())).joinToString(" › ")
    } else {
        placeName(place.family)
    }
    FlowRow(verticalArrangement = Arrangement.Center) {
        if (name != null) {
            val route = if (unit != null) Route.Place(unit.id) else Route.Component(place.family.family)
            Text(
                "$name (${confidenceName(place.family.confidence)})",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clip(MaterialTheme.shapes.extraSmall).clickable(role = Role.Button) { navigator.open(route) }.padding(vertical = 4.dp),
            )
        }
        if (place.units.isEmpty()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (name == null) Text(stringResource(R.string.place_unknown), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(end = 4.dp))
                TextButton(onClick = onRecord, modifier = Modifier.heightIn(min = 48.dp)) { Text(stringResource(R.string.place_record)) }
            }
        }
    }
}

/** Where a family of components lies at home, in the words of the user. It takes the place of what the profile says. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RecordPlaceSheet(family: String, onClose: () -> Unit) {
    val app = LocalApp.current
    val guide = LocalGuide.current
    val known = guide.profile.family(family).firstOrNull() ?: return onClose()
    val old = guide.data.places.firstOrNull { it.family == family }
    // After two quick taps the sheet changes over to another component, which must not get the words of the first one.
    var box by rememberSaveable(family) { mutableStateOf(old?.box ?: guide.profile.box(known.box)?.title?.get(guide.lang).orEmpty()) }
    var place by rememberSaveable(family) { mutableStateOf(old?.place.orEmpty()) }
    GuideSheet(stringResource(R.string.place_record_title), onClose) {
        Text(text(known.title), style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(box, { box = it }, Modifier.fillMaxWidth(), label = { Text(stringResource(R.string.place_box)) }, singleLine = true)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (title in guide.profile.boxes.map { text(it.title) }) AssistChip(onClick = { box = title }, label = { Text(title) })
        }
        OutlinedTextField(place, { place = it }, Modifier.fillMaxWidth(), label = { Text(stringResource(R.string.place_inside)) })
        if (guide.profile.family(family).size > 1) Banner(stringResource(R.string.place_replaces), kind = BannerKind.CAUTION)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(enabled = box.isNotBlank() && place.isNotBlank(), onClick = {
                app.launch { user.save(UserPlace(family, box, place)) }
                onClose()
            }) { Text(stringResource(R.string.save)) }
            if (old != null) {
                TextButton(onClick = {
                    app.launch { user.deletePlace(family) }
                    onClose()
                }) { Text(stringResource(R.string.delete)) }
            }
            TextButton(onClick = onClose) { Text(stringResource(R.string.cancel)) }
        }
    }
}

/** The pictogram of a component family. A family that this version does not know gets the sign of a box. */
fun familyIcon(family: String): String = when (family) {
    "books" -> "book"
    "players-aids" -> "note"
    "map-tiles" -> "tiles"
    "town-boards" -> "town"
    "hero-cards" -> "helmet"
    "unit-cards" -> "people"
    "neutral-cards" -> "dragon"
    "might-magic-cards", "ai-cards", "battlefield-cards" -> "cards"
    "astrologers" -> "star"
    "fortification" -> "tower"
    "combat-board" -> "swords"
    "battlefield-board" -> "hex"
    "battlefield-obstacles" -> "stone"
    "round-tracker" -> "clock"
    "dice" -> "attack-die"
    "tokens" -> "gold"
    "plastic-tokens" -> "drop"
    "map-models" -> "chest"
    "models" -> "tray"
    "naval" -> "ship"
    else -> "box"
}
