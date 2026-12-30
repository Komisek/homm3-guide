// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.content

/** A search as typed by the user ([raw]), split into folded words. */
class SearchQuery private constructor(val raw: String, val words: List<String>) {

    /** Every word may continue ("souboj" finds "soubojem"), and common endings are cut ("útoku" finds "útok"). */
    val stems: List<String> = words.map(::stem)

    val isEmpty: Boolean get() = words.isEmpty()

    /** Query for SQLite FTS4: all words must occur. The words hold only letters and digits, so nothing has to be escaped. */
    fun matchAll(): String = stems.joinToString(" ") { "$it*" }

    /** Query for SQLite FTS4: one of the words is enough. */
    fun matchAny(): String = stems.joinToString(" OR ") { "$it*" }

    companion object {
        fun parse(text: String): SearchQuery {
            val words = text.trim().split(Regex("\\s+")).flatMap { part ->
                val found = TextNormalizer.words(part)
                // "R-05" is stored as "r05", "r" and "05"; the joined form is the precise one.
                if (found.size > 1 && found.first() == found.drop(1).joinToString("")) listOf(found.first()) else found
            }
            return SearchQuery(text.trim(), words.distinct().take(8))
        }

        /** Cuts one common Czech or English ending. Short words and words with digits stay as they are. */
        fun stem(word: String): String {
            if (word.length < 5 || word.any { it.isDigit() }) return word
            val ending = ENDINGS.firstOrNull { word.endsWith(it) && word.length - it.length >= 4 } ?: return word
            return word.dropLast(ending.length)
        }

        private val ENDINGS = listOf(
            "eho", "emu", "iho", "imu", "ych", "ich", "ymi", "imi", "ami", "emi", "ach", "ech", "ove",
            "ou", "em", "um", "om", "es", "y", "i", "u", "a", "e", "o", "s",
        ).sortedByDescending { it.length }
    }
}

/** Ranks results: exact title, then other names and terms, then headings, then the text. */
object SearchScorer {
    private const val EXACT_TITLE = 1000
    private const val TITLE_START = 300

    /**
     * [titles], [keywords] and [headings] are folded texts. The first title is the one in the language of the reader.
     * Returns 0 when a word is found nowhere in them and [bodyMatches] is false.
     */
    fun score(query: SearchQuery, titles: List<String>, keywords: String, headings: String, bodyMatches: Boolean): Int {
        if (query.isEmpty) return 0
        val phrase = query.words.joinToString(" ")
        val keywordWords = keywords.split(' ')
        val headingWords = headings.split(' ')
        var total = 0
        for ((index, word) in query.words.withIndex()) {
            val stem = query.stems[index]
            var best = 0
            for ((position, title) in titles.withIndex()) {
                val value = quality(title.split(' '), word, stem, 100, 70, 50)
                best = maxOf(best, if (position == 0) value else value * 9 / 10)
            }
            best = maxOf(best, quality(keywordWords, word, stem, 60, 45, 35))
            best = maxOf(best, quality(headingWords, word, stem, 30, 25, 20))
            if (best == 0) {
                if (!bodyMatches) return 0
                best = 10
            }
            total += best
        }
        total += titles.withIndex().maxOfOrNull { (position, title) ->
            when {
                title == phrase -> EXACT_TITLE - position
                title.startsWith("$phrase ") -> TITLE_START - position
                else -> 0
            }
        } ?: 0
        if (" $keywords ".contains(" $phrase ")) total += 100
        // Among titles with the same words, the shorter one is closer to what was asked.
        return total * 100 - minOf(titles.firstOrNull()?.length ?: 0, 99)
    }

    /** Folding drops signs, but "#F11" and "F11" are different tiles: the one written exactly like the query wins. */
    fun isLiteralTitle(query: SearchQuery, title: LText): Boolean =
        title.en.equals(query.raw, ignoreCase = true) || title.cs.equals(query.raw, ignoreCase = true)

    /** Best results first; equal ones in the order of [DocType], then by name. */
    fun <T> ranked(results: List<Ranked<T>>): List<T> = results.filter { it.score > 0 }
        .sortedWith(compareByDescending<Ranked<T>> { it.score }.thenByDescending { it.literal }.thenBy { it.type }.thenBy { it.name })
        .map { it.item }

    class Ranked<T>(val item: T, val score: Int, val literal: Boolean, val type: DocType, val name: String)

    private fun quality(words: List<String>, word: String, stem: String, exact: Int, prefix: Int, stemmed: Int): Int = when {
        words.any { it == word } -> exact
        words.any { it.startsWith(word) } -> prefix
        words.any { it.startsWith(stem) } -> stemmed
        else -> 0
    }
}

/** A part of a text around the first hit. [marks] are the ranges to highlight inside [text]. */
data class Snippet(val text: String, val marks: List<IntRange>) {

    companion object {
        fun of(text: String, query: SearchQuery, length: Int = 150): Snippet {
            val folded = TextNormalizer.fold(text)
            if (folded.length != text.length || query.isEmpty) return Snippet(text.take(length).trimEnd().dotted(text.length > length), emptyList())
            val hits = WORD.findAll(folded).filter { match ->
                query.words.any { match.value.startsWith(it) } || query.stems.any { match.value.startsWith(it) }
            }.map { it.range }.toList()
            val firstHit = hits.firstOrNull()?.first ?: 0
            var start = if (firstHit < length / 2 || text.length <= length) 0 else firstHit - length / 3
            while (start > 0 && text[start - 1] != ' ') start--
            var end = minOf(text.length, start + length)
            while (end < text.length && text[end] != ' ') end++
            val prefix = if (start > 0) "… " else ""
            val part = prefix + text.substring(start, end).trimEnd().dotted(end < text.length)
            val marks = hits.filter { it.first >= start && it.last < end }.map { (it.first - start + prefix.length)..(it.last - start + prefix.length) }
            return Snippet(part, marks)
        }

        private fun String.dotted(cut: Boolean) = if (cut) "$this …" else this

        private val WORD = Regex("[\\p{L}\\p{N}]+")
    }
}
