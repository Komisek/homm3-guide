// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.scenarios

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import cz.homm3guide.R
import cz.homm3guide.content.GameLength
import cz.homm3guide.content.PlayerRange
import cz.homm3guide.content.ScenarioHead
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.components.NavRow
import cz.homm3guide.ui.nav.LocalNavigator
import cz.homm3guide.ui.nav.Route

@Composable
fun modeName(mode: String): String = when (mode) {
    "clash" -> stringResource(R.string.mode_clash)
    "campaign" -> stringResource(R.string.mode_campaign)
    "alliance" -> stringResource(R.string.mode_alliance)
    "cooperative" -> stringResource(R.string.mode_coop)
    "solo" -> stringResource(R.string.mode_solo)
    "battlefield" -> stringResource(R.string.battlefield)
    "tournament (1 vs 1)" -> stringResource(R.string.tournament)
    else -> mode
}

fun modeIcon(mode: String): String = when (mode) {
    "clash" -> "swords"
    "campaign" -> "campaign"
    "alliance" -> "people"
    "cooperative" -> "people"
    "solo" -> "helmet"
    "battlefield" -> "hex"
    "tournament (1 vs 1)" -> "trophy"
    else -> "flag"
}

@Composable
fun playersText(players: PlayerRange): String {
    val min = players.min
    val max = players.max
    return when {
        min == null || max == null -> stringResource(R.string.players_any)
        min == max -> pluralStringResource(R.plurals.players, min, min)
        else -> pluralStringResource(R.plurals.players_range, max, min, max)
    }
}

/** The printed length, or null when the book names none. */
@Composable
fun lengthText(length: GameLength?): String? {
    if (length == null) return null
    val rounds = length.rounds
    val byDifficulty = listOfNotNull(length.easy, length.normal, length.hard, length.impossible)
    val min = length.min
    val max = length.max
    return when {
        rounds != null -> pluralStringResource(R.plurals.rounds, rounds, rounds)
        min != null && max != null -> pluralStringResource(R.plurals.rounds_range, max, min, max)
        byDifficulty.isEmpty() -> null
        byDifficulty.min() == byDifficulty.max() -> pluralStringResource(R.plurals.rounds, byDifficulty.max(), byDifficulty.max())
        else -> pluralStringResource(R.plurals.rounds_by_difficulty, byDifficulty.max(), byDifficulty.min(), byDifficulty.max())
    }
}

/** The longest printed length, for sorting and filtering. */
val GameLength.longest: Int? get() = listOfNotNull(rounds, min, max, easy, normal, hard, impossible).maxOrNull()

@Composable
fun ScenarioRow(head: ScenarioHead, number: Int? = null, result: (@Composable () -> Unit)? = null) {
    val guide = LocalGuide.current
    val navigator = LocalNavigator.current
    val missing = guide.filter.missing(head.products)
    NavRow(
        title = if (number == null) head.title else "$number. ${head.title}",
        onClick = { navigator.open(if (head.kind == "tutorial") Route.Tutorial else Route.Scenario(head.id)) },
        subtitle = listOfNotNull(
            modeName(head.mode),
            playersText(head.players),
            lengthText(head.length),
            guide.product(head.bookProduct),
            if (missing.isEmpty()) null else stringResource(R.string.scenario_missing, guide.products(missing)),
        ).distinct().joinToString(" · "),
        icon = modeIcon(head.mode),
        muted = missing.isNotEmpty(),
        trailing = {
            MapPreview(head.id)
            result?.invoke()
        },
    )
}
