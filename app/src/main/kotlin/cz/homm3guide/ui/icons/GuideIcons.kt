// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp
import java.util.concurrent.ConcurrentHashMap

/**
 * Simple pictograms drawn for this app on a grid of 24 x 24. They stand for the ideas of the game (a sword for attack, a coin
 * for gold) and deliberately do not copy the official icons.
 *
 * Lines are outlines; a path that starts with "!" is filled.
 */
object GuideIcons {

    /** The icon with this name, or a question mark when the content names one that is not drawn. */
    operator fun get(name: String): ImageVector = made.getOrPut(name) { draw(name, PATHS[name] ?: PATHS.getValue("question")) }

    fun has(name: String): Boolean = name in PATHS

    private val made = ConcurrentHashMap<String, ImageVector>()

    private fun draw(name: String, paths: List<String>): ImageVector =
        ImageVector.Builder(name, defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f).apply {
            for (path in paths) {
                if (path.startsWith("!")) {
                    addPath(addPathNodes(path.drop(1)), fill = SolidColor(Color.Black))
                } else {
                    addPath(
                        addPathNodes(path),
                        stroke = SolidColor(Color.Black),
                        strokeLineWidth = 1.8f,
                        strokeLineCap = StrokeCap.Round,
                        strokeLineJoin = StrokeJoin.Round,
                    )
                }
            }
        }.build()

    private fun circle(x: Double, y: Double, r: Double) = "M${x - r} ${y}a$r $r 0 1 0 ${2 * r} 0a$r $r 0 1 0 ${-2 * r} 0Z"

    private const val DIE = "M6.5 3.5H17.5A3 3 0 0 1 20.5 6.5V17.5A3 3 0 0 1 17.5 20.5H6.5A3 3 0 0 1 3.5 17.5V6.5A3 3 0 0 1 6.5 3.5Z"
    private const val STAR = "M12 3L14.7 8.9L21.1 9.6L16.3 13.9L17.7 20.2L12 17L6.3 20.2L7.7 13.9L2.9 9.6L9.3 8.9Z"
    private const val HOUSE = "M3 11.5L12 4L21 11.5M5.5 9.8V20H18.5V9.8"

    private val PATHS: Map<String, List<String>> = mapOf(
        // Effects of cards and units
        "bolt" to listOf("M13.5 2.5L5.5 13.5H11L10 21.5L18.5 10H12.5Z"),
        "play" to listOf("M7 4.5L19 12L7 19.5Z"),
        "map" to listOf("M3 6L9 3.5L15 6.5L21 4V18L15 20.5L9 17.5L3 20Z", "M9 3.5V17.5M15 6.5V20.5"),
        "loop" to listOf("M19.2 12.5A7.2 7.2 0 1 1 15.4 5.6", "M11.9 3.4L15.9 5.7L13.6 9.7"),
        "infinity" to listOf(
            "M12 12C10 8.6 8.4 7.6 6.6 7.6A4.4 4.4 0 0 0 6.6 16.4C8.4 16.4 10 15.4 12 12C14 8.6 15.6 7.6 17.4 7.6A4.4 4.4 0 0 1 17.4 16.4C15.6 16.4 14 15.4 12 12Z",
        ),
        "crown" to listOf("M4.5 17L3 7.5L8 11.2L12 5L16 11.2L21 7.5L19.5 17Z", "M5 20.5H19"),
        "cards" to listOf("M9 3.5H18.5A1.5 1.5 0 0 1 20 5V16A1.5 1.5 0 0 1 18.5 17.5H9A1.5 1.5 0 0 1 7.5 16V5A1.5 1.5 0 0 1 9 3.5Z", "M4 7V19A1.8 1.8 0 0 0 5.8 20.8H16"),
        "sword" to listOf("M20 4L10 14M20 4H15.8L7.8 12M20 4V8.2L12 16.2", "M5.6 11.8L12.2 18.4M8.4 15.6L4 20"),
        "shield" to listOf("M12 3L19.5 5.6V11.5C19.5 16 16.5 19.4 12 21C7.5 19.4 4.5 16 4.5 11.5V5.6Z"),
        "wand" to listOf("M4 20L13.5 10.5", "M17 3V8.4M14.3 5.7H19.7M19.5 12V15M18 13.5H21M9.5 3.5V6.5M8 5H11"),
        "book" to listOf("M12 6.6C10 4.9 7 4.5 3.8 5V18.4C7 18 10 18.3 12 20C14 18.3 17 18 20.2 18.4V5C17 4.5 14 4.9 12 6.6Z", "M12 6.6V20"),
        "star-circle" to listOf(circle(12.0, 12.0, 9.0), "!M12 6.4L13.6 10L17.5 10.4L14.6 13L15.4 16.8L12 14.9L8.6 16.8L9.4 13L6.5 10.4L10.4 10Z"),
        "eye" to listOf("M2.5 12C5 7.6 8.3 5.5 12 5.5C15.7 5.5 19 7.6 21.5 12C19 16.4 15.7 18.5 12 18.5C8.3 18.5 5 16.4 2.5 12Z", circle(12.0, 12.0, 2.9)),
        "return" to listOf("M20 19V13.5A4.5 4.5 0 0 0 15.5 9H4.5", "M9 4.2L4.2 9L9 13.8"),
        "boot" to listOf("M8 3.5H14.5V11.5L18.8 13.8A3 3 0 0 1 20.4 16.4V19.5H6.5V13.5Z", "M6.8 16.4H20.2"),
        "wing" to listOf("M4 18.5C4 10.5 9.5 5 20.3 4C19.6 7.2 18 8.9 15.8 9.7H18.4C17 12.8 15 14 12.4 14.3H14.9C12.6 17.2 8.8 18.7 4 18.5Z"),
        "bow" to listOf("M9 3C17.4 6.8 17.4 17.2 9 21", "M9 3L5.4 12L9 21", "M2.8 12H21.2M17.8 8.6L21.2 12L17.8 15.4"),
        "heart" to listOf("M12 20.3C5.5 15.6 3 12.2 3 8.9A4.7 4.7 0 0 1 12 7A4.7 4.7 0 0 1 21 8.9C21 12.2 18.5 15.6 12 20.3Z"),
        "feather" to listOf("M20 4C11.5 4 6.8 8 6.4 15.6C14.2 16.4 19.4 12 20 4Z", "M4 20.2L14.2 9.8"),
        // Tiers: the same star, coloured by the screen
        "star-bronze" to listOf("!$STAR"),
        "star-silver" to listOf("!$STAR"),
        "star-gold" to listOf("!$STAR"),
        "star-azure" to listOf("!$STAR"),
        "star" to listOf(STAR),
        // Goods, dice, rewards
        "gold" to listOf("M5 6.8A7 2.9 0 1 0 19 6.8A7 2.9 0 1 0 5 6.8Z", "M5 6.8V12A7 2.9 0 0 0 19 12V6.8", "M5 12V17.2A7 2.9 0 0 0 19 17.2V12"),
        "materials" to listOf("M3 13.5H11V20H3Z", "M13 13.5H21V20H13Z", "M8 5H16V11.5H8Z"),
        "valuables" to listOf("M7 4H17L21 9.5L12 20.5L3 9.5Z", "M3 9.5H21M7 4L9 9.5L12 20.5L15 9.5L17 4"),
        "roman" to listOf("M5 4.5H19M5 19.5H19M9.2 4.5V19.5M14.8 4.5V19.5"),
        "half-star" to listOf(STAR, "!M12 3L9.3 8.9L2.9 9.6L7.7 13.9L6.3 20.2L12 17Z"),
        "treasure-die" to listOf(DIE, "M7.5 11.5V10A1.8 1.8 0 0 1 9.3 8.2H14.7A1.8 1.8 0 0 1 16.5 10V11.5M7.3 11.5H16.7V16H7.3Z", "!M11.2 11.5H12.8V13.4H11.2Z"),
        "resource-die" to listOf(DIE, circle(12.0, 12.0, 4.0), "!${circle(12.0, 12.0, 1.4)}"),
        "attack-die" to listOf(DIE, "M8 8L16 16M16 8L8 16"),
        "scroll" to listOf("M7 4H15.5A2.5 2.5 0 0 1 18 6.5V16", "M7 4A2.5 2.5 0 0 0 4.5 6.5V8.5H9.2V6.3A2.3 2.3 0 0 0 7 4ZM9.2 8.5V17.7A2.3 2.3 0 0 0 11.5 20H18.7A2.3 2.3 0 0 0 21 17.7V16H12.8", "M12 8.5H15M12 12H15"),
        "artifact" to listOf("M6 4H18C18 9.6 16 12.6 12 12.6C8 12.6 6 9.6 6 4Z", "M12 12.6V19M8 20H16M6.2 6H3.6C3.6 9 5 10.4 7.2 10.6M17.8 6H20.4C20.4 9 19 10.4 16.8 10.6"),
        "morale-up" to listOf("M6 21V3.5H18.5L15 7.8L18.5 12H6"),
        "morale-down" to listOf("M6 3V20.5H18.5L15 16.2L18.5 12H6"),
        "horseshoe" to listOf("M4.8 4.5V11.5A7.2 7.2 0 0 0 19.2 11.5V4.5H15.2V11.5A3.2 3.2 0 0 1 8.8 11.5V4.5Z", "!${circle(12.0, 16.7, 0.8)}"),
        "question" to listOf("M8.3 9A3.7 3.7 0 1 1 13.2 12.5C12.3 12.9 12 13.5 12 14.8", "!${circle(12.0, 18.6, 1.15)}"),
        "plus" to listOf("M12 5V19M5 12H19"),
        "pay" to listOf("M3 14.5H6.5L9.5 12.5H13.8A1.6 1.6 0 0 1 13.8 15.7H10.8", "M14.8 15L18.9 12.3A1.6 1.6 0 0 1 20.8 14.8L14.8 19.5H3", circle(14.5, 6.6, 2.9)),
        "twice" to listOf("M4 8.8A2.9 2.9 0 1 1 9.4 10.4L4 17.5H10", "M13.5 9.5L20 17.5M20 9.5L13.5 17.5"),
        // Marks in Combat, town actions, schools
        "drop" to listOf("M12 3C16 8.4 18.5 11.6 18.5 15A6.5 6.5 0 0 1 5.5 15C5.5 11.6 8 8.4 12 3Z"),
        "chain" to listOf("M9.5 14.5L14.5 9.5", "M11 7.2L13 5.2A4.1 4.1 0 0 1 18.8 11L16.8 13M13 16.8L11 18.8A4.1 4.1 0 0 1 5.2 13L7.2 11"),
        "hammer" to listOf("M10 8.5L15.5 14", "M7 8.7L12.2 3.5L17.7 6.6L20.5 9.4L17 12.9L14.2 10.1L9.8 11.5Z", "M10.8 11.8L4 18.6L5.9 20.5L12.8 13.7"),
        "people" to listOf(circle(9.0, 8.0, 3.2), "M2.8 19.5C2.8 15.8 5.2 13.8 9 13.8C12.8 13.8 15.2 15.8 15.2 19.5", "M15 5A3.2 3.2 0 0 1 15 11M17.4 14.2C19.8 14.9 21.2 16.7 21.2 19.5"),
        "flame" to listOf("M12.5 3C13 7.2 17.8 9.2 17.8 14.7A5.8 5.8 0 0 1 6.2 14.7C6.2 12.2 7.6 10.8 8.6 9.2C9.2 10.7 10 11.5 11 11.8C11.6 8.8 11.4 6 12.5 3Z"),
        "cloud" to listOf("M7 18.5A4.3 4.3 0 0 1 6.8 10A5.6 5.6 0 0 1 17.6 9.6A4.5 4.5 0 0 1 17 18.5Z"),
        "mountain" to listOf("M2.5 19.5L9 7.5L12.8 14.2L15.5 10L21.5 19.5Z"),
        // Places on the map
        "town" to listOf("M4 20.5V9.5H7V11.5H10.2V9.5H13.8V11.5H17V9.5H20V20.5Z", "M10.3 20.5V16.5A1.7 1.7 0 0 1 13.7 16.5V20.5M12 9.5V3.5L16 5.2L12 7"),
        "settlement" to listOf("M3 20V12.5L7.5 8.5L12 12.5V20Z", "M12.5 13L16.8 9L21 13V20H12"),
        "mine" to listOf("M4.5 9C8.5 4.2 15.5 4.2 19.5 9", "M12 5.4V20.5"),
        "obelisk" to listOf("M9.8 5.5L12 3L14.2 5.5L15.5 17.5H8.5Z", "M6.5 17.5H17.5V21H6.5Z"),
        "dragon" to listOf("M3.5 14.5C5.5 8.5 10 5 17 4.8L14.6 8L20.5 10.8L15 12.6C15 16.2 12 19 6.8 19.6C8.8 17.7 9.4 16 9 14.2C7.4 13.8 5.6 13.9 3.5 14.5Z", "!${circle(12.6, 9.4, 1.0)}"),
        "grail" to listOf("M7 8.5H17C17 13 15.3 15.4 12 15.4C8.7 15.4 7 13 7 8.5Z", "M12 15.4V19.4M8.8 20.5H15.2M12 2.8V5.2M6.2 4.2L7.6 5.8M17.8 4.2L16.4 5.8"),
        "wheel" to listOf(circle(12.0, 11.0, 7.6), "M12 3.4V18.6M4.4 11H19.6M6.6 5.6L17.4 16.4M17.4 5.6L6.6 16.4", "M3 21.2H21"),
        "windmill" to listOf("M9 21L10.6 11H13.4L15 21Z", "M12 9L6 3.4M12 9L18 3.4M12 9L5.6 14M12 9L18.4 14"),
        "garden" to listOf(circle(12.0, 8.0, 1.8), "M12 6.2A2.6 2.6 0 1 0 9.7 9.1A2.6 2.6 0 1 0 14.3 9.1A2.6 2.6 0 1 0 12 6.2Z", "M12 12V21M12 18.5C9.5 18.5 7.8 17.2 7 15M12 18.5C14.5 18.5 16.2 17.2 17 15"),
        "shrine" to listOf("M4 9.5L12 4L20 9.5Z", "M6.5 9.5V18M12 9.5V18M17.5 9.5V18M4 20.5H20"),
        "stone" to listOf("M6 20.5V9.5A6 6 0 0 1 18 9.5V20.5Z", "M9.4 10.5H14.6M9.4 14H14.6"),
        "tree" to listOf("M12 21V12.5M12 16L8.8 13", "M12 3.2A4.3 4.3 0 0 1 16.5 6.4A4.2 4.2 0 0 1 16.4 14.3H7.6A4.2 4.2 0 0 1 7.5 6.4A4.3 4.3 0 0 1 12 3.2Z"),
        "tower" to listOf("M8 21V8.5H16V21Z", "M6.5 8.5V4H9.2V5.8H10.7V4H13.3V5.8H14.8V4H17.5V8.5Z", "M12 11.5V14.5"),
        "hut" to listOf(HOUSE, "M10 20V14.5H14V20"),
        "temple" to listOf("M4 20.5H20M5.5 20.5V13H18.5V20.5", "M7 13A5 5 0 0 1 17 13M12 8V3.5M10.3 5H13.7M10 20.5V16.5H14V20.5"),
        "stables" to listOf(HOUSE, "M9.3 11.5V14A2.7 2.7 0 0 0 14.7 14V11.5"),
        "tomb" to listOf("M7 20.5V10A5 5 0 0 1 17 10V20.5Z", "M12 9V15.5M9.7 11.2H14.3M4.5 20.5H19.5"),
        "fountain" to listOf("M4 14.5H20C19.5 18 16.8 20 12 20C7.2 20 4.5 18 4 14.5Z", "M12 14.5V7M12 7C10.6 4.4 7.6 5 7.4 8.6M12 7C13.4 4.4 16.4 5 16.6 8.6"),
        "trade" to listOf("M4 8H19M15.2 4.2L19 8L15.2 11.8", "M20 16H5M8.8 12.2L5 16L8.8 19.8"),
        "blocked" to listOf(circle(12.0, 12.0, 8.5), "M6 6L18 18"),
        "machine" to listOf(circle(7.0, 18.0, 2.4), circle(17.0, 18.0, 2.4), "M4.5 15.4H19.5M8 15.4L16.5 5.5M14 4L19 8.2M12.3 15.4V10.4"),
        "scholar" to listOf("M12 4.5L22 9.3L12 14L2 9.3Z", "M6.2 11.5V16.2C8 18.4 16 18.4 17.8 16.2V11.5M22 9.3V15"),
        "prison" to listOf("M4 4H20V20H4Z", "M8 4V20M12 4V20M16 4V20"),
        "tavern" to listOf("M6 8H16V20H6Z", "M16 10.5H18.4A1.6 1.6 0 0 1 20 12.1V15.4A1.6 1.6 0 0 1 18.4 17H16M6 8A2.4 2.4 0 0 1 8 4.8A3.4 3.4 0 0 1 14 4.8A2.4 2.4 0 0 1 16 8M9.5 11.5V16.5M12.5 11.5V16.5"),
        "fort" to listOf("M4 20.5V7H7V9.5H10.2V7H13.8V9.5H17V7H20V20.5Z", "M10.3 20.5V16.2A1.7 1.7 0 0 1 13.7 16.2V20.5"),
        "guard" to listOf("M7 21V4.5M4.8 7L7 3L9.2 7M17 21V4.5M14.8 7L17 3L19.2 7", "M9.5 12.5L14.5 17M14.5 12.5L9.5 17"),
        "gate" to listOf("M4 20.5V11A8 8 0 0 1 20 11V20.5Z", "M8 20.5V4.3M12 20.5V3M16 20.5V4.3M4 12H20M4 16.3H20"),
        "portal" to listOf("M12 3A6.8 9 0 1 0 12 21A6.8 9 0 1 0 12 3Z", "M12 7.4A3.3 4.6 0 1 0 12 16.6A3.3 4.6 0 1 0 12 7.4Z"),
        "whirlpool" to listOf("M12 12A1.6 1.6 0 1 1 13.4 13.8A4.2 4.2 0 1 1 15.8 9A6.6 6.6 0 1 1 7.4 17.8A9 9 0 0 1 4 7"),
        "ship" to listOf("M3 15.5H21L18 20.5H6Z", "M12 15.5V3M12 4L18.6 12.6H12M11.8 6.5L6.6 12.6H11.8"),
        "barrel" to listOf("M7 4H17C19 9 19 15 17 20H7C5 15 5 9 7 4Z", "M5.7 9H18.3M5.7 15H18.3"),
        "chest" to listOf("M4 11V8.3A3.3 3.3 0 0 1 7.3 5H16.7A3.3 3.3 0 0 1 20 8.3V11", "M3.5 11H20.5V19.5H3.5Z", "M10.6 11V14H13.4V11"),
        // Groups of rules and parts of the app
        "flag" to listOf("M6 21V4", "M6 4.6C10 2.6 13.2 7 18.8 4.6V13.4C13.2 15.8 10 11.4 6 13.4"),
        "setup" to listOf("M12 3.2L20.5 7.8V16.5L12 21L3.5 16.5V7.8Z", "M3.5 7.8L12 12.4L20.5 7.8M12 12.4V21"),
        "helmet" to listOf("M5.5 18V11.5A6.5 6.5 0 0 1 18.5 11.5V18L12 21.2Z", "M5.5 12.2H18.5M12 12.2V17.2", "M12 5C12.6 3 14.4 2.2 16.6 2.8"),
        "swords" to listOf("M4 4L15.2 15.2M4 4V7.4L13.5 16.9M4 4H7.4L16.9 13.5M12.2 18.2L18.2 12.2M15.8 15.8L20 20", "M20 4H16.6L12.9 7.7M20 4V7.4L16.3 11.1M8.2 12.4L7.1 13.5M10.5 14.7L8.8 16.4M5.8 12.2L11.8 18.2M8.2 15.8L4 20"),
        "hex" to listOf("M12 2.8L20 7.4V16.6L12 21.2L4 16.6V7.4Z"),
        "trophy" to listOf("M7 3.8H17V9.8A5 5 0 0 1 7 9.8Z", "M7 5.8H4V7.6A3.2 3.2 0 0 0 7.2 10.8M17 5.8H20V7.6A3.2 3.2 0 0 1 16.8 10.8M12 14.8V18M9.4 18H14.6M8 20.6H16"),
        "tune" to listOf("M4 7H12.8M17.2 7H20M4 17H6.8M11.2 17H20", circle(15.0, 7.0, 2.2), circle(9.0, 17.0, 2.2)),
        "tray" to listOf("M3 5H21V19H3Z", "M3 12H21M9 5V12M15 5V12M12 12V19"),
        "find" to listOf(circle(10.5, 10.5, 6.5), "M15.4 15.4L20.5 20.5M10.5 7.8V13.2M7.8 10.5H13.2"),
        "faq" to listOf("M4 4.5H20V16.5H11.5L7 20.5V16.5H4Z", "M9.8 8.8A2.2 2.2 0 1 1 12.6 10.9C12.1 11.1 12 11.4 12 12", "!${circle(12.0, 13.9, 0.9)}"),
        "letters" to listOf("M3.5 18.5L8 6L12.5 18.5M5 14.5H11", "M15.5 12.8A2.7 2.7 0 0 1 20.5 14V18.5M20.5 15C17.6 14.8 15.2 15.4 15.2 17.2C15.2 19.3 19.4 19.2 20.5 16.6"),
        "clock" to listOf(circle(12.0, 12.0, 8.7), "M12 7V12L15.4 14"),
        "table" to listOf("M4 5H20V19H4Z", "M4 9.7H20M4 14.3H20M10 5V19"),
        "tiles" to listOf("M7.5 3.5L11 5.5V9.5L7.5 11.5L4 9.5V5.5Z", "M16.5 3.5L20 5.5V9.5L16.5 11.5L13 9.5V5.5Z", "M12 11.8L15.5 13.8V17.8L12 19.8L8.5 17.8V13.8Z"),
        "campaign" to listOf("M4 20.5C4 16 9 16.5 9 12.5C9 8.5 4.5 9 4.5 5.5", circle(16.5, 7.0, 3.5), "M16.5 10.5V20.5M12.5 20.5H20.5"),
        "more" to listOf("!${circle(5.5, 12.0, 1.7)}", "!${circle(12.0, 12.0, 1.7)}", "!${circle(18.5, 12.0, 1.7)}"),
        "undo" to listOf("M4.5 9H14.5A5.2 5.2 0 0 1 14.5 19.4H8", "M8.8 4.6L4.4 9L8.8 13.4"),
        "share" to listOf(circle(17.5, 5.5, 2.5), circle(6.5, 12.0, 2.5), circle(17.5, 18.5, 2.5), "M8.7 10.7L15.3 6.8M8.7 13.3L15.3 17.2"),
        "link" to listOf("M13.5 4.5H19.5V10.5M19.5 4.5L11 13", "M17.5 13.5V18.5A1.5 1.5 0 0 1 16 20H5.5A1.5 1.5 0 0 1 4 18.5V8A1.5 1.5 0 0 1 5.5 6.5H10.5"),
        "note" to listOf("M5 3.5H19V15L14 20.5H5Z", "M19 15H14V20.5M8.5 8H15.5M8.5 11.5H13"),
        "score" to listOf("M5 20V12M10 20V7M15 20V14M20 20V4"),
        "box" to listOf("M12 3.2L20.5 7.4V16.6L12 20.8L3.5 16.6V7.4Z", "M3.5 7.4L12 11.6L20.5 7.4M12 11.6V20.8M7.7 5.3L16.3 9.5"),
        "check" to listOf("M4.5 12.5L9.5 17.5L19.5 6.5"),
        "skip" to listOf("M5 6L11 12L5 18M12.5 6L18.5 12L12.5 18"),
        "gear" to listOf(circle(12.0, 12.0, 3.2), circle(12.0, 12.0, 6.6), "M12 2.6V5.2M12 18.8V21.4M2.6 12H5.2M18.8 12H21.4M5.4 5.4L7.2 7.2M16.8 16.8L18.6 18.6M5.4 18.6L7.2 16.8M16.8 7.2L18.6 5.4"),
        "info" to listOf(circle(12.0, 12.0, 8.7), "M12 11V16.4", "!${circle(12.0, 7.8, 1.1)}"),
        "import" to listOf("M12 3.5V14M7.6 9.8L12 14.2L16.4 9.8", "M4 15.5V19.5H20V15.5"),
        "export" to listOf("M12 14.2V3.8M7.6 8.2L12 3.8L16.4 8.2", "M4 15.5V19.5H20V15.5"),
        "picture" to listOf("M3.5 5H20.5V19H3.5Z", "M3.5 16.5L9 10.5L13.2 15L15.8 12.6L20.5 16.8", circle(15.8, 8.9, 1.5)),
        "wifi" to listOf("M2.8 9.6A13.4 13.4 0 0 1 21.2 9.6M6 13.1A8.8 8.8 0 0 1 18 13.1M9.1 16.4A4.3 4.3 0 0 1 14.9 16.4", "!${circle(12.0, 19.4, 1.3)}"),
        "zoom-in" to listOf(circle(10.5, 10.5, 6.8), "M15.6 15.6L20.6 20.6M10.5 7.4V13.6M7.4 10.5H13.6"),
        "zoom-out" to listOf(circle(10.5, 10.5, 6.8), "M15.6 15.6L20.6 20.6M7.4 10.5H13.6"),
        "language" to listOf(circle(12.0, 12.0, 8.7), "M3.6 9.2H20.4M3.6 14.8H20.4M12 3.3C7.6 8.3 7.6 15.7 12 20.7M12 3.3C16.4 8.3 16.4 15.7 12 20.7"),
    )
}
