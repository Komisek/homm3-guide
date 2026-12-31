// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.content

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// The classes in this file mirror the generated files in app/src/main/assets/content (see docs/content-pipeline.md).
// Short names (k, t, c, n) are the names used in the files.

@Serializable
data class Manifest(val schema: Int, val version: String, val files: List<String>, val counts: Map<String, Int>)

// ---------------------------------------------------------------------------------------------- sources and products

/** The official documents behind the content. [checked] is the day (ISO date) on which their addresses were last looked up. */
@Serializable
data class Sources(val checked: String, val documents: List<SourceDocument>, val links: List<SourceLink>)

/** An official document. [chip] is the short label on citation chips, [code] the code used in the authored files. */
@Serializable
data class SourceDocument(
    val id: String,
    val code: String,
    val kind: String,
    val title: LText,
    val chip: LText,
    val product: String,
    val url: String,
    val urlCs: String? = null,
    val pages: Int,
    val version: String? = null,
)

/** A link that is not a citable document. [kind] is "official" or "community". */
@Serializable
data class SourceLink(val id: String, val kind: String, val title: LText, val url: String)

@Serializable
data class Product(
    val id: String,
    val name: LText,
    val short: LText,
    val about: LText,
    val wave: Int,
    val factions: List<String> = emptyList(),
    val book: String? = null,
    val guide: String,
    val exampleBox: String? = null,
)

// ---------------------------------------------------------------------------------------------- rules reference

/** How sure a rule text is. See docs/content-pipeline.md. */
@Serializable
enum class RuleStatus {
    @SerialName("official") OFFICIAL,
    @SerialName("official-later-text") LATER_TEXT,
    @SerialName("official-conflict") CONFLICT,
    @SerialName("undefined") UNDEFINED,
    @SerialName("scenario-slip") SCENARIO_SLIP,
    @SerialName("our-reading") OUR_READING,
}

@Serializable
enum class BlockKind {
    @SerialName("s") SUMMARY,
    @SerialName("p") PARAGRAPH,
    @SerialName("li") BULLET,
    @SerialName("h") HEADING,
    @SerialName("w") CAUTION,
    @SerialName("st") STEP,
    @SerialName("t") TABLE,
    @SerialName("d") DIAGRAM,
    @SerialName("a") ACTION,
}

/**
 * One building block of a text. [id] names a table or a drawing, [n] is the number of a step. Steps and points may have an [icon].
 * An action, something that a player may do, always has one; it also says what it costs and where it is explained. [pic] shows the token
 * that pays for it.
 */
@Serializable
data class Block(
    val k: BlockKind,
    val t: LText? = null,
    val id: String? = null,
    val n: Int? = null,
    val c: List<Cite> = emptyList(),
    val icon: String? = null,
    val pic: String? = null,
    val cost: LText? = null,
    val link: Link? = null,
)

@Serializable
data class ArticleGroup(val id: String, val title: LText, val icon: String)

@Serializable
data class Article(
    val id: String,
    val group: String,
    val title: LText,
    val status: RuleStatus,
    val cites: List<Cite> = emptyList(),
    val rulings: List<String> = emptyList(),
    val related: List<Link> = emptyList(),
    val terms: List<String> = emptyList(),
    val aliases: List<String> = emptyList(),
    val products: List<String> = emptyList(),
    val blocks: List<Block>,
) {
    val summary: LText? get() = blocks.firstOrNull { it.k == BlockKind.SUMMARY }?.t
}

@Serializable
data class Articles(val groups: List<ArticleGroup>, val articles: List<Article>)

/** What one official text says about an open point. */
@Serializable
data class Claim(val c: Cite, val t: LText)

/** One reading that a table can choose. */
@Serializable
data class RulingOption(val id: String, val t: LText, val c: List<Cite> = emptyList())

@Serializable
data class Ruling(
    val id: String,
    val title: LText,
    val status: RuleStatus,
    val cites: List<Cite> = emptyList(),
    val products: List<String> = emptyList(),
    val related: List<Link> = emptyList(),
    val short: LText,
    val claims: List<Claim> = emptyList(),
    val options: List<RulingOption> = emptyList(),
    val default: String? = null,
    val notes: List<LText> = emptyList(),
) {
    fun option(id: String?): RulingOption? = options.firstOrNull { it.id == id }
}

@Serializable
enum class FaqRelation {
    @SerialName("adds") ADDS,
    @SerialName("clarifies") CLARIFIES,
    @SerialName("restates") RESTATES,
    @SerialName("new") NEW,
    @SerialName("changes") CHANGES,
    @SerialName("conflicts") CONFLICTS,
}

/** An official answer. [source] is "AA" (Additional Attachment) or "IS" (Introduction Scenario). */
@Serializable
data class FaqEntry(
    val id: String,
    val source: String,
    val section: String,
    val q: LText? = null,
    val a: LText,
    val relation: FaqRelation,
    val tags: List<String> = emptyList(),
    val cites: List<Cite> = emptyList(),
    val core: List<Cite> = emptyList(),
)

@Serializable
data class Glossary(val terms: List<Term>, val aliases: List<List<String>>)

/** A term of the game. [cs] is only filled when the official Czech form is verified. */
@Serializable
data class Term(
    val id: String,
    val category: String,
    val en: String,
    val cs: String? = null,
    val page: Int? = null,
    val pageCs: Int? = null,
    val link: Link? = null,
    val product: String? = null,
) {
    operator fun get(lang: Lang): String = if (lang == Lang.CS) cs ?: en else en
}

@Serializable
data class GuideTable(
    val id: String,
    val title: LText,
    val cites: List<Cite> = emptyList(),
    val columns: List<LText>,
    val rows: List<List<LText>>,
)

// ---------------------------------------------------------------------------------------------- units, heroes, towns

// "pics" are ids of pictures, see Pictures.kt: the front first, then the reverse where a document shows it.

@Serializable
data class Cost(val gold: Int = 0, val materials: Int = 0, val valuables: Int = 0) {
    operator fun plus(other: Cost) = Cost(gold + other.gold, materials + other.materials, valuables + other.valuables)
    operator fun times(count: Int) = Cost(gold * count, materials * count, valuables * count)
}

@Serializable
enum class Tier {
    @SerialName("bronze") BRONZE,
    @SerialName("silver") SILVER,
    @SerialName("gold") GOLD,
    @SerialName("azure") AZURE,
}

@Serializable
enum class UnitType {
    @SerialName("ground") GROUND,
    @SerialName("flying") FLYING,
    @SerialName("ranged") RANGED,
}

@Serializable
enum class UnitKind {
    @SerialName("faction_unit") FACTION,
    @SerialName("neutral_unit") NEUTRAL,
    @SerialName("summoned_unit") SUMMONED,
    @SerialName("creature_bank_unit") CREATURE_BANK,
    @SerialName("war_machine") WAR_MACHINE,
}

@Serializable
data class GameUnit(
    val id: String,
    val name: String,
    val nameCs: String? = null,
    val kind: UnitKind,
    val faction: String? = null,
    val product: String,
    val tier: Tier? = null,
    val type: UnitType? = null,
    val side: String,
    val attack: Int? = null,
    val defense: Int? = null,
    val hp: Int? = null,
    val initiative: Int? = null,
    val recruit: Cost? = null,
    val reinforce: Cost? = null,
    val ability: LText? = null,
    val abilityState: String? = null,
    /** What the official picture leaves unclear. */
    val doubt: LText? = null,
    /** War Machines only: Gold at a War Machine Factory and at a Trading Post. */
    val factoryPrice: Int? = null,
    val tradingPostPrice: Int? = null,
    val copies: Int? = null,
    val cites: List<Cite> = emptyList(),
    val pics: List<String> = emptyList(),
    /** The Pack side: a picture of the community, since no official document shows one in full. */
    val pack: String? = null,
    /** An official picture that shows the Pack sides of the whole faction, each of them very small. */
    val leaflet: String? = null,
    /** The model of the unit. The guide of the base game shows none of its unit models. */
    val model: String? = null,
) {
    operator fun get(lang: Lang): String = if (lang == Lang.CS) nameCs ?: name else name

    /** The data only holds the Few side of faction cards. */
    val hasPackSide: Boolean get() = kind == UnitKind.FACTION
}

@Serializable
data class Hero(
    val id: String,
    val name: String,
    @SerialName("class") val heroClass: String,
    val affinity: String,
    val faction: String,
    val product: String,
    val attack: Int,
    val defense: Int,
    val power: Int,
    val knowledge: Int,
    val ability: String,
    val specialty: String,
    val magicArrows: Int,
    val otherSide: String? = null,
    val pairVerified: Boolean = false,
    val cites: List<Cite> = emptyList(),
    val uncertain: List<String> = emptyList(),
    val pics: List<String> = emptyList(),
) {
    val isMagic: Boolean get() = affinity.equals("magic", ignoreCase = true)

    /** Four kinds of Statistic cards, the Magic Arrow cards, the first Specialty card and the starting Ability. */
    val startingDeckSize: Int get() = attack + defense + power + knowledge + magicArrows + 2
}

/**
 * A Building tile. [slot] is its place on the Town Board, counted from the left. [kind] is what its sign means: "bronze", "silver" or "gold"
 * for the Dwellings, "citadel", "city-hall", "mage-guild", or "faction". A [double] tile holds two buildings: its reverse shows the one
 * of its [kind], its front shows both of them.
 */
@Serializable
data class Building(
    val name: String,
    val slot: Int? = null,
    val kind: String,
    val double: Boolean = false,
    val cost: Cost,
    val uncertain: List<String> = emptyList(),
    val pics: List<String> = emptyList(),
)

/** A faction with its Town Board. The numbers on the income tracks are in [IncomeScale]. */
@Serializable
data class Town(
    val faction: String,
    val nameCs: String? = null,
    val product: String,
    val cites: List<Cite> = emptyList(),
    val buildings: List<Building> = emptyList(),
    val pics: List<String> = emptyList(),
) {
    operator fun get(lang: Lang): String = if (lang == Lang.CS) nameCs ?: faction else faction
}

// ---------------------------------------------------------------------------------------------- map and components

@Serializable
data class MapTile(
    val id: String,
    val product: String,
    val kind: String,
    val back: String,
    val group: String? = null,
    val element: String? = null,
    val note: LText? = null,
    val cites: List<Cite> = emptyList(),
    val pics: List<String> = emptyList(),
)

@Serializable
data class MapLocation(
    val id: String,
    val name: LText,
    val category: String,
    val icon: String,
    val cites: List<Cite> = emptyList(),
    val products: List<String> = emptyList(),
    val rulings: List<String> = emptyList(),
    val related: List<Link> = emptyList(),
    val blocks: List<Block>,
    val pics: List<String> = emptyList(),
)

@Serializable
data class GameSymbol(
    val id: String,
    val group: String,
    val name: LText,
    val icon: String,
    val text: LText,
    val cites: List<Cite> = emptyList(),
    val products: List<String> = emptyList(),
    val related: List<Link> = emptyList(),
    val pics: List<String> = emptyList(),
)

@Serializable
data class ComponentCatalogue(val products: List<ProductComponents>, val issues: List<ComponentIssue> = emptyList()) {
    /** The parts of one storage family: its sections, each with only the parts that belong there. */
    fun of(family: String): List<ProductComponents> = products.mapNotNull { product ->
        product.sections.mapNotNull { it.only(family) }.takeIf { it.isNotEmpty() }?.let { ProductComponents(product.product, it) }
    }

    /** Slips of the guide on the pages of a section. */
    fun issues(section: ComponentSection): List<ComponentIssue> =
        issues.filter { issue -> issue.product == section.product && section.cites.any { issue.page in it.first..it.last } }
}

@Serializable
data class ProductComponents(val product: String, val sections: List<ComponentSection>)

/**
 * A heading of a Content Guide with its parts. [total] is the printed number, [sum] the sum of the items; [agree] is false when
 * the two differ. [family] names the storage family that the parts belong to.
 */
@Serializable
data class ComponentSection(
    val id: String,
    val title: LText,
    val category: String,
    val family: String,
    val total: Int? = null,
    val sum: Int? = null,
    val agree: Boolean = true,
    val size: String? = null,
    val items: List<ComponentItem> = emptyList(),
    val cites: List<Cite> = emptyList(),
) {
    /** Ids start with the product, for example "core/dice-p31". */
    val product: String get() = id.substringBefore('/')

    /** How many pieces there are: the printed number, or what the list adds up to. */
    val pieces: Int? get() = total ?: sum

    /** The families of all parts. Most sections have only one. */
    val families: List<String> get() = if (items.isEmpty()) listOf(family) else items.map { it.family ?: family }.distinct()

    /** The section without the parts of other families, or null when nothing is left. */
    fun only(family: String): ComponentSection? {
        if (families == listOf(family)) return this
        val own = items.filter { (it.family ?: this.family) == family }
        if (own.isEmpty()) return null
        return copy(items = own, total = null, sum = if (own.any { it.count == null }) null else own.sumOf { it.count!! }, agree = true)
    }
}

/**
 * [family] is only set when the part belongs somewhere else than the rest of its section. A set of building tiles has the fronts
 * of all its tiles in [pics], then the reverse sides.
 */
@Serializable
data class ComponentItem(
    val name: LText,
    val count: Int? = null,
    val page: Int? = null,
    val family: String? = null,
    val pics: List<String> = emptyList(),
)

@Serializable
data class ComponentIssue(val product: String, val page: Int, val text: LText)

@Serializable
data class Tray(val id: String, val box: String, val guide: String, val page: Int, val cavities: List<Cavity>, val pic: String? = null)

/**
 * A place for a model in a tray insert. [group] is the faction, or the heading of the Trays Guide, which then has a
 * [groupName]. [unit] is the id of the unit card. [at] are the places of its code in the picture of the tray, each as x and y in
 * 1/10000 of the picture. [pics] show the model; of a Hero there are both models of the faction, because no guide tells them apart.
 */
@Serializable
data class Cavity(
    val code: String,
    val name: LText,
    val kind: String,
    val group: String? = null,
    val groupName: LText? = null,
    val product: String? = null,
    val unit: String? = null,
    val note: LText? = null,
    val at: List<List<Int>> = emptyList(),
    val pics: List<String> = emptyList(),
)

// ---------------------------------------------------------------------------------------------- numbers for the engine

@Serializable
data class EngineData(
    val levels: List<LevelRow>,
    /** Field level I..VII, then difficulty, then tier: how many neutral cards are drawn. */
    val fieldDifficulty: Map<String, Map<String, Map<String, Int>>>,
    val trade: List<TradeRate>,
    val startingBonus: Map<String, LText>,
    val victoryPoints: List<VictoryPoint>,
)

@Serializable
data class LevelRow(val level: Int, val hand: Int, val expert: Int, val gain: LText, val kind: String)

@Serializable
data class TradeRate(val sell: String, val buy: String, val give: Int, val get: Int)

/** A row of the Victory Point table. [per] things are needed for the points; [once] rows count at most one time. */
@Serializable
data class VictoryPoint(val text: LText, val points: Int, val per: Int = 1, val once: Boolean = false)

// ---------------------------------------------------------------------------------------------- setup and storage

@Serializable
data class SetupStep(
    val id: String,
    val n: Int? = null,
    val title: LText,
    val slot: String? = null,
    val perPlayer: Boolean = false,
    /** The games that have this step: "standard", "adventure", "skirmish". Empty stands for standard games only. */
    val modes: List<String> = emptyList(),
    val cites: List<Cite> = emptyList(),
    val related: List<Link> = emptyList(),
    val rulings: List<String> = emptyList(),
    val take: List<Take> = emptyList(),
    /** Our drawings of where the parts go, see docs/pictures.md. */
    val draw: List<String> = emptyList(),
    val blocks: List<Block> = emptyList(),
)

/** What an expansion adds to the table when its rules are used. [id] is the product. */
@Serializable
data class ModuleParts(val id: String, val take: List<Take>, val related: List<Link> = emptyList())

/**
 * A component to fetch. [family] leads to the storage profile. [parts] are the same in every game, the words in [kit] depend on the game.
 * [more] are the expansions that add to the piles of the base game. The parts of a scenario say [from] which products they are.
 */
@Serializable
data class Take(
    val family: String,
    val count: Int? = null,
    val label: LText,
    val parts: List<KitPart> = emptyList(),
    val kit: List<String> = emptyList(),
    val more: List<String> = emptyList(),
    val from: List<String> = emptyList(),
)

@Serializable
enum class Confidence {
    @SerialName("photo") PHOTO,
    @SerialName("inventory") INVENTORY,
    @SerialName("inferred") INFERRED,
    @SerialName("unknown") UNKNOWN,
    @SerialName("user") USER,
}

@Serializable
data class StorageProfile(
    val id: String,
    val title: LText,
    val note: LText? = null,
    val boxes: List<StorageBox>,
    val kinds: List<ComponentKind>,
    val families: List<StorageFamily>,
    val packing: List<PackingOrder> = emptyList(),
    val gaps: List<StorageGap> = emptyList(),
) {
    fun box(id: String?): StorageBox? = boxes.firstOrNull { it.id == id }
    fun unit(id: String?): StorageUnit? = boxes.firstNotNullOfOrNull { box -> box.units.firstOrNull { it.id == id } }
    fun boxOfUnit(id: String?): StorageBox? = boxes.firstOrNull { box -> box.units.any { it.id == id } }

    /** The place of a tray of the publisher, see [Tray.id]. */
    fun unitOfTray(tray: String): StorageUnit? = boxes.firstNotNullOfOrNull { box -> box.units.firstOrNull { it.tray == tray } }
    fun kind(id: String?): ComponentKind? = kinds.firstOrNull { it.id == id }

    /** A family can have a place in every box, for example map tiles in both. */
    fun family(id: String): List<StorageFamily> = families.filter { it.family == id }

    /**
     * Where a family lies in the boxes that hold one of the [products], in the order of the boxes. A place that the user has
     * recorded counts for every product.
     */
    fun places(family: String, products: Collection<String>): List<StorageFamily> {
        val order = boxes.filter { box -> box.products.any { it in products } }.map { it.id }
        return family(family).filter { it.box == null || it.box in order || it.confidence == Confidence.USER }.sortedBy { order.indexOf(it.box) }
    }

    /** The same components without any place: the start for people who do not use the example. */
    fun withoutPlaces(title: LText): StorageProfile = StorageProfile(
        id = NO_PLACES,
        title = title,
        boxes = emptyList(),
        kinds = kinds,
        families = kinds.map { StorageFamily(it.id, title = it.name, recognise = it.recognise, confidence = Confidence.UNKNOWN) },
    )

    /** Adds what this profile does not know yet, for example because a file comes from an older version of the app. */
    fun withKinds(known: List<ComponentKind>): StorageProfile {
        val new = known.filter { kind(it.id) == null }
        return copy(kinds = kinds + new, families = families + new.map { StorageFamily(it.id, title = it.name, recognise = it.recognise, confidence = Confidence.UNKNOWN) })
    }

    /**
     * The profile for somebody else. Places that the user recorded turn into ordinary ones with the word of a written list,
     * so the next owner can put own records on top of them.
     */
    fun published(title: LText): StorageProfile {
        fun name(id: String) = if (id.startsWith(RECORDED)) NOTED + id.removePrefix(RECORDED) else id
        fun word(confidence: Confidence) = if (confidence == Confidence.USER) Confidence.INVENTORY else confidence
        return copy(
            id = PUBLISHED,
            title = title,
            boxes = boxes.map { box ->
                box.copy(
                    id = name(box.id),
                    units = box.units.map { it.copy(id = name(it.id), confidence = word(it.confidence), layer = if (it.layer == USER_LAYER) 0 else it.layer) },
                )
            },
            families = families.map { it.copy(box = it.box?.let(::name), units = it.units.map(::name), confidence = word(it.confidence)) },
        )
    }

    /** Puts places recorded by the user over the ones of the profile. A family with a recorded place has only that one. */
    fun with(places: List<UserPlace>): StorageProfile = places.fold(this) { profile, place -> profile.with(place) }

    private fun with(place: UserPlace): StorageProfile {
        val kind = kind(place.family) ?: return this
        val unit = StorageUnit(RECORDED + place.family, LText.same(place.place), Confidence.USER, layer = USER_LAYER)
        val old = boxes.firstOrNull { it.title.en.equals(place.box, true) || it.title.cs.equals(place.box, true) }
        val box = old ?: StorageBox(RECORDED + place.box.lowercase(), LText.same(place.box))
        val filled = box.copy(units = box.units + unit)
        return copy(
            boxes = if (old == null) boxes + filled else boxes.map { if (it.id == old.id) filled else it },
            families = families.filter { it.family != place.family } +
                StorageFamily(kind.id, box.id, listOf(unit.id), kind.name, kind.recognise, confidence = Confidence.USER),
        )
    }

    companion object {
        const val NO_PLACES = "none"
        const val PUBLISHED = "published"
        private const val RECORDED = "user/"
        private const val NOTED = "noted/"

        /** Recorded places are listed after the layers that the profile describes. */
        const val USER_LAYER = 99
    }
}

/** Where the user keeps a family of components: the name of the box and the place inside, in their own words. */
@Serializable
data class UserPlace(val family: String, val box: String, val place: String)

@Serializable
data class StorageBox(
    val id: String,
    val title: LText,
    val products: List<String> = emptyList(),
    val blocks: List<Block> = emptyList(),
    val units: List<StorageUnit> = emptyList(),
)

/** A tray, small box, bag or compartment inside a box. Layer 1 lies on top. [state] is "sealed", "unpunched" or null. */
@Serializable
data class StorageUnit(
    val id: String,
    val title: LText,
    val confidence: Confidence,
    val layer: Int = 0,
    val tray: String? = null,
    val state: String? = null,
    val blocks: List<Block> = emptyList(),
)

/** A family of components in general, whatever box it lies in. */
@Serializable
data class ComponentKind(val id: String, val name: LText, val recognise: LText? = null)

/** Where a family of components (for example "neutral-units") is kept. */
@Serializable
data class StorageFamily(
    val family: String,
    val box: String? = null,
    val units: List<String> = emptyList(),
    val title: LText,
    val recognise: LText? = null,
    val note: LText? = null,
    val confidence: Confidence,
)

@Serializable
data class PackingOrder(
    val box: String,
    val confidence: Confidence,
    val steps: List<PackingStep>,
    val blocks: List<Block> = emptyList(),
)

@Serializable
data class PackingStep(val t: LText, val units: List<String> = emptyList())

@Serializable
data class StorageGap(val box: String, val gap: LText, val why: LText, val fix: LText)

// ---------------------------------------------------------------------------------------------- scenarios

@Serializable
data class PlayerRange(val min: Int? = null, val max: Int? = null) {
    fun contains(players: Int): Boolean = players >= (min ?: 1) && players <= (max ?: Int.MAX_VALUE)
}

/** Either a fixed number of rounds, a printed range, or one number per difficulty. */
@Serializable
data class GameLength(
    val rounds: Int? = null,
    val min: Int? = null,
    val max: Int? = null,
    val easy: Int? = null,
    val normal: Int? = null,
    val hard: Int? = null,
    val impossible: Int? = null,
) {
    fun byDifficulty(difficulty: String): Int? = when (difficulty) {
        "easy" -> easy
        "normal" -> normal
        "hard" -> hard
        "impossible" -> impossible
        else -> null
    }

    val perDifficulty: Boolean get() = listOfNotNull(easy, normal, hard, impossible).isNotEmpty()
}

@Serializable
data class CampaignRef(val id: String, val name: String, val faction: String, val index: Int, val of: Int)

/** What the players start with in a mode that has no scenario page. */
@Serializable
data class StartValues(val level: Int, val resources: ResourceSet? = null, val income: ResourceSet? = null)

@Serializable
data class ScenarioHead(
    val id: String,
    val kind: String,
    val book: String,
    val bookProduct: String,
    val number: Int,
    val title: String,
    val mode: String,
    val campaign: CampaignRef? = null,
    val players: PlayerRange,
    val length: GameLength? = null,
    val pages: String,
    val products: List<String>,
    val optional: List<String> = emptyList(),
    val rulings: List<String> = emptyList(),
    val tiles: Int? = null,
    val start: StartValues? = null,
) {
    val firstPage: Int get() = pages.substringBefore('-').toInt()
    val lastPage: Int get() = pages.substringAfter('-').toInt()
}

@Serializable
data class TileNeed(
    val type: String,
    val back: String? = null,
    val variant: String? = null,
    val count: Int? = null,
    val byPlayers: Map<String, Int> = emptyMap(),
    val ids: List<String> = emptyList(),
    val note: LText? = null,
) {
    /** The printed count for this number of players, or null when the book prints none. */
    fun countFor(players: Int): Int? = count ?: byPlayers["$players"]

    /** The back of these tiles as the maps write it, or null for a token. */
    val drawnBack: String?
        get() {
            val levels = back ?: LEVELS[type] ?: return null
            return if (variant == "sea" || variant == "subterranean") "$levels/$variant" else levels
        }

    private companion object {
        val LEVELS = mapOf("starting" to "I", "far" to "II-III", "near" to "IV-V", "center" to "VI-VII")
    }
}

/** Resources or income as printed. Null means that the book does not name this resource. */
@Serializable
data class ResourceSet(
    val gold: Int? = null,
    val materials: Int? = null,
    val valuables: Int? = null,
    val note: LText? = null,
) {
    val isPrinted: Boolean get() = gold != null || materials != null || valuables != null
}

@Serializable
data class ScenarioRule(val t: LText, @SerialName("when") val phase: String, val spoiler: Boolean = false)

@Serializable
data class ScenarioEvent(
    @SerialName("when") val time: LText,
    val round: Int? = null,
    val t: LText,
    val spoiler: Boolean = false,
)

/** A point that the printed scenario leaves open. */
@Serializable
data class OpenPoint(val t: LText, val c: Cite? = null, val spoiler: Boolean = false)

@Serializable
data class Scenario(
    val id: String,
    val title: String,
    val mode: String,
    val book: String,
    val pages: String,
    val players: PlayerRange,
    val teams: LText? = null,
    val length: GameLength? = null,
    val restriction: LText? = null,
    val heroes: List<String> = emptyList(),
    val tiles: List<TileNeed> = emptyList(),
    val pool: LText? = null,
    val layoutPage: Int? = null,
    val layout: LText? = null,
    val resources: ResourceSet? = null,
    val income: ResourceSet? = null,
    val buildings: List<LText> = emptyList(),
    /** For every one of the [buildings] its kind, or its name when only one faction has it. */
    val buildingKinds: List<String> = emptyList(),
    val units: List<LText> = emptyList(),
    /** For every one of the [units] the cards that are meant. */
    val unitCards: List<StartingCard> = emptyList(),
    val bonus: LText? = null,
    val ai: LText? = null,
    val rules: List<ScenarioRule> = emptyList(),
    val win: List<LText> = emptyList(),
    val loss: List<LText> = emptyList(),
    val limit: LText? = null,
    val events: List<ScenarioEvent> = emptyList(),
    val special: List<LText> = emptyList(),
    val carry: LText? = null,
    val startLevel: Int = 1,
    val maxLevel: Int = 7,
    /** "resource" when every round is a Resource round. */
    val roundTypes: String? = null,
    val slips: List<Block> = emptyList(),
    val open: List<OpenPoint> = emptyList(),
    /** The parts that only this scenario needs, such as the cards of the enemies. */
    val take: List<Take> = emptyList(),
)

// ---------------------------------------------------------------------------------------------- tutorial

@Serializable
data class Tutorial(
    val id: String,
    val title: LText,
    val players: PlayerRange,
    val sides: List<TutorialSide>,
    val choice: LText? = null,
    val components: List<TutorialComponent>,
    val tiles: List<TutorialTile>,
    val decks: List<TutorialDeck>,
    val resources: Map<String, Int>,
    val income: Map<String, Int>,
    val setup: List<TutorialStep>,
    val round: List<TutorialStep>,
    val later: List<TutorialNote>,
    val deviations: List<TutorialNote>,
    val win: LText? = null,
    val limit: LText? = null,
)

@Serializable
data class TutorialSide(
    val player: LText,
    val faction: String,
    val hero: String,
    val ability: String,
    val specialty: String,
    val cites: List<Cite> = emptyList(),
)

@Serializable
data class TutorialComponent(val name: LText, val count: Int? = null)

@Serializable
data class TutorialTile(val id: String, val t: LText)

@Serializable
data class TutorialDeck(val player: String, val cards: List<DeckCard>)

@Serializable
data class DeckCard(val name: LText, val count: Int)

/** A step of the tutorial. [who] is the side that acts; [exception] marks steps that differ from the normal rules. */
@Serializable
data class TutorialStep(
    val n: Int,
    val take: List<Take> = emptyList(),
    val draw: List<String> = emptyList(),
    val title: LText? = null,
    val who: String? = null,
    val t: LText,
    val exception: Boolean = false,
    val c: List<Cite> = emptyList(),
)

@Serializable
data class TutorialNote(val t: LText, val c: List<Cite> = emptyList())
