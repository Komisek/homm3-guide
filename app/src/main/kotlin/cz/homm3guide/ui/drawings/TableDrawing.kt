// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.drawings

import androidx.compose.foundation.Canvas
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.rememberTextMeasurer
import cz.homm3guide.R
import cz.homm3guide.ui.icons.GuideIcons

// Where the parts lie on the table: the shared table and the area of one player after the Rulebook (pages 7 to 9), and the table for the
// Battlefield modes after the Battlefield Rulebook (page 5). They are sketches: the books fix what lies next to what, not the distances.

/** A table: the ratio of width to height, the names of its places, and which of them can stand out. */
internal enum class TableKind(val id: String, val ratio: Float, val places: Map<String, Int>) {
    TABLE(
        "table", 100f / 71f,
        mapOf(
            "combat-board" to R.string.place_combat_board, "neutral-decks" to R.string.place_neutral_decks, "shared-decks" to R.string.place_shared_decks,
            "round-tracker" to R.string.place_round_tracker, "astrologers" to R.string.place_astrologers, "map" to R.string.place_map, "tokens" to R.string.place_tokens,
        ),
    ),
    AREA(
        "area", 100f / 48f,
        mapOf(
            "hero-card" to R.string.place_hero_card, "town-board" to R.string.place_town_board, "buildings" to R.string.place_buildings, "deck" to R.string.place_deck,
            "specialties" to R.string.place_specialties, "resources" to R.string.place_resources, "units" to R.string.place_units,
        ),
    ),
    ARENA(
        "arena", 100f / 70f,
        mapOf(
            "battlefield-board" to R.string.place_battlefield, "obstacles" to R.string.place_obstacles, "decks" to R.string.place_shared_decks,
            "extra-decks" to R.string.place_extra_decks, "tokens" to R.string.place_tokens, "dice" to R.string.place_dice, "round-tracker" to R.string.place_round_tracker,
        ),
    );

    companion object {
        /** The table behind an id such as "area" or "area/deck+specialties", with the places that stand out. */
        fun of(id: String): Pair<TableKind, Set<String>>? {
            val kind = entries.firstOrNull { it.id == id.substringBefore('/') } ?: return null
            val spots = id.substringAfter('/', "").split('+').filter { it.isNotEmpty() }.toSet()
            return if (kind.places.keys.containsAll(spots)) kind to spots else null
        }
    }
}

private val TABLE_ICONS = listOf("helmet", "tower", "star", "star-bronze", "star-silver", "star-gold", "star-azure", "attack-die", "hammer", "town")

@Composable
internal fun TableDrawing(kind: TableKind, spots: Set<String>, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val measurer = rememberTextMeasurer(cacheSize = 32)
    val names = kind.places.mapValues { (_, name) -> stringResource(name) }
    val sides = stringResource(R.string.place_opponent) to stringResource(R.string.place_you)
    val icons = TABLE_ICONS.associateWith { rememberVectorPainter(GuideIcons[it]) }
    Canvas(modifier) {
        val pen = TablePen(this, measurer, scheme, names, sides, icons, spots)
        when (kind) {
            TableKind.TABLE -> pen.table()
            TableKind.AREA -> pen.area()
            TableKind.ARENA -> pen.arena()
        }
    }
}

/** All lengths are hundredths of the width. */
private class TablePen(
    scope: DrawScope,
    measurer: TextMeasurer,
    scheme: ColorScheme,
    private val names: Map<String, String>,
    private val sides: Pair<String, String>,
    private val icons: Map<String, Painter>,
    private val spots: Set<String>,
) : Pen(scope, measurer, scheme) {
    private val u = width / 100f

    private fun isOut(place: String) = place in spots

    /** The colours of a part: it stands out, it is one of many, or something else stands out. */
    private inner class Look(place: String) {
        val fill: Color = if (isOut(place)) scheme.primaryContainer else scheme.surfaceContainerHighest
        val front: Color = if (isOut(place)) scheme.onPrimaryContainer else if (spots.isEmpty()) scheme.onSurfaceVariant else scheme.outline
        val edge: Color = if (isOut(place)) scheme.primary else scheme.outline.copy(alpha = if (spots.isEmpty()) 0.8f else 0.45f)
        val stroke: Float = u * if (isOut(place)) 0.7f else 0.25f
    }

    private fun name(place: String, x: Float, y: Float, room: Float) =
        label(names.getValue(place), Offset(x * u, y * u), 3.3f * u, if (isOut(place) || spots.isEmpty()) scheme.onSurface else scheme.onSurfaceVariant, maxWidth = room * u, bold = isOut(place))

    private fun Look.rect(x: Float, y: Float, w: Float, h: Float, corner: Float = 0.7f, color: Color = fill) {
        val radius = CornerRadius(corner * u)
        scope.drawRoundRect(color, Offset(x * u, y * u), Size(w * u, h * u), radius)
        scope.drawRoundRect(edge, Offset(x * u, y * u), Size(w * u, h * u), radius, style = Stroke(stroke))
    }

    /** Cards that lie face down on one pile. */
    private fun Look.deck(x: Float, y: Float, w: Float = 4.6f, h: Float = 6.4f, icon: String? = null, tint: Color = front) {
        for (n in 2 downTo 1) rect(x + 0.45f * n, y - 0.45f * n, w, h)
        rect(x, y, w, h)
        val center = Offset((x + w / 2) * u, (y + h / 2) * u)
        if (icon != null) sign(icon, center, 3.2f, tint) else scope.drawCircle(front, 0.9f * u, center, style = Stroke(0.35f * u))
    }

    /** A card that lies face up. */
    private fun Look.card(x: Float, y: Float, w: Float = 4.6f, h: Float = 6.4f) {
        rect(x, y, w, h, color = if (isOutColor) scheme.surfaceContainerLowest else scheme.surfaceContainerLow)
        for (row in 0..2) scope.drawLine(front.copy(alpha = 0.6f), Offset((x + 0.9f) * u, (y + h * (0.58f + 0.13f * row)) * u), Offset((x + w - 0.9f) * u, (y + h * (0.58f + 0.13f * row)) * u), 0.3f * u)
        scope.drawRect(front.copy(alpha = 0.35f), Offset((x + 0.9f) * u, (y + 0.9f) * u), Size((w - 1.8f) * u, h * 0.34f * u))
    }

    private val Look.isOutColor: Boolean get() = edge == scheme.primary

    /** A free place for cards that are discarded. */
    private fun Look.room(x: Float, y: Float, w: Float = 4.6f, h: Float = 6.4f) {
        val dashes = PathEffect.dashPathEffect(floatArrayOf(u, 0.8f * u))
        scope.drawRoundRect(edge, Offset(x * u, y * u), Size(w * u, h * u), CornerRadius(0.7f * u), style = Stroke(0.3f * u, pathEffect = dashes))
    }

    private fun Look.sign(name: String, center: Offset, size: Float, tint: Color = front) {
        icons[name]?.let { icon(it, center, size * u, tint) }
    }

    private fun Look.pile(x: Float, y: Float, r: Float = 1.5f) {
        for (n in 2 downTo 0) {
            val center = Offset((x + 0.3f * n) * u, (y - 0.45f * n) * u)
            scope.drawCircle(fill, r * u, center)
            scope.drawCircle(edge, r * u, center, style = Stroke(0.3f * u))
        }
    }

    private fun side(value: String, y: Float) {
        scope.drawRect(scheme.surfaceContainerHigh, Offset(0f, (y - 2.6f) * u), Size(width, 5.2f * u))
        label(value, Offset(width / 2, y * u), 3.2f * u, scheme.onSurfaceVariant)
    }

    // ---------------------------------------------------------------------------------------- the shared table

    fun table() {
        side(sides.first, 2.6f)
        side(sides.second, 68.4f)
        with(Look("combat-board")) {
            rect(37f, 8f, 36f, 16f)
            // Four spaces for the units of each side. The middle column is for the Walls.
            for (column in 0..4) for (row in 0..3) {
                val color = if (column == 2) scheme.surfaceContainerLow else scheme.surfaceContainerLowest
                scope.drawRect(color, Offset((38f + column * 6.9f) * u, (9f + row * 3.55f) * u), Size(6.2f * u, 3f * u))
            }
            rect(75f, 11f, 4.6f, 6.4f)
            sign("tower", Offset(77.3f * u, 14.2f * u), 3.2f)
            name("combat-board", 55f, 27f, 40f)
        }
        with(Look("neutral-decks")) {
            listOf("star-bronze" to BRONZE, "star-silver" to SILVER, "star-gold" to GOLD, "star-azure" to AZURE).forEachIndexed { n, (star, color) ->
                val x = 4f + n % 2 * 12.4f
                val y = 9f + n / 2 * 8.4f
                deck(x, y, icon = star, tint = if (spots.isEmpty() || isOut("neutral-decks")) color else front)
                room(x + 6f, y)
            }
            name("neutral-decks", 15.4f, 28f, 30f)
        }
        with(Look("shared-decks")) {
            for (n in 0..2) {
                deck(8f, 34f + n * 7.6f, h = 6f)
                card(15f, 34f + n * 7.6f, h = 6f)
            }
            name("shared-decks", 14.5f, 60.2f, 26f)
        }
        with(Look("round-tracker")) {
            rect(30f, 32f, 17.5f, 6.5f)
            for (n in 0..15) scope.drawRect(if (n % 2 == 0) scheme.surfaceContainerLowest else scheme.surfaceContainerLow, Offset((31f + n / 2 * 2f) * u, (33.2f + n % 2 * 2.2f) * u), Size(1.7f * u, 1.7f * u))
            scope.drawRect(scheme.inverseSurface, Offset(31.35f * u, 33.55f * u), Size(u, u))
            name("round-tracker", 38.7f, 41f, 21f)
        }
        with(Look("astrologers")) {
            deck(36.4f, 46f, icon = "star")
            name("astrologers", 38.7f, 57.4f, 19f)
        }
        with(Look("map")) {
            val r = 2.45f * u
            val middle = Offset(66.5f * u, 45.6f * u)
            // Three tiles that touch each other. The Hero stands in the middle of the Starting tile.
            val across = Offset(2.5f * SQRT3, 1.5f) * r
            val down = Offset(0.5f * SQRT3, 4.5f) * r
            val own = middle - (across + down) / 3f + Offset(0f, 0.6f * r)
            for (center in listOf(own + across - down, own + across, own)) {
                val outline = border(center, r)
                scope.drawPath(outline, if (center == own) (if (isOut("map")) fill else scheme.primaryContainer) else scheme.surfaceContainerHighest)
                for (field in fields(center, r)) scope.drawPath(hexagon(field, r), edge.copy(alpha = 0.4f), style = Stroke(0.15f * u))
                scope.drawPath(outline, edge, style = Stroke(stroke, join = StrokeJoin.Round))
            }
            scope.drawCircle(scheme.primary, 2.1f * u, own)
            sign("helmet", own, 3f, scheme.onPrimary)
            name("map", 66.5f, 59.2f, 16f)
        }
        with(Look("tokens")) {
            for (n in 0..8) pile(86.5f + n % 3 * 4.4f, 35f + n / 3 * 5f)
            name("tokens", 90.8f, 52.4f, 18f)
        }
    }

    // ---------------------------------------------------------------------------------------- the area of a player

    fun area() {
        with(Look("deck")) {
            deck(4f, 8f, 8.4f, 11.7f)
            name("deck", 8.4f, 23f, 16f)
        }
        with(Look("hero-card")) {
            rect(17f, 2.6f, 27f, 19.3f)
            sign("helmet", Offset(22.4f * u, 8f * u), 7f)
            for (n in 0..6) scope.drawRect(scheme.surfaceContainerLowest, Offset((19f + n * 3.4f) * u, 14.6f * u), Size(2.6f * u, 2.6f * u))
            name("hero-card", 30.5f, 25f, 30f)
        }
        with(Look("specialties")) {
            for (n in 0..2) card(19.5f + n * 7.6f, 29f, 6.6f, 9.4f)
            name("specialties", 30.5f, 42.6f, 32f)
        }
        with(Look("resources")) {
            for (n in 0..2) pile(4.8f + n * 3.9f, 32.5f, 1.8f)
            name("resources", 8.4f, 39f, 17f)
        }
        with(Look("town-board")) {
            rect(47f, 2.6f, 36.5f, 26.2f)
            for (n in 0..6) scope.drawRect(scheme.surfaceContainerLowest, Offset((48.5f + n * 4.8f) * u, 4.4f * u), Size(4.4f * u, 9.8f * u))
            for (n in 0..2) scope.drawRect(scheme.surfaceContainerLowest, Offset(70f * u, (16f + n * 2.6f) * u), Size(12f * u, 1.8f * u))
            for (n in 0..2) scope.drawCircle(scheme.surfaceContainerLowest, 1.6f * u, Offset((71.8f + n * 4.2f) * u, 25.8f * u))
            for (n in 0..3) scope.drawRect(scheme.surfaceContainerLowest, Offset(48.5f * u, (16f + n * 2.8f) * u), Size(19.5f * u, 2f * u))
            name("town-board", 65.2f, 31.8f, 38f)
        }
        with(Look("buildings")) {
            for (n in 0..6) rect(47.4f + n * 5.35f, 35f, 3.6f, 7.4f)
            name("buildings", 65.2f, 45.6f, 38f)
        }
        with(Look("units")) {
            deck(88f, 8f, 8.4f, 11.7f, icon = "star")
            name("units", 92.4f, 23f, 15f)
        }
    }

    // ---------------------------------------------------------------------------------------- the table of the Battlefield modes

    fun arena() {
        side(sides.first, 2.6f)
        side(sides.second, 67.4f)
        with(Look("tokens")) {
            for (n in 0..3) pile(5f + n * 4.2f, 10.8f)
            name("tokens", 28f, 10.2f, 19f)
        }
        with(Look("obstacles")) {
            val r = 1.7f * u
            for ((x, y) in listOf(0f to 0f, 1f to 0f, 0.5f to 0.866f, 3f to 0f, 3.5f to 0.866f)) {
                val hexagon = hexagon(Offset(45f * u + x * SQRT3 * r, 9.2f * u + y * SQRT3 * r), r)
                scope.drawPath(hexagon, fill)
                scope.drawPath(hexagon, edge, style = Stroke(stroke))
            }
            name("obstacles", 65f, 10.2f, 18f)
        }
        with(Look("dice")) {
            for (n in 0..1) sign("attack-die", Offset((79.5f + n * 4.8f) * u, 10.4f * u), 4.4f, if (isOut("dice")) scheme.primary else front)
            name("dice", 93f, 10.2f, 13f)
        }
        with(Look("battlefield-board")) {
            rect(31.25f, 15f, 37.5f, 25f)
            // Thirteen hexes in each of nine rows. The two outer ones on both sides are the zones where the units start.
            val r = 1.56f * u
            val corner = Offset(width / 2 - (HEX_COLUMNS + 0.5f) / 2 * SQRT3 * r, 27.5f * u - (1.5f * HEX_ROWS + 0.5f) / 2 * r)
            for (row in 0 until HEX_ROWS) for (column in 0 until HEX_COLUMNS) {
                val path = hexagon(hex(corner, r, row, column), r)
                scope.drawPath(path, if (column < ZONE || column >= HEX_COLUMNS - ZONE) scheme.outlineVariant else scheme.surfaceContainerLowest)
                scope.drawPath(path, scheme.outline.copy(alpha = 0.5f), style = Stroke(0.12f * u))
            }
            name("battlefield-board", 50f, 43f, 40f)
        }
        // The Unit cards of both sides lie at the edges of the board, the Hero card and the Town Board in front of the player.
        with(Look("")) {
            for (x in listOf(23.5f, 71f)) for (n in 0..4) rect(x, 15f + n * 5.1f, 5.5f, 4.2f)
            rect(1.5f, 48.6f, 9f, 6.4f)
            sign("helmet", Offset(4.4f * u, 51.6f * u), 3.4f)
            rect(12f, 48.6f, 10.5f, 7.5f)
            sign("town", Offset(17.2f * u, 52.3f * u), 4.2f)
        }
        with(Look("round-tracker")) {
            rect(26f, 49f, 14f, 5.2f)
            for (n in 0..15) scope.drawRect(scheme.surfaceContainerLowest, Offset((26.8f + n / 2 * 1.6f) * u, (50f + n % 2 * 1.8f) * u), Size(1.3f * u, 1.3f * u))
            name("round-tracker", 33f, 57.4f, 20f)
        }
        with(Look("extra-decks")) {
            for (n in 0..2) deck(48.2f + n * 6f, 48.6f, 4.4f, 6f)
            name("extra-decks", 56.5f, 59.6f, 26f)
        }
        with(Look("decks")) {
            for (n in 0..2) {
                deck(71f + n * 9.6f, 48.6f, 4f, 6f)
                card(75.9f + n * 9.6f, 48.6f, 3.6f, 6f)
            }
            name("decks", 85f, 59.6f, 28f)
        }
    }
}
