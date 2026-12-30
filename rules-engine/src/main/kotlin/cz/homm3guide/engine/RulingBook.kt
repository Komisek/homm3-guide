// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.engine

import cz.homm3guide.content.ContentRepository
import cz.homm3guide.content.Lang
import cz.homm3guide.content.Ruling
import cz.homm3guide.content.RulingOption
import kotlinx.serialization.Serializable

/** What a table decided: one of the documented readings, or its own words. */
@Serializable
data class RulingChoice(val option: String? = null, val text: String? = null) {
    val isEmpty: Boolean get() = option == null && text.isNullOrBlank()
}

/** Where the reading in force comes from. */
enum class RulingSource {
    /** Nothing to choose: the texts give one answer. */
    TEXT,

    /** The proposal of this app, because the official texts differ or are silent. */
    PROPOSED,

    /** Several readings and no proposal: the table has to agree. */
    OPEN,

    /** Chosen by this table. Never official. */
    TABLE,
}

data class RulingState(val ruling: Ruling, val source: RulingSource, val option: RulingOption?, val ownText: String?)

/** Combines the rulings of the content with the choices of the table. */
class RulingBook(private val content: ContentRepository, private val choices: Map<String, RulingChoice>) {

    fun state(id: String): RulingState? = content.ruling(id)?.let(::state)

    fun all(): List<RulingState> = content.rulings.map(::state)

    /** The rulings where a table can choose. */
    fun choosable(): List<RulingState> = all().filter { it.ruling.options.isNotEmpty() }

    /** The id of the reading in force, or null when it is open or in the table's own words. */
    fun reading(id: String): String? = state(id)?.takeIf { it.ownText == null }?.option?.id

    private fun state(ruling: Ruling): RulingState {
        val choice = choices[ruling.id]
        val chosen = ruling.option(choice?.option)
        val ownText = choice?.text?.takeIf { it.isNotBlank() }
        val proposed = ruling.option(ruling.default)
        return when {
            chosen != null || ownText != null -> RulingState(ruling, RulingSource.TABLE, chosen, ownText)
            ruling.options.isEmpty() -> RulingState(ruling, RulingSource.TEXT, null, null)
            proposed != null -> RulingState(ruling, RulingSource.PROPOSED, proposed, null)
            else -> RulingState(ruling, RulingSource.OPEN, null, null)
        }
    }

    /** All decisions as plain text, for a print-out or a message. */
    fun export(lang: Lang): String = buildString {
        fun phrase(key: String) = content.phrase("ruling.$key")[lang]
        appendLine(phrase("export-title"))
        for (state in choosable()) {
            appendLine()
            appendLine("${state.ruling.id} ${state.ruling.title[lang]}")
            val label = when (state.source) {
                RulingSource.TABLE -> phrase("table")
                RulingSource.PROPOSED -> phrase("proposed")
                else -> phrase("open")
            }
            val texts = listOfNotNull(state.option?.t?.get(lang), state.ownText)
            appendLine(if (texts.isEmpty()) label else "$label: ${texts.joinToString(" ")}")
        }
    }.trim()
}
