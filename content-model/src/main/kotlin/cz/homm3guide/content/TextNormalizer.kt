// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.content

import java.text.Normalizer

/** Folds texts for the search: lower case, no diacritics ("Příbytek" becomes "pribytek"), only letters and digits. */
object TextNormalizer {

    private val marks = Regex("\\p{Mn}+")

    /** Lower case without diacritics. The result has the same length as long as the text has only composed letters. */
    fun fold(text: String): String =
        marks.replace(Normalizer.normalize(text, Normalizer.Form.NFD), "")
            .lowercase()
            .replace('ł', 'l')
            .replace('ø', 'o')

    /** The words of a text. Ids stay whole and also count in parts: "#F11" gives "f11", "R-05" gives "r05", "r" and "05". */
    fun words(text: String): List<String> {
        val result = mutableListOf<String>()
        for (match in ID.findAll(fold(text))) {
            val word = match.value
            val parts = word.split('-', '\'', '’').filter { it.isNotEmpty() }
            if (parts.size > 1) result += parts.joinToString("")
            result += parts
        }
        return result
    }

    /** The folded words, joined by spaces: what the search index stores. */
    fun indexText(vararg texts: String?): String = texts.filterNotNull().flatMap { words(it) }.joinToString(" ")

    private val ID = Regex("[\\p{L}\\p{N}]+(?:[-'’][\\p{L}\\p{N}]+)*")
}
