// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.pictures

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import cz.homm3guide.R
import cz.homm3guide.content.Cite
import cz.homm3guide.content.PictureShape
import cz.homm3guide.ui.LocalApp
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.WithTextSize
import cz.homm3guide.ui.components.GuideIcon
import cz.homm3guide.ui.components.citeName
import cz.homm3guide.ui.components.isLowWindow
import cz.homm3guide.ui.components.rememberLinkOpener
import cz.homm3guide.ui.drawings.DrawingCanvas
import cz.homm3guide.ui.drawings.drawingRatio
import cz.homm3guide.ui.drawings.drawingSource
import cz.homm3guide.ui.nav.LocalNavigator
import kotlinx.coroutines.launch

/** How far a picture is enlarged, and which part of it is seen. Lengths are pixels, counted from the middle. */
@Stable
class ZoomState {
    var scale by mutableFloatStateOf(1f)
        private set
    var offset by mutableStateOf(Offset.Zero)
        private set

    /** The room, and the picture in it before it is enlarged. */
    var room = Size.Zero
    var picture = Size.Zero

    /** Enlarges by [zoom] around [focus], which stays where it is, and moves by [pan]. */
    fun change(zoom: Float, focus: Offset = Offset.Zero, pan: Offset = Offset.Zero) {
        val next = (scale * zoom).coerceIn(1f, LARGEST)
        val moved = (offset - focus) * (next / scale) + focus + pan
        val free = Size(maxOf(0f, (picture.width * next - room.width) / 2), maxOf(0f, (picture.height * next - room.height) / 2))
        offset = Offset(moved.x.coerceIn(-free.width, free.width), moved.y.coerceIn(-free.height, free.height))
        scale = next
    }

    /** A double tap enlarges the place under the finger, or shows the whole picture again. */
    fun toggle(focus: Offset) = if (scale > 1f) reset() else change(STEP * STEP, focus)

    fun reset() {
        scale = 1f
        offset = Offset.Zero
    }

    val canGrow: Boolean get() = scale < LARGEST
    val canShrink: Boolean get() = scale > 1f

    companion object {
        const val LARGEST = 8f

        /** One tap on a button. */
        const val STEP = 1.6f
    }
}

private val Night = Color(0xFF0B1110)
private val Paper = Color(0xFFE6ECEA)
private val Link = Color(0xFF8CD0C9)

/** Pictures over the whole screen. They can be enlarged with two fingers, a double tap or the buttons. */
@Composable
fun PictureViewer(gallery: Gallery, onClose: () -> Unit) {
    Dialog(onClose, DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        WithTextSize {
            Surface(Modifier.fillMaxSize().testTag("viewer"), color = Night, contentColor = Paper) {
                // After two quick taps another gallery takes the place of the first one. It starts with its own picture.
                key(gallery) { Pages(gallery, onClose) }
            }
        }
    }
}

@Composable
private fun Pages(gallery: Gallery, onClose: () -> Unit) {
    val pager = rememberPagerState(gallery.start) { gallery.pictures.size }
    val zooms = remember(gallery) { gallery.pictures.map { ZoomState() } }
    val zoom = zooms[pager.currentPage]
    val current = gallery.pictures[pager.currentPage]
    // A picture that comes back into view is whole again.
    LaunchedEffect(pager.settledPage) { zooms.forEachIndexed { page, state -> if (page != pager.settledPage) state.reset() } }
    Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
        Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).padding(vertical = 6.dp)) {
                Text(current.title, style = MaterialTheme.typography.titleMedium, maxLines = if (isLowWindow()) 1 else 3, modifier = Modifier.semantics { heading() })
                if (gallery.pictures.size > 1) Text(stringResource(R.string.picture_number, pager.currentPage + 1, gallery.pictures.size), style = MaterialTheme.typography.bodySmall)
            }
            IconButton(onClose) { Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.picture_close)) }
        }
        HorizontalPager(pager, Modifier.weight(1f).fillMaxWidth(), userScrollEnabled = zoom.scale == 1f, key = { gallery.pictures[it].id }) { page ->
            Zoomable(gallery.pictures[page], zooms[page])
        }
        Controls(gallery, zoom, pager.currentPage) { page -> pager.scrollToPage(page) }
        Credit(current.id)
    }
}

/** One picture, or a drawing of our own, as large as the room allows, times what the user wants. */
@Composable
private fun Zoomable(picture: Shown, zoom: ZoomState) {
    val book = LocalApp.current.pictures.book
    val ownRatio = LocalGuide.current.content.drawingRatio(picture.id)
    val ratio = ownRatio ?: book.ratio(picture.id) ?: 1f
    BoxWithConstraints(Modifier.fillMaxSize().padding(8.dp).clipToBounds(), contentAlignment = Alignment.Center) {
        val size = fit(ratio, maxWidth, maxHeight)
        with(LocalDensity.current) {
            zoom.room = Size(maxWidth.toPx(), maxHeight.toPx())
            zoom.picture = Size(size.width.toPx(), size.height.toPx())
        }
        Box(Modifier.fillMaxSize().zooming(zoom), contentAlignment = Alignment.Center) {
            val place = Modifier.graphicsLayer {
                scaleX = zoom.scale
                scaleY = zoom.scale
                translationX = zoom.offset.x
                translationY = zoom.offset.y
            }.size(size)
            if (ownRatio != null) {
                Box(place.clip(MaterialTheme.shapes.small).background(MaterialTheme.colorScheme.surfaceContainerLow).semantics { contentDescription = picture.title }) {
                    DrawingCanvas(picture.id, Modifier.fillMaxSize(), sharp = true)
                }
            } else {
                rememberPicture(picture.id, WHOLE)?.let { bitmap ->
                    val outline = (book.pictures[picture.id]?.shape ?: PictureShape.RECT).outline(ratio)
                    Image(bitmap, contentDescription = picture.title, contentScale = ContentScale.FillBounds, filterQuality = FilterQuality.Medium, modifier = place.clip(outline))
                }
            }
        }
    }
}

/** Two fingers enlarge and move the picture. One finger moves it only while it is enlarged; otherwise it turns the pages. */
private fun Modifier.zooming(zoom: ZoomState): Modifier = this
    .pointerInput(zoom) {
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false)
            do {
                val event = awaitPointerEvent()
                if (event.changes.count { it.pressed } > 1 || zoom.scale > 1f) {
                    val focus = event.calculateCentroid(useCurrent = false)
                    val middle = Offset(size.width / 2f, size.height / 2f)
                    zoom.change(event.calculateZoom(), if (focus == Offset.Unspecified) Offset.Zero else focus - middle, event.calculatePan())
                    event.changes.forEach { if (it.positionChanged()) it.consume() }
                }
            } while (event.changes.any { it.pressed })
        }
    }
    .pointerInput(zoom) { detectTapGestures(onDoubleTap = { zoom.toggle(it - Offset(size.width / 2f, size.height / 2f)) }) }

/** Everything that fingers can do, as buttons with names. */
@Composable
private fun Controls(gallery: Gallery, zoom: ZoomState, page: Int, onPage: suspend (Int) -> Unit) {
    val scope = rememberCoroutineScope()
    val colors = IconButtonDefaults.iconButtonColors(contentColor = Paper, disabledContentColor = Paper.copy(alpha = 0.35f))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)) {
        if (gallery.pictures.size > 1) {
            IconButton(onClick = { scope.launch { onPage(page - 1) } }, enabled = page > 0, colors = colors) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = stringResource(R.string.picture_previous))
            }
        }
        IconButton(onClick = { zoom.change(1 / ZoomState.STEP) }, enabled = zoom.canShrink, colors = colors) { GuideIcon("zoom-out", label = stringResource(R.string.picture_zoom_out)) }
        IconButton(onClick = { zoom.change(ZoomState.STEP) }, enabled = zoom.canGrow, colors = colors) { GuideIcon("zoom-in", label = stringResource(R.string.picture_zoom_in)) }
        if (gallery.pictures.size > 1) {
            IconButton(onClick = { scope.launch { onPage(page + 1) } }, enabled = page < gallery.pictures.lastIndex, colors = colors) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = stringResource(R.string.picture_next))
            }
        }
    }
}

/** Whose picture it is and where it comes from, with the way there. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Credit(id: String) {
    val content = LocalGuide.current.content
    val book = LocalApp.current.pictures.book
    val navigator = LocalNavigator.current
    val open = rememberLinkOpener()
    // The view is dark in both themes.
    val colors = ButtonDefaults.textButtonColors(contentColor = Link)
    val source = @Composable { cite: Cite -> TextButton(onClick = { navigator.open(cite) }, colors = colors) { Text(citeName(cite)) } }
    FlowRow(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)) {
        val note = @Composable { text: String -> Text(text, Modifier.align(Alignment.CenterVertically), style = MaterialTheme.typography.bodySmall) }
        val area = book.pictures[id]
        val web = book.web[id]
        if (area != null) {
            note(stringResource(R.string.picture_official))
            source(Cite(book.documents[area.doc].id, area.page + 1, area.page + 1))
        } else if (web != null) {
            val site = book.sites[web.site]
            note(stringResource(R.string.picture_from, site.name))
            TextButton(onClick = { open(site.home) }, colors = colors) { Text(stringResource(R.string.open_page)) }
        } else {
            val cite = content.drawingSource(id)
            note(stringResource(if (cite == null) R.string.picture_own else R.string.picture_own_after))
            if (cite != null) source(cite)
        }
    }
}

/** Larger than any picture, so it is read in full. */
private val WHOLE = DpSize(4000.dp, 4000.dp)
