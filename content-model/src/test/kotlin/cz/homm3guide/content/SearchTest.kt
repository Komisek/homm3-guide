// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.content

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Searches the shipped content the way the app does. SQLite itself is covered by the tests of the app. */
class SearchTest {
    private val content = TestContent.repository
    private val documents = SearchDocuments(content).all()

    private fun search(text: String, lang: Lang = Lang.CS): List<SearchDocument> {
        val query = SearchQuery.parse(text)
        return SearchScorer.ranked(
            documents.map { document ->
                val own = TextNormalizer.indexText(document.title[lang])
                val other = TextNormalizer.indexText(document.title[lang.other])
                val keywords = TextNormalizer.indexText(*document.keywords.toTypedArray())
                val headings = TextNormalizer.indexText(*document.headings.flatMap { listOfNotNull(it.en, it.cs) }.toTypedArray())
                val body = TextNormalizer.words(document.body.en) + TextNormalizer.words(document.body[Lang.CS])
                val everything = "$own $other $keywords $headings".split(' ') + body
                val matches = query.stems.all { stem -> everything.any { it.startsWith(stem) } }
                val score = if (matches) SearchScorer.score(query, listOf(own, other), keywords, headings, true) else 0
                SearchScorer.Ranked(document, score, SearchScorer.isLiteralTitle(query, document.title), document.type, own)
            },
        )
    }

    @Test
    fun `Czech words are found without diacritics`() {
        val plain = search("odvetny utok")
        assertEquals(search("Odvetný útok"), plain)
        assertTrue(plain.take(3).any { it.type == DocType.ARTICLE && it.ref == "rules/combat/retaliation" })
    }

    @Test
    fun `English and Czech words lead to the same article`() {
        for (words in listOf("retaliation", "odvetný útok", "odvetného útoku")) {
            assertTrue(words, search(words).take(5).any { it.ref == "rules/combat/retaliation" })
        }
    }

    @Test
    fun `ids are found directly`() {
        assertEquals("F16", search("F16").first().ref)
        assertEquals(listOf("#F11", "F11"), search("#F11").take(2).map { it.ref })
        assertEquals(listOf("F11", "#F11"), search("f11").take(2).map { it.ref })
        assertEquals("R-05", search("R-05").first().ref)
        assertEquals("AA-p06-02", search("AA-p06-02").first().ref)
    }

    @Test
    fun `an exact title comes first`() {
        fun first(text: String, lang: Lang) = search(text, lang).first().let { it.type to it.title[lang] }
        assertEquals(DocType.TERM to "souboj", first("souboj", Lang.CS))
        assertEquals(DocType.ARTICLE to "Morálka", first("morálka", Lang.CS))
        assertEquals(DocType.ARTICLE to "Siege", first("siege", Lang.EN))
        assertEquals(DocType.ARTICLE to "War Machines", first("war machines", Lang.EN))
        assertEquals(DocType.HERO to "Mutare", first("Mutare", Lang.CS))
        assertEquals(DocType.SCENARIO to "Homecoming", first("homecoming", Lang.CS))
    }

    @Test
    fun `other names of a thing are found`() {
        assertEquals("Introduction Scenario", search("tutorial").first().title.en)
        assertTrue(search("podzemí").take(5).any { it.title.en.contains("Subterranean") })
    }

    @Test
    fun `spoilers of scenarios are not searchable`() {
        val spoilers = content.scenarioHeads.map { it.book }.distinct().flatMap(content::scenarios)
            .flatMap { s -> s.events.filter { it.spoiler }.map { s.id to it.t.en } }
        assertTrue(spoilers.isNotEmpty())
        val bodies = documents.filter { it.type == DocType.SCENARIO }.associate { it.ref to it.body.en }
        for ((id, text) in spoilers) assertFalse("$id: $text", bodies.getValue(id).contains(text))
    }

    @Test
    fun `nonsense finds nothing`() {
        assertEquals(emptyList<SearchDocument>(), search("xyzzyqq"))
        assertTrue(SearchQuery.parse("  * \" ( ) ").isEmpty)
        assertEquals("operators of the database are plain words", "souboj* and*", SearchQuery.parse("souboj AND").matchAll())
    }

    @Test
    fun `endings are cut, short words are not`() {
        assertEquals("utok", SearchQuery.stem("utoku"))
        assertEquals("odvetn", SearchQuery.stem("odvetneho"))
        assertEquals("hrdin", SearchQuery.stem("hrdinove"))
        assertEquals("mapa", SearchQuery.stem("mapa"))
        assertEquals("retaliation", SearchQuery.stem("retaliations"))
        assertEquals("f16", SearchQuery.stem("f16"))
    }

    @Test
    fun `a snippet shows and marks the hit`() {
        val text = "Jednotka, která přežije útok zblízka, jednou za klání vrátí úder. ".repeat(4) + "Na střelbu se neodpovídá."
        val snippet = Snippet.of(text, SearchQuery.parse("strelbu"), 80)
        assertTrue(snippet.text.contains("střelbu"))
        assertTrue(snippet.text.startsWith("… "))
        assertEquals(listOf("střelbu"), snippet.marks.map { snippet.text.substring(it) })
        assertEquals("Krátký text", Snippet.of("Krátký text", SearchQuery.parse("nic")).text)
    }

    @Test
    fun `places of the storage profile become documents`() {
        val places = SearchDocuments(content).storage(content.storage)
        assertEquals(content.storage.families.size + content.storage.boxes.sumOf { it.units.size }, places.size)
        assertTrue(places.all { it.type == DocType.STORAGE })
    }
}
