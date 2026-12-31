// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.engine

import cz.homm3guide.content.ContentRepository
import cz.homm3guide.content.Lang
import cz.homm3guide.content.steps

/** The state of a game as plain text, for a message to the other players or for a diary. */
class GameSummary(private val content: ContentRepository, private val lang: Lang) {

    fun of(session: GameSession): String = buildString {
        appendLine(session.title)
        val last = session.lastRound
        val round = if (last == null) phrase("round", "round" to session.round) else phrase("round-of", "round" to session.round, "last" to last)
        appendLine("$round · ${content.phrase("length.${session.config.difficulty.id}")[lang]}")
        for (player in session.players) {
            appendLine()
            describe(player)
        }
        if (session.notes.isNotBlank()) {
            appendLine()
            appendLine(phrase("notes", "text" to session.notes))
        }
    }.trim()

    private fun StringBuilder.describe(player: PlayerState) {
        appendLine(listOfNotNull(player.name, player.faction?.let { content.factionName(it)[lang] }, player.heroId?.let(content::hero)?.name).joinToString(" · "))
        val level = phrase(if (player.experience % 2 == 0) "level" else "level-half", "level" to player.level)
        val resources = with(player.pool) { phrase("resources", "gold" to gold, "bm" to materials, "val" to valuables) }
        appendLine("$level · $resources")
        if (player.army.isNotEmpty()) appendLine(phrase("army", "list" to player.army.joinToString(", ", transform = ::name)))
        val built = player.faction?.let(content::town)?.steps.orEmpty().filter(player::has)
        if (built.isNotEmpty()) appendLine(phrase("buildings", "list" to built.joinToString(", ") { if (it.isFirst) content.phrase("building.${it.tile.kind}")[lang] else it.tile.name }))
    }

    private fun name(unit: ArmyUnit): String {
        val name = unit.unitId?.let(content::unit)?.get(lang) ?: unit.name
        return if (unit.pack) phrase("pack", "unit" to name) else name
    }

    private fun phrase(key: String, vararg values: Pair<String, Any>): String = content.phrase("game.$key", *values)[lang]
}
