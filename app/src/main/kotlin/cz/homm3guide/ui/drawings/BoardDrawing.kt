// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.drawings

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import cz.homm3guide.content.Building
import cz.homm3guide.content.ContentRepository
import cz.homm3guide.content.Hero
import cz.homm3guide.content.IncomeScale
import cz.homm3guide.content.Tier
import cz.homm3guide.content.Town
import cz.homm3guide.engine.Experience
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.components.GuideIcon
import cz.homm3guide.ui.icons.GuideIcons
import cz.homm3guide.ui.pictures.isOnDevice
import cz.homm3guide.ui.pictures.rememberPicture
import cz.homm3guide.ui.theme.LocalGameColors

// The boards with the cubes, tokens and tiles that lie on them: Town Board, Hero card and Round tracker. With the pictures on the device they
// look as on the table. Without them there is a sketch with the same places. All places are parts of the width and height, as measured in
// the pictures of the Content Guides; they are the same on the boards of all factions.

/** The colours of the cubes and models, as in the pictures of the guides. */
internal fun factionColor(faction: String?): Color = when (faction) {
    "Castle" -> Color(0xFF1E55CC)
    "Necropolis" -> Color(0xFF7C8070)
    "Dungeon" -> Color(0xFF8E1FA0)
    "Tower" -> Color(0xFFE4E6EA)
    "Rampart" -> Color(0xFF57B81F)
    "Fortress" -> Color(0xFF4F8A4C)
    "Inferno" -> Color(0xFFC81E1E)
    "Stronghold" -> Color(0xFF8F6E5A)
    "Conflux" -> Color(0xFFA5558F)
    "Cove" -> Color(0xFF4B9A97)
    else -> Color(0xFF9AA3A6)
}

/** The colours of the stars that tell the tiers apart. */
internal val BRONZE = Color(0xFFB87333)
internal val SILVER = Color(0xFF94A0A6)
internal val GOLD = Color(0xFFD9A514)
internal val AZURE = Color(0xFF2E9BD6)

/** A Town Board: the faction, the income (null means that nothing lies there yet), the tiles that are built and the tokens that were used. */
internal class TownBoard(val town: Town?, val income: List<Int?>?, val built: List<Pair<Building, Boolean>>, val used: Set<String>)

/** A Hero card with its level. [steps] are half levels above level 1. */
internal class LevelTrack(val steps: Int, val hero: Hero?, val faction: String?)

/** The tokens on the Town Board from the left to the right, by the words of the kits. */
internal val TOWN_TOKENS = listOf("build", "population", "spell-book")

/**
 * town/<faction or ->/<gold>-<materials>-<valuables> or -/<places of the tiles, with an r when the reverse lies up, or ->, and optionally
 * /<tokens that were used, or ->
 */
internal fun ContentRepository.townBoard(id: String): TownBoard? {
    val parts = id.split('/').drop(1).takeIf { it.size in 3..4 } ?: return null
    val (faction, income, slots) = parts
    val used = parts.getOrNull(3)?.takeIf { it != "-" }?.split('+').orEmpty().toSet()
    if (!TOWN_TOKENS.containsAll(used)) return null
    val town = town(faction)
    val built = if (slots == "-") emptyList() else slots.split('+').map { slot ->
        val place = slot.removeSuffix("r").toIntOrNull()
        (town?.buildings?.firstOrNull { it.slot == place } ?: return null) to slot.endsWith("r")
    }
    if (town == null && faction != "-") return null
    return TownBoard(town, if (income == "-") null else income.split('-').map { it.toIntOrNull() }, built, used)
}

/** level/<level, with .5 for the place on the way to the next one>/<id of the Hero, or a faction, or -> */
internal fun ContentRepository.levelTrack(id: String): LevelTrack? {
    val steps = (0..Experience.stepsFor(Experience.MAX_LEVEL)).firstOrNull { levelWord(it) == id.split('/').getOrNull(1) } ?: return null
    val owner = id.split('/', limit = 3).getOrNull(2) ?: return null
    val hero = hero(owner)
    return if (hero == null && owner != "-" && town(owner) == null) null else LevelTrack(steps, hero, hero?.faction ?: owner.takeIf { it != "-" })
}

private fun levelWord(steps: Int) = "${Experience.level(steps)}" + if (Experience.isHalfway(steps)) ".5" else ""

/** The Hero card of [owner], who is a Hero, a faction or nobody yet, with the cube after so many half levels. */
fun levelId(steps: Int, owner: String?): String = "level/${levelWord(steps)}/${owner ?: "-"}"

/** track/<round> */
internal fun trackRound(id: String): Int? = id.removePrefix("track/").toIntOrNull()?.takeIf { it in 1..ROUNDS }

private const val ROUNDS = 16
internal const val TOWN_RATIO = 1.397f
internal const val HERO_RATIO = 1.396f
internal const val TRACK_RATIO = 2.688f

/** The picture with this id for a drawing, when it is on the device. */
@Composable
internal fun drawnPicture(id: String?, width: Dp, ratio: Float): ImageBitmap? =
    if (id == null) null else key(id) { if (isOnDevice(id)) rememberPicture(id, DpSize(width, width / ratio)) else null }

private val TOWN_ICONS = listOf("star-bronze", "star-silver", "star-gold", "tower", "town", "book", "temple", "hammer", "people", "gold", "materials", "valuables", "blocked")

/** The pictogram for a kind of building. */
internal fun buildingSign(kind: String): String = when (kind) {
    "bronze", "silver", "gold" -> "star-$kind"
    "citadel" -> "tower"
    "city-hall" -> "town"
    "mage-guild" -> "book"
    else -> "temple"
}

/** The same sign next to the name of a building. The star of a Dwelling has the colour of its units. */
@Composable
internal fun BuildingSign(kind: String, size: Dp = 24.dp) {
    val tier = Tier.entries.firstOrNull { it.name.equals(kind, ignoreCase = true) }
    GuideIcon(buildingSign(kind), size = size, tint = tier?.let(LocalGameColors.current::of) ?: MaterialTheme.colorScheme.primary)
}

@Composable
internal fun TownDrawing(board: TownBoard, modifier: Modifier = Modifier, sharp: Boolean = false) {
    val scheme = MaterialTheme.colorScheme
    val measurer = rememberTextMeasurer()
    val icons = TOWN_ICONS.associateWith { rememberVectorPainter(GuideIcons[it]) }
    val kit = board.town?.let { LocalGuide.current.content.kits.factions[it.faction] }.orEmpty()
    BoxWithConstraints(modifier) {
        val width = maxWidth * if (sharp) 2f else 1f
        val back = drawnPicture(board.town?.pics?.firstOrNull(), width, TOWN_RATIO)
        val tiles = board.built.map { (tile, reversed) -> Triple(tile, reversed, drawnPicture(tile.pics.getOrNull(if (reversed) 1 else 0), width * SLOT.width, 0.47f)) }
        val tokens = TOWN_TOKENS.mapIndexed { index, word -> drawnPicture(if (word in board.used) kit["used"]?.getOrNull(index)?.pic else kit[word]?.firstOrNull()?.pic, width * 0.11f, 1f) }
        Canvas(Modifier.fillMaxSize()) { BoardPen(this, measurer, scheme, icons).town(board, back, tiles, tokens) }
    }
}

@Composable
internal fun LevelDrawing(track: LevelTrack, modifier: Modifier = Modifier, sharp: Boolean = false) {
    val scheme = MaterialTheme.colorScheme
    val measurer = rememberTextMeasurer()
    val icons = listOf("helmet").associateWith { rememberVectorPainter(GuideIcons[it]) }
    BoxWithConstraints(modifier) {
        val back = drawnPicture(track.hero?.pics?.firstOrNull(), maxWidth * if (sharp) 2f else 1f, HERO_RATIO)
        Canvas(Modifier.fillMaxSize()) { BoardPen(this, measurer, scheme, icons).level(track, back) }
    }
}

@Composable
internal fun TrackDrawing(round: Int, modifier: Modifier = Modifier, sharp: Boolean = false) {
    val scheme = MaterialTheme.colorScheme
    val measurer = rememberTextMeasurer()
    BoxWithConstraints(modifier) {
        val back = drawnPicture(LocalGuide.current.content.kits.shared["round-tracker"]?.pic, maxWidth * if (sharp) 2f else 1f, TRACK_RATIO)
        Canvas(Modifier.fillMaxSize()) { BoardPen(this, measurer, scheme).track(round, back) }
    }
}

/** A place for a Building tile in the row on the upper half of the Town Board. */
private val SLOT = Size(0.129f, 0.382f)
private fun slot(place: Int) = Offset(0.0435f + 0.1303f * (place - 1), 0.073f)

/** The eight spaces of an income track. They step up and down in turns. */
private fun space(track: Int, step: Int): Offset {
    val y = listOf(0.527f, 0.628f, 0.731f)[track] + if (step % 2 == 1) 0.0105f else 0f
    return Offset(0.6325f + 0.041f * step, y)
}

/** The spots of the Build, the Population and the Spell Book token. */
private val SPOTS = listOf(Offset(0.624f, 0.8805f), Offset(0.758f, 0.8805f), Offset(0.896f, 0.8875f))

private class BoardPen(scope: DrawScope, measurer: TextMeasurer, scheme: ColorScheme, private val icons: Map<String, Painter> = emptyMap()) : Pen(scope, measurer, scheme) {

    private fun at(part: Offset) = Offset(part.x * width, part.y * height)

    private fun whole(picture: ImageBitmap) = image(picture, Rect(0f, 0f, width, height))

    // ---------------------------------------------------------------------------------------- Town Board

    fun town(board: TownBoard, back: ImageBitmap?, tiles: List<Triple<Building, Boolean, ImageBitmap?>>, tokens: List<ImageBitmap?>) {
        if (back != null) whole(back) else townSketch(board)
        for ((tile, reversed, picture) in tiles) {
            val corner = at(slot(tile.slot ?: continue))
            val place = Rect(corner, Size(SLOT.width * width, SLOT.height * height))
            if (picture != null) image(picture, place) else builtSketch(tile, reversed, place)
            // The tiles of this game stand out from the printed board.
            scope.drawRect(scheme.primary, place.topLeft, place.size, style = Stroke(width * 0.007f))
        }
        val income = board.income ?: return
        SPOTS.forEachIndexed { index, spot -> token(index, at(spot), tokens[index], isUsed = TOWN_TOKENS[index] in board.used) }
        val scales = listOf(IncomeScale.GOLD, IncomeScale.MATERIALS, IncomeScale.VALUABLES)
        scales.forEachIndexed { track, scale ->
            val step = income.getOrNull(track)?.let(scale::indexOf) ?: -1
            if (step >= 0) cube(at(space(track, step)), width * 0.034f, factionColor(board.town?.faction))
        }
    }

    private fun townSketch(board: TownBoard) {
        scope.drawRect(scheme.surfaceContainerHigh)
        for (place in 1..7) {
            val corner = at(slot(place))
            val tile = board.town?.buildings?.firstOrNull { it.slot == place }
            box(corner.x, corner.y, SLOT.width * width * 0.96f, SLOT.height * height, scheme.surfaceContainerLowest, scheme.outlineVariant, 2f)
            val middle = corner + Offset(SLOT.width * width * 0.48f, SLOT.height * height / 2)
            if (tile != null) sign(tile, middle, scheme.outline)
        }
        // The printed texts of the board, only as empty fields.
        for (row in 0..4) box(width * 0.043f, height * (0.5f + 0.092f * row), width * 0.49f, height * 0.075f, scheme.surfaceContainerLowest, scheme.outlineVariant, 2f)
        val scales = listOf(IncomeScale.GOLD, IncomeScale.MATERIALS, IncomeScale.VALUABLES)
        val signs = listOf("gold", "materials", "valuables")
        scales.forEachIndexed { track, scale ->
            icons[signs[track]]?.let { icon(it, at(Offset(0.572f, listOf(0.532f, 0.633f, 0.736f)[track])), width * 0.042f, scheme.primary) }
            scale.forEachIndexed { step, value ->
                val center = at(space(track, step))
                box(center.x - width * 0.0195f, center.y - width * 0.0235f, width * 0.039f, width * 0.047f, scheme.surfaceContainerLowest, scheme.outlineVariant, 1f)
                label("$value", center, width * 0.026f, scheme.onSurface)
            }
        }
        listOf("hammer", "people", "book").forEachIndexed { index, name ->
            val center = at(SPOTS[index])
            if (index < 2) scope.drawCircle(scheme.surfaceContainerLowest, width * 0.053f, center) else scope.drawRect(scheme.surfaceContainerLowest, center - Offset(width * 0.057f, width * 0.053f), Size(width * 0.114f, width * 0.106f))
            icons[name]?.let { icon(it, center, width * 0.06f, scheme.outlineVariant) }
        }
    }

    private fun sign(tile: Building, center: Offset, color: Color) {
        icons[buildingSign(tile.kind)]?.let { icon(it, center, width * 0.06f, starColor(tile.kind) ?: color) }
    }

    private fun starColor(kind: String): Color? = when (kind) {
        "bronze" -> BRONZE
        "silver" -> SILVER
        "gold" -> GOLD
        else -> null
    }

    /** A built tile without its picture: the sign of its kind, and the second one of a tile that holds two buildings. */
    private fun builtSketch(tile: Building, reversed: Boolean, place: Rect) {
        scope.drawRect(scheme.primaryContainer, place.topLeft, place.size)
        sign(tile, place.center - Offset(0f, if (tile.double && !reversed) height * 0.07f else 0f), scheme.onPrimaryContainer)
        if (tile.double && !reversed) icons["temple"]?.let { icon(it, place.center + Offset(0f, height * 0.07f), width * 0.06f, scheme.onPrimaryContainer) }
    }

    /** The three tokens for the actions in the Town. The Spell Book is a rectangle, the others are round. A used one is turned over. */
    private fun token(index: Int, center: Offset, picture: ImageBitmap?, isUsed: Boolean) {
        val half = if (index < 2) Offset(width * 0.053f, width * 0.053f) else Offset(width * 0.057f, width * 0.053f)
        val place = Rect(center - half, center + half)
        val outline = Path().apply { if (index < 2) addOval(place) else addRect(place) }
        if (picture != null) {
            scope.clipPath(outline) { image(picture, place) }
        } else {
            scope.drawPath(outline, if (isUsed) scheme.surfaceVariant else scheme.primary)
            icons[if (isUsed) "blocked" else listOf("hammer", "people", "book")[index]]?.let { icon(it, center, width * 0.062f, if (isUsed) scheme.onSurfaceVariant else scheme.onPrimary) }
        }
        scope.drawPath(outline, scheme.primary, style = Stroke(width * 0.006f))
    }

    // ---------------------------------------------------------------------------------------- Hero card and Round tracker

    fun level(track: LevelTrack, back: ImageBitmap?) {
        if (back != null) whole(back) else heroSketch()
        // The half levels have their own places, in the row below and between the levels.
        cube(at(Offset(0.12f + 0.12667f * track.steps / 2, if (Experience.isHalfway(track.steps)) 0.864f else 0.701f)), width * 0.05f, factionColor(track.faction))
    }

    private fun heroSketch() {
        scope.drawRect(scheme.surfaceContainerHigh)
        box(width * 0.05f, height * 0.07f, width * 0.3f, height * 0.5f, scheme.surfaceContainerLowest, scheme.outlineVariant, 2f)
        icons["helmet"]?.let { icon(it, at(Offset(0.2f, 0.32f)), width * 0.14f, scheme.outlineVariant) }
        box(width * 0.4f, height * 0.07f, width * 0.55f, height * 0.12f, scheme.surfaceContainerLowest, scheme.outlineVariant, 2f)
        box(width * 0.4f, height * 0.24f, width * 0.55f, height * 0.33f, scheme.surfaceContainerLowest, scheme.outlineVariant, 2f)
        val half = width * 0.036f
        listOf("I", "II", "III", "IV", "V", "VI", "VII").forEachIndexed { index, value ->
            val center = at(Offset(0.12f + 0.12667f * index, 0.701f))
            box(center.x - half, center.y - half, half * 2, half * 2, scheme.surfaceContainerLowest, scheme.outline, 2f)
            label(value, center, width * 0.036f, scheme.onSurface)
        }
        for (index in 0..5) {
            val center = at(Offset(0.1833f + 0.12667f * index, 0.864f))
            box(center.x - half, center.y - half, half * 2, half * 2, scheme.surfaceContainerLowest, scheme.outlineVariant, 2f)
        }
    }

    fun track(round: Int, back: ImageBitmap?) {
        fun place(number: Int) = at(Offset(listOf(0.105f, 0.217f, 0.328f, 0.438f, 0.563f, 0.675f, 0.787f, 0.897f)[(number - 1) / 2], if (number % 2 == 1) 0.296f else 0.686f))
        if (back != null) whole(back) else {
            scope.drawRect(scheme.surfaceContainerHigh)
            val half = width * 0.043f
            for (number in 1..ROUNDS) {
                val center = place(number)
                val isResource = number % 2 == 1
                box(center.x - half, center.y - half, half * 2, half * 2, if (isResource) scheme.primaryContainer else scheme.tertiaryContainer, scheme.outlineVariant, 3f)
                label("$number", center, width * 0.04f, if (isResource) scheme.onPrimaryContainer else scheme.onTertiaryContainer, bold = true)
            }
        }
        cube(place(round), width * 0.036f, BLACK_CUBE)
    }
}
