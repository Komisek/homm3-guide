// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.content

import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer
import java.io.File

/** Where the content files are read from: the assets of the app, or a folder in the tests. */
fun interface ContentSource {
    /** Returns the text of a file such as "articles.json". Throws when it does not exist. */
    fun read(name: String): String
}

class FolderContentSource(private val folder: File) : ContentSource {
    override fun read(name: String): String = File(folder, name).readText()
}

/** Typed access to the bundled content. Every file is parsed once, when it is needed for the first time. */
class ContentRepository(private val source: ContentSource, private val json: Json = LENIENT) {

    val manifest: Manifest by file("manifest.json")
    val sources: Sources by file("sources.json")
    val products: List<Product> by file("products.json")
    val glossary: Glossary by file("glossary.json")
    val articles: Articles by file("articles.json")
    val rulings: List<Ruling> by file("rulings.json")
    val faq: List<FaqEntry> by file("faq.json")
    val units: List<GameUnit> by file("units.json")
    val heroes: List<Hero> by file("heroes.json")
    val towns: List<Town> by file("towns.json")
    val tiles: List<MapTile> by file("tiles.json")
    val locations: List<MapLocation> by file("locations.json")
    val symbols: List<GameSymbol> by file("symbols.json")
    val trays: List<Tray> by file("trays.json")
    val setup: List<SetupStep> by file("setup.json")
    val modules: List<ModuleParts> by file("modules.json")
    val phrases: Map<String, LText> by file("phrases.json")
    val tables: List<GuideTable> by file("tables.json")
    val engine: EngineData by file("engine.json")
    val storage: StorageProfile by file("storage.json")
    val scenarioHeads: List<ScenarioHead> by file("scenario-index.json")
    val tutorial: Tutorial by file("tutorial.json")

    /** Where the pictures of the components can be found. */
    val pictures: PictureBook by file("pictures.json")

    /** Explaining pictures by the place that shows them, for example "rules/combat/siege", "setup/map" or "location/mine". */
    val figures: Map<String, List<Figure>> by file("figures.json")

    /** The drawn maps of a scenario, one for every number of players that has a map of its own. */
    val maps: Map<String, List<ScenarioMap>> by file("maps.json")

    /** The parts of every faction, Hero and Mission Book. */
    val kits: Kits by file("kits.json")
    private val componentFile = file<ComponentCatalogue>("components.json")
    val components: ComponentCatalogue by componentFile

    /** The same without waiting: null as long as nobody has read the file. */
    val componentsIfLoaded: ComponentCatalogue? get() = if (componentFile.isInitialized()) componentFile.value else null

    private val books = mutableMapOf<String, List<Scenario>>()

    private val documentsById by lazy { sources.documents.associateBy { it.id } }
    private val productsById by lazy { products.associateBy { it.id } }
    private val articlesById by lazy { articles.articles.associateBy { it.id } }
    private val rulingsById by lazy { rulings.associateBy { it.id } }
    private val faqById by lazy { faq.associateBy { it.id } }
    private val termsById by lazy { glossary.terms.associateBy { it.id } }
    private val unitsById by lazy { units.associateBy { it.id } }
    private val heroesById by lazy { heroes.associateBy { it.id } }
    private val heroesByName by lazy { heroes.associateBy { it.name.lowercase() } }
    private val townsByFaction by lazy { towns.associateBy { it.faction } }
    private val tilesById by lazy { tiles.associateBy { it.id } }
    private val tileBacks by lazy { tiles.filter { it.pics.size > 1 }.groupBy({ it.drawnBack }, { it.pics[1] }).mapValues { (_, pics) -> pics.first() } }
    private val locationsById by lazy { locations.associateBy { it.id } }
    private val headsById by lazy { scenarioHeads.associateBy { it.id } }
    private val tablesById by lazy { tables.associateBy { it.id } }
    private val sectionsById by lazy { components.products.flatMap { it.sections }.associateBy { it.id } }

    fun document(id: String): SourceDocument? = documentsById[id]
    fun product(id: String): Product? = productsById[id]
    fun article(id: String): Article? = articlesById[id]
    fun ruling(id: String): Ruling? = rulingsById[id]
    fun faqEntry(id: String): FaqEntry? = faqById[id]
    fun term(id: String): Term? = termsById[id]
    fun unit(id: String): GameUnit? = unitsById[id]
    fun hero(id: String): Hero? = heroesById[id]
    fun heroByName(name: String): Hero? = heroesByName[name.lowercase()]
    fun town(faction: String): Town? = townsByFaction[faction]
    fun tile(id: String): MapTile? = tilesById[id]

    /** What the back of a tile looks like. [back] is written as in the maps, for example "IV-V/sea". */
    fun backPicture(back: String): String? = tileBacks[back]

    /** The kind of tile whose back this picture shows. */
    fun backOf(picture: String): String? = tileBacks.entries.firstOrNull { it.value == picture }?.key
    fun location(id: String): MapLocation? = locationsById[id]
    fun scenarioHead(id: String): ScenarioHead? = headsById[id]
    fun table(id: String): GuideTable? = tablesById[id]
    fun componentSection(id: String): ComponentSection? = sectionsById[id]
    fun tray(id: String): Tray? = trays.firstOrNull { it.id == id }

    /** All scenarios of a mission book, or an empty list for books without scenario data. */
    @Synchronized
    fun scenarios(book: String): List<Scenario> = books.getOrPut(book) {
        val name = "scenarios/$book.json"
        if (name in manifest.files) parse(name, serializer<List<Scenario>>()) else emptyList()
    }

    /** The full data of a scenario. Battlefield modes and the tutorial have none. */
    fun scenario(id: String): Scenario? {
        val head = scenarioHead(id) ?: return null
        return scenarios(head.book).firstOrNull { it.id == id }
    }

    /** All factions with their product, in the order of the products. */
    val factions: List<Pair<String, Product>> by lazy { products.flatMap { p -> p.factions.map { it to p } } }

    /** A sentence with its {placeholders} filled in. Values can be texts in two languages, numbers or strings. */
    fun phrase(key: String, vararg values: Pair<String, Any>): LText {
        val phrase = phrases[key] ?: error("Unknown phrase '$key'")
        fun fill(text: String, lang: Lang) = values.fold(text) { filled, (name, value) ->
            filled.replace("{$name}", if (value is LText) value[lang] else value.toString())
        }
        return LText(fill(phrase.en, Lang.EN), phrase.cs?.let { fill(it, Lang.CS) })
    }

    /** The name of a faction in both languages. */
    fun factionName(faction: String): LText = LText.same(faction).copy(cs = town(faction)?.nameCs ?: faction)

    private inline fun <reified T> file(name: String): Lazy<T> = lazy { parse(name, serializer<T>()) }

    private fun <T> parse(name: String, strategy: DeserializationStrategy<T>): T = try {
        json.decodeFromString(strategy, source.read(name))
    } catch (error: IllegalArgumentException) {
        throw IllegalStateException("Content file $name cannot be read: ${error.message}", error)
    }

    companion object {
        const val SCHEMA = 1

        /** For the app: a newer field in a file is no reason to crash. */
        val LENIENT = Json { ignoreUnknownKeys = true }

        /** For the tests: every field of the files must be known here. */
        val STRICT = Json { ignoreUnknownKeys = false }
    }
}
