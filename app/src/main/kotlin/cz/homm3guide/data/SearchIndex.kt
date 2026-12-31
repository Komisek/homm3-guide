// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.data

import android.database.sqlite.SQLiteException
import cz.homm3guide.content.ContentRepository
import cz.homm3guide.content.DocType
import cz.homm3guide.content.LText
import cz.homm3guide.content.Lang
import cz.homm3guide.content.ProductFilter
import cz.homm3guide.content.SearchDocument
import cz.homm3guide.content.SearchDocuments
import cz.homm3guide.content.SearchQuery
import cz.homm3guide.content.SearchScorer
import cz.homm3guide.content.Snippet
import cz.homm3guide.content.StorageProfile
import cz.homm3guide.content.TextNormalizer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

data class SearchHit(
    val type: DocType,
    val ref: String,
    val title: LText,
    val subtitle: LText?,
    val snippet: Snippet,
    /** False when the entry belongs only to products that the user does not own. */
    val owned: Boolean,
)

/**
 * [partial] is true when no entry has all the words and the hits only contain some of them. [failed] is true when the index
 * could not be made, usually because the storage of the device is full.
 */
data class SearchResult(val hits: List<SearchHit>, val partial: Boolean = false, val failed: Boolean = false) {
    /** How many hits each type has, in the order of the types. */
    val counts: Map<DocType, Int> = hits.groupingBy { it.type }.eachCount().toSortedMap()
}

/** Full-text search over the whole content in both languages. */
class SearchIndex(private val content: ContentRepository, private val dao: SearchDao) {
    private val documents = SearchDocuments(content)
    private val lock = Mutex()

    /** Builds the index when the content is new. Later calls return at once. */
    suspend fun prepare() = lock.withLock {
        val version = "$FORMAT/${content.manifest.version}"
        if (dao.version() == version) return@withLock
        withContext(Dispatchers.Default) {
            val all = documents.all()
            dao.replace(all.mapIndexed { i, document -> entry(i + 1, document) }, all.mapIndexed { i, document -> words(i + 1, document) }, version)
        }
    }

    /**
     * Finds [text] in the content and in the places of the storage [profile]. Titles in [lang] count a little more.
     * Entries of products that are not owned stay in the list, marked, unless [onlyOwned] is set.
     */
    suspend fun find(text: String, lang: Lang, profile: StorageProfile?, filter: ProductFilter, onlyOwned: Boolean = false): SearchResult {
        val query = SearchQuery.parse(text)
        if (query.isEmpty) return SearchResult(emptyList())
        try {
            prepare()
        } catch (_: SQLiteException) {
            return SearchResult(emptyList(), failed = true)
        }
        return withContext(Dispatchers.Default) {
            var partial = false
            var ranked = rank(query, lang, profile, dao.find(query.matchAll()), all = true)
            if (ranked.isEmpty() && query.words.size > 1) {
                partial = true
                ranked = rank(query, lang, profile, dao.find(query.matchAny()), all = false)
            }
            val hits = ranked.map { found ->
                val products = found.products
                SearchHit(found.type, found.ref, found.title, found.subtitle, snippet(found, query, lang), filter.fits(products))
            }
            SearchResult(if (onlyOwned) hits.filter { it.owned } else hits, partial)
        }
    }

    private fun rank(query: SearchQuery, lang: Lang, profile: StorageProfile?, rows: List<Hit>, all: Boolean): List<SearchDocument> {
        val stored = rows.map { row ->
            val titles = if (lang == Lang.CS) listOf(row.foldedCs, row.foldedEn) else listOf(row.foldedEn, row.foldedCs)
            ranked(query, document(row), titles, row.keywords, row.headings, bodyMatches = true)
        }
        // The places change with the user's profile. They are few, so they are searched directly.
        val places = profile?.let(documents::storage).orEmpty().mapNotNull { document ->
            val body = TextNormalizer.indexText(document.body.en, document.body.cs)
            val titles = listOf(document.title[lang], document.title[lang.other]).map { TextNormalizer.indexText(it) }
            val keywords = TextNormalizer.indexText(*document.keywords.toTypedArray())
            val words = " $body ${titles.joinToString(" ")} $keywords"
            val found = query.stems.count { words.contains(" $it") }
            if (found == 0 || all && found < query.stems.size) null else ranked(query, document, titles, keywords, "", bodyMatches = true)
        }
        return SearchScorer.ranked(stored + places).take(MAX_HITS)
    }

    private fun ranked(query: SearchQuery, document: SearchDocument, titles: List<String>, keywords: String, headings: String, bodyMatches: Boolean) =
        SearchScorer.Ranked(
            item = document,
            score = SearchScorer.score(query, titles.distinct(), keywords, headings, bodyMatches),
            literal = SearchScorer.isLiteralTitle(query, document.title),
            type = document.type,
            name = titles.first(),
        )

    /** The language where the text has a hit; the language of the reader is preferred. */
    private fun snippet(document: SearchDocument, query: SearchQuery, lang: Lang): Snippet {
        val own = Snippet.of(document.body[lang], query)
        if (own.marks.isNotEmpty()) return own
        val other = Snippet.of(document.body[lang.other], query)
        return if (other.marks.isNotEmpty()) other else own
    }

    private fun entry(id: Int, document: SearchDocument) = EntryRow(
        id = id,
        type = document.type.name,
        ref = document.ref,
        titleEn = document.title.en,
        titleCs = document.title.cs,
        subtitleEn = document.subtitle?.en,
        subtitleCs = document.subtitle?.cs,
        bodyEn = document.body.en,
        bodyCs = document.body.cs,
        products = document.products.joinToString(" "),
    )

    private fun words(id: Int, document: SearchDocument) = IndexRow(
        id = id,
        titleEn = TextNormalizer.indexText(document.title.en),
        titleCs = TextNormalizer.indexText(document.title.cs),
        keywords = TextNormalizer.indexText(*document.keywords.toTypedArray()),
        headings = TextNormalizer.indexText(*document.headings.flatMap { listOf(it.en, it.cs) }.toTypedArray()),
        body = TextNormalizer.indexText(document.body.en, document.body.cs),
    )

    private fun document(row: Hit) = SearchDocument(
        type = DocType.valueOf(row.type),
        ref = row.ref,
        title = LText(row.titleEn, row.titleCs),
        subtitle = row.subtitleEn?.let { LText(it, row.subtitleCs) },
        body = LText(row.bodyEn, row.bodyCs),
        products = row.products.split(' ').filter { it.isNotEmpty() },
    )

    private companion object {
        /** Raise this when the index itself changes, for example after a change in TextNormalizer. */
        const val FORMAT = 1
        const val MAX_HITS = 200
    }
}
