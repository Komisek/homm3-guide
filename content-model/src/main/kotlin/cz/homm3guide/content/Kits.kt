// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.content

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// The classes in this file mirror kits.json: the parts of every faction, Hero and Mission Book with their pictures, names and numbers.

/**
 * A part to look for. [pic] is its picture, and [instead] the one to show as long as [pic] is not on the device. [count] is null when
 * no source gives a number, or when there is a choice between several parts.
 */
@Serializable
data class KitPart(val pic: String, val name: LText, val count: Int? = null, val instead: String? = null)

/** The parts by the words that [Take.kit] uses. Their meaning is described in docs/pictures.md. */
@Serializable
data class Kits(
    val factions: Map<String, Map<String, List<KitPart>>>,
    val heroes: Map<String, Map<String, List<KitPart>>>,
    /** The Mission Book of a product. */
    val books: Map<String, KitPart>,
    /** Parts whose number depends on the Hero or on the scenario, or on what happens in the game. */
    val shared: Map<String, KitPart>,
    /** What only some Combats need on the table: "siege", "battlefield" and "battlefield-siege". */
    val combat: Map<String, List<Take>>,
)

/** The side of a Unit card that lies up. The cards of Neutral Units have only one. */
@Serializable
enum class CardSide {
    @SerialName("few") FEW,
    @SerialName("pack") PACK,
    @SerialName("single") SINGLE,
}

/** Starting units: the card [unit], or [count] cards of a [tier]. [pick] is "highest" or "lowest" when the recruitment cost decides which. */
@Serializable
data class StartingCard(val side: CardSide, val count: Int, val unit: String? = null, val tier: Tier? = null, val pick: String? = null)

/** A Building tile on its place on the Town Board. Its [isReversed] side shows only the first of its two buildings. */
data class PlacedTile(val building: Building, val isReversed: Boolean, val name: LText)

/**
 * The tiles of buildings that this Town starts with. [given] are their kinds, or their names when only one faction has them, with the words
 * for them. A building that the Town does not have is left out.
 */
fun Town.startingTiles(given: List<Pair<String, LText>>): List<PlacedTile> = buildings.mapNotNull { tile ->
    // The kind stands for the first building of a tile. The second one, if there is any, is the one with the printed name.
    val first = given.firstOrNull { (kind, _) -> kind == tile.kind }
    val second = given.firstOrNull { (kind, _) -> kind == tile.name }
    val names = listOfNotNull(first, second).map { it.second }
    if (names.isEmpty()) return@mapNotNull null
    PlacedTile(tile, isReversed = tile.double && second == null, LText(names.joinToString(" + ") { it.en }, names.joinToString(" + ") { it[Lang.CS] }))
}

/**
 * One building that a player can put up. A tile with two buildings is built in two steps: after the first one, [isFirst], it lies on the board
 * with its reverse up, after the second one with its front.
 */
data class BuildingStep(val tile: Building, val isFirst: Boolean) {
    /** The word for it in a saved game: the printed name, or the kind of a first building, whose name no tile prints. */
    val id: String get() = if (isFirst) tile.kind else tile.name

    /** Null for a first building: its price stands only on the Town Board, too small to be read in the guides. */
    val cost: Cost? get() = tile.cost.takeIf { !isFirst }
}

/** Everything that can be built in this Town, from the left to the right. Of a tile with two buildings, the first one has to stand before the other. */
val Town.steps: List<BuildingStep> get() = buildings.flatMap { tile -> if (tile.double) listOf(BuildingStep(tile, true), BuildingStep(tile, false)) else listOf(BuildingStep(tile, false)) }

/** The places of tiles for the id of a drawing, for example "2+5r". An "r" means that the reverse lies up. */
fun boardPlaces(tiles: List<Pair<Building, Boolean>>): String = tiles.joinToString("+") { (tile, isReversed) -> "${tile.slot}${if (isReversed) "r" else ""}" }.ifEmpty { "-" }

/** The numbers on the income tracks of the Town Board. They are the same on the boards of all factions. */
object IncomeScale {
    val GOLD = (10..45 step 5).toList()
    val MATERIALS = (0..14 step 2).toList()
    val VALUABLES = (0..7).toList()
}
