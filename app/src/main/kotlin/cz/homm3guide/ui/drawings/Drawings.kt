// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.drawings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import cz.homm3guide.R
import cz.homm3guide.content.Cite
import cz.homm3guide.content.ContentRepository
import cz.homm3guide.content.ScenarioMap
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.nav.LocalNavigator
import cz.homm3guide.ui.pictures.Gallery
import cz.homm3guide.ui.pictures.LocalPictureIds
import cz.homm3guide.ui.pictures.Shown
import cz.homm3guide.ui.pictures.fit

// Our own drawings have ids, just as the pictures have, so that the enlarged view shows both:
//   diagram/<name>                 one of DIAGRAMS
//   map/<scenario>/<number>        a map of maps.json

fun mapId(scenario: String, index: Int): String = "map/$scenario/$index"

/** The map behind an id, with the scenario it belongs to. */
private fun ContentRepository.map(id: String): Pair<String, ScenarioMap>? {
    if (!id.startsWith("map/")) return null
    val scenario = id.removePrefix("map/").substringBeforeLast('/')
    return id.substringAfterLast('/').toIntOrNull()?.let { maps[scenario]?.getOrNull(it) }?.let { scenario to it }
}

/** Width divided by height, or null when [id] is none of our drawings. */
fun ContentRepository.drawingRatio(id: String): Float? = when (id.substringBefore('/')) {
    "diagram" -> DIAGRAMS[id.substringAfter('/')]?.second
    "map" -> map(id)?.second?.ratio
    else -> null
}

/** The page that a drawing follows. */
fun ContentRepository.drawingSource(id: String): Cite? = map(id)?.let { (scenario, map) -> scenarioHead(scenario)?.let { Cite(it.book, map.page) } }

/** The drawing with this id in the given room, which has the [drawingRatio]. */
@Composable
fun DrawingCanvas(id: String, modifier: Modifier = Modifier, sharp: Boolean = false) {
    val content = LocalGuide.current.content
    when (id.substringBefore('/')) {
        "diagram" -> DiagramCanvas(id.substringAfter('/'), modifier)
        "map" -> content.map(id)?.let { MapDrawing(it.second, modifier, sharp) }
    }
}

/**
 * A drawing of our own as large as the line allows. A tap enlarges it; the pictures in [more] that are on the device follow it there.
 * [description] says in words what it shows.
 */
@Composable
fun Drawing(drawing: Shown, description: String, modifier: Modifier = Modifier, maxWidth: Dp = 520.dp, maxHeight: Dp = Dp.Infinity, more: List<Shown> = emptyList()) {
    val ratio = LocalGuide.current.content.drawingRatio(drawing.id) ?: return
    val navigator = LocalNavigator.current
    val available = LocalPictureIds.current
    val enlarge = stringResource(R.string.picture_enlarge)
    BoxWithConstraints(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        val open = { navigator.open(Gallery(listOf(drawing) + more.filter { it.id in available.value })) }
        Surface(
            onClick = open,
            modifier = Modifier.size(fit(ratio, min(maxWidth, this.maxWidth), maxHeight)).semantics {
                role = Role.Image
                contentDescription = description
                onClick(enlarge) { open(); true }
            },
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ) {
            Box { DrawingCanvas(drawing.id, Modifier.fillMaxSize()) }
        }
    }
}
