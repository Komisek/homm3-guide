// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.content

/** What a search result is. The order is also the order of preference between equally good results. */
enum class DocType {
    ARTICLE,
    RULING,
    TERM,
    SYMBOL,
    LOCATION,
    FAQ,
    SCENARIO,
    UNIT,
    HERO,
    BUILDING,
    TILE,
    STORAGE,
    COMPONENT,
}

/** One entry of the search index. [ref] is the id inside its type, for example "R-05" or "Castle/City Hall". */
data class SearchDocument(
    val type: DocType,
    val ref: String,
    val title: LText,
    val subtitle: LText? = null,
    val body: LText = LText(""),
    val headings: List<LText> = emptyList(),
    val keywords: List<String> = emptyList(),
    val products: List<String> = emptyList(),
)

/** Turns the content into search entries. Spoilers of the scenarios are left out on purpose. */
class SearchDocuments(private val content: ContentRepository) {

    fun all(): List<SearchDocument> = buildList {
        addAll(articles())
        addAll(rulings())
        addAll(terms())
        addAll(symbols())
        addAll(locations())
        addAll(faq())
        addAll(scenarios())
        addAll(units())
        addAll(heroes())
        addAll(buildings())
        addAll(tiles())
        addAll(components())
    }.map { it.copy(keywords = it.keywords + otherNames(it)) }

    /** Entries for a storage profile. They change with the user's profile, so they are not part of the stored index. */
    fun storage(profile: StorageProfile): List<SearchDocument> {
        val units = profile.boxes.flatMap { box ->
            box.units.map { unit ->
                SearchDocument(DocType.STORAGE, "unit/${unit.id}", unit.title, box.title, joined(unit.blocks), keywords = listOf(unit.id))
            }
        }
        val families = profile.families.map { family ->
            val places = family.units.mapNotNull { profile.unit(it)?.title }
            SearchDocument(
                DocType.STORAGE,
                "family/${family.box ?: "-"}/${family.family}",
                family.title,
                profile.box(family.box)?.title,
                joined(places + listOfNotNull(family.recognise, family.note)),
                keywords = listOfNotNull(family.family, profile.kind(family.family)?.name?.en, profile.kind(family.family)?.name?.cs),
            )
        }
        return families + units
    }

    private fun articles() = content.articles.articles.map { article ->
        val tables = article.blocks.filter { it.k == BlockKind.TABLE }.mapNotNull { block -> block.id?.let(content::table) }
        SearchDocument(
            type = DocType.ARTICLE,
            ref = article.id,
            title = article.title,
            subtitle = content.articles.groups.first { it.id == article.group }.title,
            body = joined(article.blocks),
            headings = article.blocks.filter { it.k == BlockKind.HEADING }.mapNotNull { it.t } + tables.map { it.title },
            keywords = article.aliases + article.terms.mapNotNull(content::term).flatMap { listOfNotNull(it.en, it.cs) },
            products = article.products,
        )
    }

    private fun rulings() = content.rulings.map { ruling ->
        SearchDocument(
            type = DocType.RULING,
            ref = ruling.id,
            title = ruling.title,
            subtitle = LText.same(ruling.id),
            body = joined(listOf(ruling.short) + ruling.claims.map { it.t } + ruling.options.map { it.t } + ruling.notes),
            keywords = listOf(ruling.id),
            products = ruling.products,
        )
    }

    private fun terms() = content.glossary.terms.map { term ->
        SearchDocument(
            type = DocType.TERM,
            ref = term.id,
            title = LText(term.en, term.cs),
            subtitle = term.cs?.let { LText(it, term.en) },
            keywords = listOfNotNull(term.en, term.cs),
            products = listOfNotNull(term.product),
        )
    }

    private fun symbols() = content.symbols.map { symbol ->
        SearchDocument(DocType.SYMBOL, symbol.id, symbol.name, body = symbol.text, products = symbol.products)
    }

    private fun locations() = content.locations.map { location ->
        SearchDocument(DocType.LOCATION, location.id, location.name, body = joined(location.blocks), products = location.products)
    }

    private fun faq() = content.faq.map { entry ->
        SearchDocument(
            type = DocType.FAQ,
            ref = entry.id,
            title = entry.q ?: entry.a.shortened(90),
            subtitle = LText.same(entry.id),
            body = entry.a,
            keywords = listOf(entry.id) + entry.tags,
        )
    }

    private fun scenarios() = content.scenarioHeads.map { head ->
        val scenario = content.scenario(head.id)
        val texts = if (scenario == null) emptyList() else buildList {
            addAll(scenario.win)
            addAll(scenario.loss)
            addAll(scenario.rules.filterNot { it.spoiler }.map { it.t })
            addAll(scenario.events.filterNot { it.spoiler }.map { it.t })
            scenario.limit?.let(::add)
            scenario.bonus?.let(::add)
            scenario.restriction?.let(::add)
        }
        SearchDocument(
            type = DocType.SCENARIO,
            ref = head.id,
            title = LText.same(head.title),
            subtitle = content.document(head.book)?.title,
            body = joined(texts),
            keywords = listOfNotNull(head.campaign?.name, head.campaign?.faction) + scenario?.heroes.orEmpty(),
            products = listOf(head.bookProduct),
        )
    }

    private fun units() = content.units.map { unit ->
        SearchDocument(
            type = DocType.UNIT,
            ref = unit.id,
            title = LText(unit.name, unit.nameCs),
            subtitle = unit.faction?.let(content::factionName) ?: content.product(unit.product)?.short,
            body = unit.ability ?: LText(""),
            keywords = listOfNotNull(unit.name, unit.nameCs, unit.faction, "unit", "jednotka"),
            products = listOf(unit.product),
        )
    }

    private fun heroes() = content.heroes.map { hero ->
        SearchDocument(
            type = DocType.HERO,
            ref = hero.id,
            title = LText.same(hero.name),
            subtitle = content.factionName(hero.faction),
            body = LText.same("${hero.heroClass}. ${hero.ability}. ${hero.specialty}."),
            keywords = listOf(hero.heroClass, hero.faction, hero.ability, hero.specialty, "hero", "hrdina"),
            products = listOf(hero.product),
        )
    }

    private fun buildings() = content.towns.flatMap { town ->
        town.buildings.map { building ->
            SearchDocument(
                type = DocType.BUILDING,
                ref = "${town.faction}/${building.name}",
                title = LText.same(building.name),
                subtitle = content.factionName(town.faction),
                keywords = listOf(town.faction, "building", "budova"),
                products = listOf(town.product),
            )
        }
    }

    private fun tiles() = content.tiles.map { tile ->
        SearchDocument(
            type = DocType.TILE,
            ref = tile.id,
            title = LText.same(tile.id),
            subtitle = content.product(tile.product)?.short,
            body = tile.note ?: LText(""),
            keywords = listOfNotNull(tile.id, tile.group, "tile", "dílek"),
            products = listOf(tile.product),
        )
    }

    private fun components() = content.components.products.flatMap { product ->
        product.sections.map { section ->
            SearchDocument(
                type = DocType.COMPONENT,
                ref = section.id,
                title = section.title,
                subtitle = content.product(product.product)?.short,
                body = LText(section.items.joinToString(", ") { it.name.en }, section.items.joinToString(", ") { it.name[Lang.CS] }),
                products = listOf(product.product),
            )
        }
    }

    private fun joined(blocks: List<Block>): LText = joined(blocks.mapNotNull { it.t })

    @JvmName("joinedTexts")
    private fun joined(texts: List<LText>): LText = LText(
        en = texts.joinToString(" ") { plain(it.en) },
        cs = texts.joinToString(" ") { plain(it[Lang.CS]) },
    )

    private fun LText.shortened(length: Int): LText = LText(en.shortened(length), cs?.shortened(length))

    private fun String.shortened(length: Int): String =
        if (this.length <= length) this else take(length).substringBeforeLast(' ') + " …"

    /** Other names of the same thing, for example "Designer's Commentary" for "Astrologers Answer". */
    private fun otherNames(document: SearchDocument): List<String> {
        val own = " " + TextNormalizer.indexText(document.title.en, document.title.cs, *document.keywords.toTypedArray()) + " "
        return aliasGroups.filter { group -> group.any { (folded, _) -> own.contains(" $folded ") } }.flatMap { group -> group.map { it.second } }
    }

    private val aliasGroups: List<List<Pair<String, String>>> by lazy {
        content.glossary.aliases.map { group -> group.map { TextNormalizer.indexText(it) to it } }
    }

    companion object {
        /** The text without the marks for bold print. */
        fun plain(text: String): String = text.replace("**", "")
    }
}
