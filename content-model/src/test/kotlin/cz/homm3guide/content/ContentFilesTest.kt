// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.content

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Reads every shipped file with the real models and follows every reference. */
class ContentFilesTest {
    private val content = TestContent.repository

    @Test
    fun `the manifest names exactly the files that are shipped`() {
        val onDisk = TestContent.folder.walkTopDown().filter { it.isFile }
            .map { it.relativeTo(TestContent.folder).invariantSeparatorsPath }.filter { it != "manifest.json" }.toSortedSet()
        assertEquals(onDisk, content.manifest.files.toSortedSet())
        assertEquals(ContentRepository.SCHEMA, content.manifest.schema)
        assertTrue(content.manifest.version.matches(Regex("[0-9a-f]{12}")))
    }

    @Test
    fun `all files can be read and hold what the manifest promises`() {
        val counts = content.manifest.counts
        assertEquals(counts["articles"], content.articles.articles.size)
        assertEquals(counts["rulings"], content.rulings.size)
        assertEquals(counts["faq"], content.faq.size)
        assertEquals(counts["terms"], content.glossary.terms.size)
        assertEquals(counts["units"], content.units.size)
        assertEquals(counts["heroes"], content.heroes.size)
        assertEquals(counts["towns"], content.towns.size)
        assertEquals(counts["tiles"], content.tiles.size)
        assertEquals(counts["locations"], content.locations.size)
        assertEquals(counts["symbols"], content.symbols.size)
        assertEquals(counts["scenarios"], content.scenarioHeads.size)
        assertTrue(content.components.products.isNotEmpty())
        assertTrue(content.trays.isNotEmpty())
        assertTrue(content.phrases.isNotEmpty())
        assertEquals(24, content.tutorial.setup.size)
        assertEquals(33, content.tutorial.round.size)
    }

    @Test
    fun `the numbers of the game are complete`() {
        assertEquals(10, content.towns.size)
        assertEquals(64, content.heroes.size)
        assertEquals(12, content.products.size)
        assertEquals(10, content.factions.size)
        assertEquals((1..7).toList(), content.engine.levels.map { it.level })
        assertEquals(listOf("I", "II", "III", "IV", "V", "VI", "VII"), content.engine.fieldDifficulty.keys.toList())
        content.engine.fieldDifficulty.values.forEach { assertEquals(listOf("easy", "normal", "hard", "impossible"), it.keys.toList()) }
        assertEquals("every pair of the three resources can be traded", 6, content.engine.trade.map { it.sell to it.buy }.toSet().size)
    }

    @Test
    fun `ids are unique`() {
        unique("article", content.articles.articles.map { it.id })
        unique("ruling", content.rulings.map { it.id })
        unique("faq", content.faq.map { it.id })
        unique("term", content.glossary.terms.map { it.id })
        unique("unit", content.units.map { it.id })
        unique("hero", content.heroes.map { it.id })
        unique("tile", content.tiles.map { it.id })
        unique("location", content.locations.map { it.id })
        unique("symbol", content.symbols.map { it.id })
        unique("scenario", content.scenarioHeads.map { it.id })
        unique("setup step", content.setup.map { it.id })
        unique("component section", content.components.products.flatMap { p -> p.sections.map { it.id } })
    }

    @Test
    fun `every page reference names an existing page`() {
        val cites = allBlocks().flatMap { it.c } +
            content.articles.articles.flatMap { it.cites } +
            content.rulings.flatMap { r -> r.cites + r.claims.map { it.c } + r.options.flatMap { it.c } } +
            content.faq.flatMap { it.cites + it.core } +
            content.units.flatMap { it.cites } + content.heroes.flatMap { it.cites } + content.towns.flatMap { it.cites } +
            content.tiles.flatMap { it.cites } + content.locations.flatMap { it.cites } + content.symbols.flatMap { it.cites } +
            content.tables.flatMap { it.cites } + content.setup.flatMap { it.cites } +
            content.components.products.flatMap { p -> p.sections.flatMap { it.cites } } +
            allScenarios().flatMap { s -> s.open.mapNotNull { it.c } } +
            content.tutorial.setup.flatMap { it.c } + content.tutorial.round.flatMap { it.c }
        assertTrue(cites.size > 1500)
        for (cite in cites) {
            val document = content.document(cite.document)
            assertNotNull("unknown document in $cite", document)
            assertTrue("$cite is outside of the document", cite.last <= document!!.pages)
        }
    }

    @Test
    fun `every link leads somewhere`() {
        val links = content.articles.articles.flatMap { a -> a.related.map { a.id to it } } +
            content.rulings.flatMap { r -> r.related.map { r.id to it } } +
            content.locations.flatMap { l -> l.related.map { l.id to it } } +
            content.symbols.flatMap { s -> s.related.map { s.id to it } } +
            content.setup.flatMap { s -> s.related.map { s.id to it } } +
            content.glossary.terms.mapNotNull { t -> t.link?.let { t.id to it } }
        assertTrue(links.size > 300)
        val screens = setOf("symbols", "locations", "units", "towns", "tiles", "campaigns", "heroes", "tutorial", "glossary", "scenarios")
        for ((from, link) in links) {
            val found = when (link.kind) {
                Link.ARTICLE -> content.article(link.target) != null
                Link.RULING -> content.ruling(link.target) != null
                Link.FAQ -> content.faqEntry(link.target) != null
                Link.LOCATION -> content.location(link.target) != null
                Link.SCREEN -> link.target in screens
                else -> false
            }
            assertTrue("$from links to $link, which does not exist", found)
        }
    }

    @Test
    fun `names of terms, rulings, products, tables and groups exist`() {
        val groups = content.articles.groups.map { it.id }.toSet()
        for (article in content.articles.articles) {
            assertTrue(article.id, article.group in groups)
            article.terms.forEach { assertNotNull("${article.id}: term $it", content.term(it)) }
            article.rulings.forEach { assertNotNull("${article.id}: ruling $it", content.ruling(it)) }
            assertNotNull("${article.id} has no summary", article.summary)
        }
        allBlocks().filter { it.k == BlockKind.TABLE }.forEach { assertNotNull("table ${it.id}", content.table(it.id!!)) }
        val products = content.products.map { it.id }.toSet()
        val used = content.articles.articles.flatMap { it.products } + content.rulings.flatMap { it.products } + content.units.map { it.product } +
            content.heroes.map { it.product } + content.towns.map { it.product } + content.tiles.map { it.product } +
            content.locations.flatMap { it.products } + content.symbols.flatMap { it.products } + content.components.products.map { it.product } +
            content.scenarioHeads.flatMap { it.products + it.optional } +
            content.storage.boxes.flatMap { it.products } + content.glossary.terms.mapNotNull { it.product }
        assertEquals(emptySet<String>(), used.toSet() - products)
        content.scenarioHeads.flatMap { it.rulings }.forEach { assertNotNull(it, content.ruling(it)) }
        content.locations.flatMap { it.rulings }.forEach { assertNotNull(it, content.ruling(it)) }
    }

    @Test
    fun `tables have as many cells as columns`() {
        content.tables.forEach { table -> table.rows.forEach { assertEquals(table.id, table.columns.size, it.size) } }
    }

    @Test
    fun `an open ruling offers at least two readings and its preselected one exists`() {
        for (ruling in content.rulings) {
            if (ruling.options.isEmpty()) {
                assertEquals(ruling.id, null, ruling.default)
                continue
            }
            assertTrue(ruling.id, ruling.options.size >= 2)
            if (ruling.default != null) assertNotNull("${ruling.id}: ${ruling.default}", ruling.option(ruling.default))
        }
    }

    @Test
    fun `the two sides of a Hero card point to each other`() {
        for (hero in content.heroes) assertEquals(hero.id, hero.id, content.hero(hero.otherSide!!)?.otherSide)
    }

    @Test
    fun `scenario data exists for every scenario except the tutorial and the Battlefield modes`() {
        for (head in content.scenarioHeads) {
            val scenario = content.scenario(head.id)
            if (head.kind == "tutorial" || head.kind == "battlefield-mode") {
                assertEquals(head.id, null, scenario)
                continue
            }
            assertNotNull(head.id, scenario)
            scenario!!
            assertEquals(head.id, head.title, scenario.title)
            assertTrue("${head.id} has no victory condition", scenario.win.isNotEmpty())
            scenario.tiles.flatMap { it.ids }.forEach { assertNotNull("${head.id}: tile $it", content.tile(it)) }
            val pages = content.document(head.book)!!.pages
            assertTrue(head.id, head.lastPage <= pages && (scenario.layoutPage ?: 1) <= pages)
        }
    }

    @Test
    fun `campaigns are complete and in order`() {
        content.scenarioHeads.mapNotNull { it.campaign }.groupBy { it.id }.forEach { (id, parts) ->
            assertEquals(id, (1..parts.first().of).toList(), parts.map { it.index })
        }
    }

    @Test
    fun `our own texts exist in both languages`() {
        val texts = allBlocks().mapNotNull { it.t } + content.articles.articles.map { it.title } + content.articles.groups.map { it.title } +
            content.rulings.flatMap { r -> listOf(r.title, r.short) + r.claims.map { it.t } + r.options.map { it.t } + r.notes } +
            content.setup.flatMap { s -> listOf(s.title) + s.take.map { it.label } } + content.phrases.values +
            content.symbols.flatMap { listOf(it.name, it.text) } + content.storage.families.map { it.title }
        assertTrue("only ${texts.size} texts", texts.size > 1500)
        texts.forEach { assertNotNull("no Czech text: ${it.en}", it.cs) }
    }

    @Test
    fun `no text is empty or keeps marks of the source format`() {
        val marks = Regex("(^[~=\\[]|\\[\\[|]]|@@|\\||^\\s|\\s$)")
        allBlocks().flatMap { listOfNotNull(it.t, it.cost) }.flatMap { listOf(it.en, it.cs!!) }.forEach { text ->
            assertTrue("empty text", text.isNotBlank())
            assertTrue("marks of the source format in: $text", !marks.containsMatchIn(text))
            assertEquals("unbalanced bold marks in: $text", 0, Regex("\\*\\*").findAll(text).count() % 2)
        }
    }

    private fun allScenarios() = content.scenarioHeads.map { it.book }.distinct().flatMap(content::scenarios)

    private fun allBlocks(): List<Block> = content.articles.articles.flatMap { it.blocks } + content.locations.flatMap { it.blocks } +
        content.setup.flatMap { it.blocks } + content.storage.boxes.flatMap { b -> b.blocks + b.units.flatMap { it.blocks } } +
        content.storage.packing.flatMap { it.blocks } + allScenarios().flatMap { it.slips }

    private fun unique(what: String, ids: List<String>) {
        val twice = ids.groupingBy { it }.eachCount().filterValues { it > 1 }.keys
        assertTrue("$what ids used twice: $twice", twice.isEmpty())
    }
}
