// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.pictures

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.toRect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import cz.homm3guide.R
import cz.homm3guide.content.PictureShape
import cz.homm3guide.pictures.Pictures
import cz.homm3guide.ui.LocalApp
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.components.GuideIcon
import cz.homm3guide.ui.components.IconBadge
import cz.homm3guide.ui.follow
import cz.homm3guide.ui.nav.LocalNavigator
import cz.homm3guide.ui.nav.Route
import cz.homm3guide.ui.onMain
import cz.homm3guide.ui.text

/** The ids of the pictures on this device. It is a State, so that during a download only the places of new pictures are drawn again. */
val LocalPictureIds = staticCompositionLocalOf<State<Set<String>>> { mutableStateOf(emptySet()) }

/** True while the picture can be shown. */
@Composable
fun isOnDevice(id: String): Boolean {
    val ids = LocalPictureIds.current
    return remember(id, ids) { derivedStateOf { id in ids.value } }.value
}

/** The front of something: the first of its pictures, with its name. */
fun List<String>.shownAs(title: String): Shown? = firstOrNull()?.let { Shown(it, title) }

/** Several books show the same thing: the first of these pictures that is on the device, or else the first one. */
@Composable
fun List<String>.anyShownAs(title: String): Shown? = (firstOrNull { isOnDevice(it) } ?: firstOrNull())?.let { Shown(it, title) }

/** The largest size with this ratio of width to height that fits into both limits. */
fun fit(ratio: Float, width: Dp, height: Dp): DpSize = if (height * ratio <= width) DpSize(height * ratio, height) else DpSize(width, width / ratio)

private fun Pictures.shape(id: String): PictureShape = book.pictures[id]?.shape ?: PictureShape.RECT

/** The picture in a size for this place, null for the moment until it is read. */
@Composable
fun rememberPicture(id: String, size: DpSize): ImageBitmap? {
    val pictures = LocalApp.current.pictures
    val (width, height) = with(LocalDensity.current) { size.width.roundToPx() to size.height.roundToPx() }
    return key(id, width, height) { produceState(pictures.recent(id, width, height)) { if (value == null) onMain { value = pictures.load(id, width, height) } }.value }
}

/** A picture of the crop map in its own outline. It is only used when [isOnDevice] says that it is there. */
@Composable
internal fun CutOut(id: String, size: DpSize, modifier: Modifier = Modifier, label: String? = null) {
    val shape = LocalApp.current.pictures.shape(id)
    val outline = remember(id) { shape.outline(size.width / size.height) }
    // Loose parts are cut out with the white of the page around them. Everything else fills its outline.
    val back = if (shape == PictureShape.FREE) Color.White else MaterialTheme.colorScheme.surfaceVariant
    // The words are there at once, also while the picture is still being read.
    val words = if (label == null) Modifier else Modifier.semantics { contentDescription = label }
    Box(modifier.then(words).size(size).clip(outline).background(back)) {
        rememberPicture(id, size)?.let { picture ->
            Image(picture, contentDescription = null, modifier = Modifier.size(size), contentScale = ContentScale.FillBounds, filterQuality = FilterQuality.Medium)
        }
    }
}

/** Our own drawing in place of a picture that is not on the device: the outline of the part with a pictogram. */
@Composable
internal fun StandIn(id: String, size: DpSize, icon: String, modifier: Modifier = Modifier) {
    val outline = LocalApp.current.pictures.shape(id).outline(size.width / size.height)
    val scheme = MaterialTheme.colorScheme
    Box(modifier.size(size).clip(outline).background(scheme.surfaceVariant).border(1.dp, scheme.outlineVariant, outline), contentAlignment = Alignment.Center) {
        GuideIcon(icon, size = min(size.width, size.height) * 0.4f, tint = scheme.onSurfaceVariant)
    }
}

/**
 * The sign of a list row: the picture, or our own icon while there is none. A tap on the picture enlarges it, and the pictures of the whole
 * [list] follow there. Screen readers skip it, because the row says the same in words and leads to a page with the same picture.
 */
@Composable
fun Thumb(
    picture: Shown?,
    icon: String,
    modifier: Modifier = Modifier,
    width: Dp = 44.dp,
    height: Dp = 60.dp,
    muted: Boolean = false,
    list: List<Shown> = emptyList(),
    badge: @Composable () -> Unit = { IconBadge(icon, muted = muted) },
) {
    if (picture == null || !isOnDevice(picture.id)) return badge()
    val navigator = LocalNavigator.current
    val available = LocalPictureIds.current
    val ratio = LocalApp.current.pictures.book.ratio(picture.id) ?: 1f
    val open = {
        val others = list.filter { it.id in available.value }.distinctBy { it.id }
        val index = others.indexOfFirst { it.id == picture.id }
        navigator.open(if (index < 0) Gallery(listOf(picture)) else Gallery(others, index))
    }
    Box(modifier.width(width).clearAndSetSemantics {}, contentAlignment = Alignment.Center) { CutOut(picture.id, fit(ratio, width, height), Modifier.clickable(onClick = open)) }
}

/** A token as large as a line of text, or [instead] while its picture is not on the device. The words next to it say what it is. */
@Composable
fun SmallToken(id: String, modifier: Modifier = Modifier, size: Dp = 22.dp, instead: @Composable () -> Unit = {}) {
    if (!isOnDevice(id)) return instead()
    CutOut(id, fit(LocalApp.current.pictures.book.ratio(id) ?: 1f, size, size), modifier)
}

/**
 * Pictures that belong together, side by side as far as they fit, with their titles below. A tap enlarges one. As long as a picture is not on
 * the device, a small stand-in takes its place, and [PictureHint] below tells how to get it. [inOneLine] is for places where the text is more
 * important than the pictures: they take a single line that can be moved sideways.
 */
@Composable
fun PictureRow(
    pictures: List<Shown>, modifier: Modifier = Modifier, height: Dp = 200.dp, icon: String = "cards", showTitles: Boolean = pictures.size > 1, hint: Boolean = true,
    inOneLine: Boolean = false,
) {
    if (pictures.isEmpty()) return
    val book = LocalApp.current.pictures.book
    val navigator = LocalNavigator.current
    val narrowest = NARROWEST * LocalDensity.current.fontScale
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        BoxWithConstraints {
            val room = maxWidth
            Line(inOneLine) {
                pictures.forEachIndexed { index, picture ->
                    key(picture.id) {
                        val isThere = isOnDevice(picture.id)
                        val place = fit(book.ratio(picture.id) ?: 1f, room, if (isThere) height else min(height, SMALL))
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (isThere) {
                                val open = { navigator.open(Gallery(pictures, index)) }
                                CutOut(picture.id, place, Modifier.clickable(onClickLabel = stringResource(R.string.picture_enlarge), role = Role.Button, onClick = open), picture.title)
                            } else {
                                StandIn(picture.id, place, icon)
                            }
                            if (showTitles) {
                                // The picture says its title itself. A stand-in does not.
                                val words = if (isThere) Modifier.clearAndSetSemantics {} else Modifier
                                Text(picture.title, words.width(min(room, maxOf(place.width, narrowest))), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                            }
                        }
                    }
                }
            }
        }
        if (hint) PictureHint(pictures.map { it.id })
    }
}

/** One line that can be moved sideways, or as many lines as there have to be. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Line(isOne: Boolean, content: @Composable () -> Unit) {
    val space = Arrangement.spacedBy(12.dp)
    if (!isOne) return FlowRow(horizontalArrangement = space, verticalArrangement = space) { content() }
    val state = rememberScrollState()
    // The end of the line fades out as long as more pictures follow.
    val fade = Modifier.drawWithContent {
        if (!state.canScrollForward) return@drawWithContent drawContent()
        val canvas = drawContext.canvas
        canvas.saveLayer(size.toRect(), Paint())
        drawContent()
        val start = size.width - 44.dp.toPx()
        drawRect(Brush.horizontalGradient(listOf(Color.Black, Color.Transparent), start, size.width), Offset(start, 0f), blendMode = BlendMode.DstIn)
        canvas.restore()
    }
    Row(fade.horizontalScroll(state), horizontalArrangement = space) { content() }
}

/** Those of [pictures] that are on the device, small and with their titles. It stands where the words around it say the same without them. */
@Composable
fun SmallPictures(pictures: List<Shown>, modifier: Modifier = Modifier, height: Dp = 64.dp, inOneLine: Boolean = false) {
    val shown = pictures.filter { isOnDevice(it.id) }
    if (shown.isNotEmpty()) PictureRow(shown, modifier, height, showTitles = true, hint = false, inOneLine = inOneLine)
}

/**
 * What the official books show for a place in the app, for example "setup/map" or "rules/combat/siege", as far as it is on the device. With
 * [hint] there is a way to the missing ones.
 */
@Composable
fun Figures(place: String, modifier: Modifier = Modifier, height: Dp = 100.dp, inOneLine: Boolean = false, hint: Boolean = false) = Figures(listOf(place), modifier, height, inOneLine, hint)

/** The figures of several places, one after the other. */
@Composable
fun Figures(places: List<String>, modifier: Modifier = Modifier, height: Dp = 100.dp, inOneLine: Boolean = true, hint: Boolean = false) {
    val all = LocalGuide.current.content.figures
    val figures = places.flatMap { all[it].orEmpty() }.distinctBy { it.pic }
    SmallPictures(figures.map { Shown(it.pic, text(it.title)) }, modifier, height, inOneLine)
    if (hint) PictureHint(figures.map { it.pic })
}

/** Why there are stand-ins, and the way to the pictures. It shows nothing when all of [ids] are there or cannot be had. */
@Composable
fun PictureHint(ids: List<String>, modifier: Modifier = Modifier) {
    val available by LocalPictureIds.current
    val status by LocalApp.current.pictures.status.follow()
    if (ids.all { it in available || it in status.order.refused }) return
    val navigator = LocalNavigator.current
    val text = when {
        status.order.isActive -> stringResource(R.string.pictures_running) + " · " + percent(status)
        ids.any { it in available } -> stringResource(R.string.pictures_missing_some)
        else -> stringResource(R.string.pictures_missing)
    }
    Row(
        modifier.clip(MaterialTheme.shapes.small).clickable(role = Role.Button) { navigator.open(Route.Pictures) }.heightIn(min = 48.dp).padding(horizontal = 6.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        GuideIcon("picture", size = 20.dp, tint = MaterialTheme.colorScheme.primary)
        Column {
            Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (!status.order.isActive) Text(stringResource(R.string.pictures_missing_open), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        }
    }
}

/** The height of a stand-in. It only has to say what belongs there. */
private val SMALL = 72.dp

/** Titles below narrow pictures need at least this much room, so that no word breaks. It grows with the size of the letters. */
internal val NARROWEST = 92.dp
