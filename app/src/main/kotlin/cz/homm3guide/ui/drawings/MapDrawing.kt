// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.drawings

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import cz.homm3guide.content.ContentRepository
import cz.homm3guide.content.DrawnTile
import cz.homm3guide.content.LText
import cz.homm3guide.content.MapMark
import cz.homm3guide.content.MapZone
import cz.homm3guide.content.MarkKind
import cz.homm3guide.content.ScenarioMap
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.icons.GuideIcons
import cz.homm3guide.ui.pictures.TILE_FIELDS
import cz.homm3guide.ui.pictures.TILE_SIZE
import cz.homm3guide.ui.pictures.isOnDevice
import cz.homm3guide.ui.pictures.rememberPicture
import kotlin.math.roundToInt

// The maps of the scenarios, drawn from maps.json. With the pictures on the device the tiles look as they do on the table.

/** Free room around a map in field radii, so that borders and marks at its edge are whole. */
private const val EDGE = 0.6f

val ScenarioMap.ratio: Float get() = (width + 2 * EDGE) / (height + 2 * EDGE)

/** The word for the kind of a tile in the phrases: starting, far, near or center. */
fun levelType(levels: String): String = when (levels) {
    "I" -> "starting"
    "II-III" -> "far"
    "IV-V" -> "near"
    else -> "center"
}

/** "near", or "near sea" and the like for the tiles of the expansions. [back] is written as in the maps. */
fun tileKind(content: ContentRepository, back: String): LText {
    val type = content.phrase("tile." + levelType(back.substringBefore('/')))
    val layer = back.substringAfter('/', "").ifEmpty { return type }.let { content.phrase("tile.$it") }
    return LText("${type.en} ${layer.en}", "${type.cs} ${layer.cs}")
}

/** What lies on the table: the face of a tile that is known and lies face up, or the back. */
private fun ContentRepository.pictureOf(tile: DrawnTile): String? =
    if (!tile.up) backPicture(tile.back) else tile.ids.singleOrNull()?.let(::tile)?.pics?.firstOrNull()

/** The colour of a tile by the numbers on its back, and the one for words on it. The real backs differ only in the numbers. */
internal fun tileColors(scheme: ColorScheme, back: String): Pair<Color, Color> = when (back.substringBefore('/')) {
    "I" -> scheme.primaryContainer to scheme.onPrimaryContainer
    "II-III" -> scheme.surfaceContainerHighest to scheme.onSurface
    "IV-V" -> scheme.tertiaryContainer to scheme.onTertiaryContainer
    else -> scheme.secondaryContainer to scheme.onSecondaryContainer
}

/** The colours that the books use for the areas of a map. */
internal fun zoneColor(name: String): Color = when (name) {
    "blue" -> Color(0xFF2E7BD6)
    "red" -> Color(0xFFD23B30)
    "purple" -> Color(0xFF9157C9)
    "green" -> Color(0xFF3F9A47)
    "yellow" -> Color(0xFFD9A514)
    "brown" -> Color(0xFF98643A)
    "pink" -> Color(0xFFD46AA6)
    "white" -> Color(0xFF9DB7C4)
    else -> Color(0xFF7D868B)
}

/** A letter or number for each area, because colours alone do not tell them apart: "A" for "Area A", else the next free letter. */
internal fun zoneSigns(zones: List<MapZone>): List<String> {
    val own = zones.map { it.name.en.substringAfterLast(' ') }
    return if (own.all { it.length == 1 } && own.distinct().size == own.size) own else zones.indices.map { "${'A' + it}" }
}

private val MARK_ICONS = mapOf(
    MarkKind.HERO to "helmet", MarkKind.BLOCKED to "blocked", MarkKind.GATE to "gate", MarkKind.WHIRLPOOL to "whirlpool",
    MarkKind.MONOLITH_ONE to "portal", MarkKind.MONOLITH_TWO to "portal", MarkKind.MONOLITH_ENTRY to "portal", MarkKind.MONOLITH_EXIT to "portal",
)

/** The map itself. [sharp] asks for larger pictures of the tiles, for the enlarged view. */
@Composable
internal fun MapDrawing(map: ScenarioMap, modifier: Modifier = Modifier, sharp: Boolean = false) {
    val content = LocalGuide.current.content
    val scheme = MaterialTheme.colorScheme
    val measurer = rememberTextMeasurer(cacheSize = 64)
    val icons = MARK_ICONS.mapValues { (_, name) -> rememberVectorPainter(GuideIcons[name]) }
    BoxWithConstraints(modifier) {
        val radius = maxWidth / (map.width + 2 * EDGE) * if (sharp) 3f else 1f
        val size = DpSize(radius * TILE_SIZE.width, radius * TILE_SIZE.height)
        val pictures = map.tiles.mapNotNull(content::pictureOf).distinct().associateWith { id -> key(id) { if (isOnDevice(id)) rememberPicture(id, size) else null } }
        Canvas(Modifier.fillMaxSize()) {
            MapPen(this, measurer, scheme, map, icons) { tile -> content.pictureOf(tile)?.let(pictures::get) }.draw()
        }
    }
}

/** The map in the size of a sign, for a list: the kinds of its tiles, its areas and the places of the Heroes, without words and pictures. */
@Composable
internal fun MapSketch(map: ScenarioMap, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val measurer = rememberTextMeasurer()
    Canvas(modifier) { MapPen(this, measurer, scheme, map).sketch() }
}

/** A small tile as it lies on the map: its back, or a sign in the colour of its kind. */
@Composable
internal fun TileSign(back: String, modifier: Modifier = Modifier, width: Dp = 32.dp, isUp: Boolean = false) {
    val scheme = MaterialTheme.colorScheme
    val measurer = rememberTextMeasurer()
    val height = width / TILE_SIZE.width * TILE_SIZE.height
    val picture = if (isUp) null else LocalGuide.current.content.backPicture(back)?.let { id -> if (isOnDevice(id)) rememberPicture(id, DpSize(width, height)) else null }
    Canvas(modifier.size(width, height)) {
        val r = size.width / (TILE_SIZE.width + 0.3f)
        MapPen(this, measurer, scheme).face(DrawnTile(emptyList(), back, up = isUp), Offset(size.width / 2, size.height / 2), r, picture)
    }
}

/** The sign of a mark or an area, as it stands on the map. */
@Composable
internal fun MarkSign(kind: MarkKind, modifier: Modifier = Modifier, size: Dp = 24.dp, label: String? = null) {
    val scheme = MaterialTheme.colorScheme
    val measurer = rememberTextMeasurer()
    val icons = mapOf(kind to rememberVectorPainter(GuideIcons[MARK_ICONS.getValue(kind)]))
    Canvas(modifier.size(size)) { MapPen(this, measurer, scheme, icons = icons).sign(kind, label, center, this.size.height / 2.1f) }
}

@Composable
internal fun ZoneSign(zone: MapZone, sign: String, modifier: Modifier = Modifier, size: Dp = 24.dp) {
    val scheme = MaterialTheme.colorScheme
    val measurer = rememberTextMeasurer()
    Canvas(modifier.size(size)) { MapPen(this, measurer, scheme).zone(zoneColor(zone.color), sign, center, this.size.height / 2) }
}

private class MapPen(
    scope: DrawScope,
    measurer: TextMeasurer,
    scheme: ColorScheme,
    private val map: ScenarioMap? = null,
    private val icons: Map<MarkKind, Painter> = emptyMap(),
    private val pictureOf: (DrawnTile) -> ImageBitmap? = { null },
) : Pen(scope, measurer, scheme) {
    private val r = if (map == null) 0f else width / (map.width + 2 * EDGE)

    private fun place(at: List<Float>) = Offset((at[0] + EDGE) * r, (at[1] + EDGE) * r)

    fun draw() {
        val map = map ?: return
        val signs = zoneSigns(map.zones)
        areas(map)
        for (tile in map.tiles) face(tile, place(tile.at), r, pictureOf(tile))
        for (mark in map.marks) mark(mark)
        for (tile in map.tiles) caption(tile, pictureOf(tile) != null)
        for (tile in map.tiles) {
            val zone = tile.zone ?: continue
            if (map.zones.size > 1) zone(zoneColor(map.zones[zone].color), signs[zone], badgePlace(tile), r * 0.62f)
        }
    }

    /** The areas lie below the tiles, so that only a coloured edge is seen. */
    private fun areas(map: ScenarioMap) {
        for (tile in map.tiles) {
            val zone = tile.zone?.let(map.zones::get) ?: continue
            scope.drawPath(border(place(tile.at), r), zoneColor(zone.color), style = Stroke(r * 0.85f, join = StrokeJoin.Round))
        }
    }

    fun sketch() {
        val map = map ?: return
        areas(map)
        for (tile in map.tiles) {
            val outline = border(place(tile.at), r)
            scope.drawPath(outline, tileColors(scheme, tile.back).first)
            scope.drawPath(outline, scheme.outline, style = Stroke(r * 0.24f, join = StrokeJoin.Round))
        }
        for (mark in map.marks) if (mark.kind == MarkKind.HERO) for (at in mark.at) scope.drawCircle(scheme.primary, r * 1.2f, place(at))
    }

    /** The places of all marks. Words and badges make room for them. */
    private val taken: List<Offset> = map?.marks.orEmpty().flatMap { mark -> mark.at.map(::place) }

    private fun isFree(place: Offset) = taken.none { (it - place).getDistance() < r * 1.4f }

    /** The badge of an area stands on an outer field without a mark. */
    private fun badgePlace(tile: DrawnTile): Offset = listOf(6, 1, 4, 3, 5, 2).map { place(tile.at) + TILE_FIELDS[it] * (r * 1.12f) }.let { places -> places.firstOrNull(::isFree) ?: places.first() }

    // ---------------------------------------------------------------------------------------- tiles

    /** A tile: its picture, or fields in the colour of its kind. A tile that lies face up has a thick border. */
    fun face(tile: DrawnTile, center: Offset, r: Float, picture: ImageBitmap? = null) {
        val outline = border(center, r)
        val (fill, _) = tileColors(scheme, tile.back)
        val alpha = if (tile.pale) 0.5f else 1f
        if (picture != null) {
            val size = Size(TILE_SIZE.width * r, TILE_SIZE.height * r)
            scope.clipPath(outline) {
                rotate(tile.turn.toFloat(), center) {
                    drawImage(
                        picture,
                        dstOffset = IntOffset((center.x - size.width / 2).roundToInt(), (center.y - size.height / 2).roundToInt()),
                        dstSize = IntSize(size.width.roundToInt() + 1, size.height.roundToInt() + 1),
                        alpha = alpha,
                        filterQuality = FilterQuality.Medium,
                    )
                }
            }
        } else {
            scope.drawPath(outline, fill, alpha = alpha)
            for (field in fields(center, r)) scope.drawPath(hexagon(field, r), scheme.outline, alpha = 0.35f, style = Stroke(r * 0.05f))
            when (tile.layer) {
                "sea" -> waves(center, r)
                "subterranean" -> spikes(center, r)
            }
        }
        val dashes = if (tile.pale) PathEffect.dashPathEffect(floatArrayOf(r * 0.5f, r * 0.35f)) else null
        val color = if (tile.up) scheme.primary else scheme.outline
        scope.drawPath(outline, color, style = Stroke(r * if (tile.up) 0.26f else 0.12f, join = StrokeJoin.Round, pathEffect = dashes))
    }

    /** Sea tiles have waves on their backs. */
    private fun waves(center: Offset, r: Float) {
        val path = Path()
        for ((x, y) in listOf(-1.4f to -1.75f, 0.3f to -1.75f, -1.4f to 1.55f, 0.3f to 1.55f, -0.55f to -1.25f, -0.55f to 2.05f)) {
            path.moveTo(center.x + x * r, center.y + y * r)
            for (step in 0..1) path.relativeQuadraticTo(0.28f * r, 0.34f * r, 0.56f * r, 0f)
        }
        scope.drawPath(path, scheme.tertiary, alpha = 0.75f, style = Stroke(r * 0.12f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }

    /** Subterranean tiles have rocks on their backs. */
    private fun spikes(center: Offset, r: Float) {
        val path = Path()
        for (x in listOf(-1.35f, -0.45f, 0.45f, 1.35f)) {
            for (side in listOf(-1f, 1f)) {
                val from = side * (if (x in -0.5f..0.5f) 1.95f else 2.2f)
                path.moveTo(center.x + (x - 0.3f) * r, center.y + from * r)
                path.lineTo(center.x + x * r, center.y + (from - side * 0.85f) * r)
                path.lineTo(center.x + (x + 0.3f) * r, center.y + from * r)
                path.close()
            }
        }
        scope.drawPath(path, scheme.secondary, alpha = 0.7f)
    }

    /**
     * The number on the back and the codes that the book names. A tile with a picture gets them on a plate of their own. They give way to
     * a mark in the middle, and on the picture of a face to what is drawn there.
     */
    private fun caption(tile: DrawnTile, hasPicture: Boolean) {
        val center = place(tile.at)
        val front = if (hasPicture) scheme.onSurface else tileColors(scheme, tile.back).second
        val back = if (hasPicture) scheme.surface.copy(alpha = 0.86f) else null
        val codes = tile.ids.joinToString("/")
        // Three long codes in a row would leave the tile.
        val small = r * if (codes.length > 9) 0.68f else 0.82f
        val isWhole = isFree(center) && !(hasPicture && tile.up)
        fun line(value: String, y: Float, size: Float, bold: Boolean = true) = label(value, center + Offset(0f, r * y), size, front, bold = bold, back = back)
        when {
            codes.isEmpty() -> line(tile.levels, if (isWhole) 0f else 1.55f, r * 1.05f)
            tile.up -> if (isWhole) line(codes, 0f, r * 1.3f) else line(codes, 1.6f, r * 1.05f)
            isWhole -> {
                val shift = if (!isFree(center + Offset(0f, r * 1.1f))) -0.35f else if (!isFree(center - Offset(0f, r * 1.1f))) 0.35f else 0f
                line(tile.levels, shift - 0.55f, r * 0.95f)
                line(codes, shift + 0.7f, small, bold = false)
            }
            // Below a mark there is room for one line only.
            else -> line("${tile.levels} $codes", 1.6f, r * 0.95f)
        }
    }

    // ---------------------------------------------------------------------------------------- marks and areas

    private fun mark(mark: MapMark) {
        val ends = mark.at.map(::place)
        // A Gate joins two fields.
        if (ends.size > 1) scope.drawLine(scheme.tertiary, ends.first(), ends.last(), r * 0.3f)
        for (end in ends) sign(mark.kind, mark.label, end, r)
    }

    /** Tokens fill their field. The Hero is round, as the foot of its model. */
    fun sign(kind: MarkKind, label: String?, center: Offset, r: Float) {
        val (fill, front) = when (kind) {
            MarkKind.HERO -> scheme.primary to scheme.onPrimary
            MarkKind.BLOCKED -> scheme.secondaryContainer to scheme.onSecondaryContainer
            MarkKind.GATE, MarkKind.WHIRLPOOL -> scheme.tertiary to scheme.onTertiary
            MarkKind.MONOLITH_EXIT -> scheme.secondaryContainer to scheme.onSecondaryContainer
            else -> scheme.secondary to scheme.onSecondary
        }
        if (kind == MarkKind.HERO) {
            scope.drawCircle(fill, r * 0.86f, center)
        } else {
            scope.drawPath(hexagon(center, r * 0.94f), fill)
            scope.drawPath(hexagon(center, r * 0.86f), if (kind == MarkKind.MONOLITH_EXIT || kind == MarkKind.BLOCKED) scheme.secondary else front, style = Stroke(r * if (kind == MarkKind.BLOCKED) 0.26f else 0.12f, join = StrokeJoin.Round))
        }
        if (label != null) label(label, center, r * 0.85f, front, bold = true) else icons[kind]?.let { icon(it, center, r * 1.15f, front) }
    }

    fun zone(color: Color, sign: String, center: Offset, radius: Float) {
        scope.drawCircle(Color.White, radius, center)
        scope.drawCircle(color, radius * 0.88f, center)
        label(sign, center, radius * 1.15f, Color.White, bold = true)
    }
}
