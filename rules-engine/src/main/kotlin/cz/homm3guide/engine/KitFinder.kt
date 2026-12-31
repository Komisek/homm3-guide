// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.engine

import cz.homm3guide.content.CardSide
import cz.homm3guide.content.ContentRepository
import cz.homm3guide.content.GameUnit
import cz.homm3guide.content.Hero
import cz.homm3guide.content.KitPart
import cz.homm3guide.content.LText
import cz.homm3guide.content.Lang
import cz.homm3guide.content.PlacedTile
import cz.homm3guide.content.ProductFilter
import cz.homm3guide.content.ResourceSet
import cz.homm3guide.content.StartingCard
import cz.homm3guide.content.Take
import cz.homm3guide.content.TileNeed
import cz.homm3guide.content.Town
import cz.homm3guide.content.UnitKind
import cz.homm3guide.content.boardPlaces
import cz.homm3guide.content.startingTiles

/** Whose parts are meant: a faction and a Hero, as far as they are chosen. [owner] is the name for them on the page. */
internal data class KitSeat(val owner: LText, val faction: String?, val hero: Hero?)

/** What a game decides about the parts. [book] is the document with the scenario, [named] are the tiles when the rules name every single one, [buildings] the kinds and names of the starting buildings. */
internal class KitGame(
    val seats: List<KitSeat>,
    val book: String,
    val tiles: List<TileNeed> = emptyList(),
    val named: List<String> = emptyList(),
    val buildings: List<Pair<String, LText>> = emptyList(),
    val units: List<StartingCard> = emptyList(),
    val income: ResourceSet? = null,
    val level: Int = 1,
)

/** The cards of the first deck of a [hero], with their numbers. */
fun startingDeck(content: ContentRepository, hero: Hero): List<KitPart> {
    val game = KitGame(listOf(KitSeat(LText.same(hero.name), hero.faction, hero)), book = "")
    val cards = Take("might-magic-cards", label = LText(""), kit = listOf("statistics", "magic-arrow", "ability", "specialty-1"))
    return KitFinder(content, game, emptySet()).groups(cards, 0).flatMap { it.parts }
}

/**
 * Turns the words of the setup steps into single parts with pictures, and into the ids of our drawings (docs/pictures.md describes both).
 * What the scenario or the players leave open is not decided here: then there are all possible parts without a number, or none.
 */
internal class KitFinder(private val content: ContentRepository, private val game: KitGame, private val owned: Set<String>) {

    /** The parts of a [take] for one player. For the whole table, when [seat] is null, every player has a group. */
    fun groups(take: Take, seat: Int?): List<PartGroup> {
        val (common, own) = take.kit.partition { it in COMMON }
        val shared = take.parts + common.flatMap(::common)
        val groups = if (seat != null) {
            listOf(PartGroup(null, shared + own.flatMap { personal(it, game.seats[seat]) }))
        } else {
            listOf(PartGroup(null, shared)) + game.seats.map { one -> PartGroup(one.owner, own.flatMap { personal(it, one) }) }
        }
        return groups.filter { it.parts.isNotEmpty() }.map { it.copy(parts = summed(it.parts)) }
    }

    /** True when every player takes these parts for themselves. The words of a pile for everybody name fixed parts. */
    fun isPersonal(take: Take, seat: Int?): Boolean = seat != null && take.kit.any { it !in COMMON }

    /** Equal parts become one with the sum of their numbers. */
    private fun summed(parts: List<KitPart>): List<KitPart> = parts.groupBy { it.copy(count = null) }.map { (part, all) ->
        part.copy(count = if (all.any { it.count == null }) null else all.sumOf { it.count!! })
    }

    private fun seats(seat: Int?): List<KitSeat> = if (seat == null) game.seats else listOf(game.seats[seat])

    private fun common(word: String): List<KitPart> = when (word) {
        BOOK -> listOfNotNull(content.kits.books[game.book])
        else -> game.named.mapNotNull(::face) + game.tiles.flatMap(::tiles)
    }

    private fun personal(word: String, seat: KitSeat): List<KitPart> = when (word) {
        "hero-card" -> heroCards(seat)
        "statistics" -> listOf("attack" to seat.hero?.attack, "defense" to seat.hero?.defense, "power" to seat.hero?.power, "knowledge" to seat.hero?.knowledge)
            .filter { (_, count) -> count != 0 }.map { (card, count) -> shared(card, count) }
        "magic-arrow" -> listOf(shared("magic-arrow", seat.hero?.magicArrows))
        "starting-units" -> game.units.flatMap { units(it, seat) }
        "starting-buildings" -> buildings(seat).map { KitPart(it.building.pics[if (it.isReversed) 1 else 0], it.name, 1) }
        else -> content.kits.factions[seat.faction]?.get(word) ?: seat.hero?.let { content.kits.heroes[it.id]?.get(word) }.orEmpty()
    }

    private fun shared(word: String, count: Int?): KitPart = content.kits.shared.getValue(word).copy(count = count)

    private fun town(seat: KitSeat): Town? = seat.faction?.let(content::town)

    private fun buildings(seat: KitSeat): List<PlacedTile> = town(seat)?.startingTiles(game.buildings).orEmpty()

    /** The chosen side of the Hero card, or all Heroes that the faction could take. */
    private fun heroCards(seat: KitSeat): List<KitPart> {
        val filter = ProductFilter(owned)
        val heroes = seat.hero?.let { listOf(it) } ?: content.heroes.filter { it.faction == seat.faction && filter.fits(it.product) }
        return heroes.map { KitPart(it.pics.first(), LText.same(it.name), if (seat.hero == null) null else 1) }
    }

    // ------------------------------------------------------------------------------------------ units

    private fun units(card: StartingCard, seat: KitSeat): List<KitPart> {
        val town = town(seat) ?: return emptyList()
        val named = card.unit?.let(content::unit)
        if (named != null) return if (named.faction == null || named.faction == seat.faction) listOf(unit(named, card.side, card.count)) else emptyList()
        val cards = content.units.filter { it.kind == UnitKind.FACTION && it.faction == seat.faction && it.product == town.product && it.tier == card.tier }
        val chosen = if (card.pick == null) cards else picked(cards, card)
        // More cards than the scenario gives: the player chooses among them.
        return chosen.map { unit(it, card.side, if (chosen.size == card.count) 1 else null) }
    }

    /** The cards with the highest or the lowest cost. Cards that cost the same are all possible. */
    private fun picked(cards: List<GameUnit>, card: StartingCard): List<GameUnit> {
        fun gold(unit: GameUnit) = unit.recruit?.gold ?: 0
        val ordered = if (card.pick == "highest") cards.sortedByDescending(::gold) else cards.sortedBy(::gold)
        val last = ordered.getOrNull(card.count - 1)?.let(::gold) ?: return ordered
        return ordered.filterIndexed { index, unit -> index < card.count || gold(unit) == last }
    }

    private fun unit(unit: GameUnit, side: CardSide, count: Int?): KitPart {
        val name = LText(unit.name, unit.nameCs ?: unit.name)
        val front = unit.pics.first()
        return when (side) {
            CardSide.SINGLE -> KitPart(front, name, count)
            CardSide.FEW -> KitPart(front, content.phrase("setup.card-few", "unit" to name), count)
            CardSide.PACK -> KitPart(unit.pack ?: front, content.phrase("setup.card-pack", "unit" to name), count, instead = front.takeIf { unit.pack != null })
        }
    }

    // ------------------------------------------------------------------------------------------ tiles

    /** A single tile with its face. A Starting tile also says whose it is. */
    private fun face(id: String): KitPart? {
        val tile = content.tile(id) ?: return null
        val faction = tile.group?.takeIf { tile.kind == "starting" }?.let(content::factionName)
        val name = if (faction == null) LText.same(id) else LText("$id: ${faction.en}", "$id: ${faction[Lang.CS]}")
        return tile.pics.firstOrNull()?.let { KitPart(it, name, 1) }
    }

    /** Tiles that the scenario names lie here with their faces, all others with their backs. Every player has the Starting tile of the faction. */
    private fun tiles(need: TileNeed): List<KitPart> {
        val count = need.countFor(game.seats.size)
        if (need.type == "other") return listOfNotNull(need.variant?.let { shared(it, count) })
        if (count != null && need.ids.size in 1..count) return need.ids.mapNotNull(::face) + backs(need, count - need.ids.size)
        val factions = game.seats.map { it.faction }
        if (need.type == "starting" && need.ids.isEmpty() && count == factions.size && null !in factions) {
            return factions.mapNotNull { faction -> content.tiles.firstOrNull { it.kind == "starting" && it.group == faction }?.let { face(it.id) } }
        }
        return backs(need, count)
    }

    private fun backs(need: TileNeed, count: Int?): List<KitPart> {
        val picture = need.drawnBack?.let(content::backPicture)
        return if (picture == null || count == 0) emptyList() else listOf(KitPart(picture, tileType(content, need), count))
    }

    // ------------------------------------------------------------------------------------------ drawings

    /**
     * The ids of the drawings for the words of a step. The word "map" stays as it is, because the page shows the map of the scenario with
     * its key.
     */
    fun drawings(words: List<String>, seat: Int?): List<String> = words.flatMap { word ->
        when (word) {
            "map" -> listOfNotNull(word.takeIf { game.tiles.isNotEmpty() || game.named.isNotEmpty() })
            "rounds" -> listOf("track/1")
            "level" -> seats(seat).map { "level/${game.level}/${it.hero?.id ?: it.faction ?: NONE}" }
            "buildings" -> seats(seat).mapNotNull { one -> slots(one).takeIf { it != NONE }?.let { "town/${one.faction}/$NONE/$it" } }
            "income" -> seats(seat).map { "town/${it.faction ?: NONE}/${income()}/${slots(it)}" }
            else -> listOf(word)
        }
    }.distinct()

    /** Gold, materials and valuables, with a question mark for what the book does not print. */
    private fun income(): String = listOf(game.income?.gold, game.income?.materials, game.income?.valuables).joinToString("-") { it?.toString() ?: "?" }

    /** The places of the starting buildings on the Town Board. */
    private fun slots(seat: KitSeat): String = boardPlaces(buildings(seat).map { it.building to it.isReversed })

    companion object {
        /** The words for parts that do not depend on a player. */
        const val BOOK = "book"
        private val COMMON = setOf(BOOK, "tiles")
        private const val NONE = "-"
    }
}
