// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.scenarios

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import cz.homm3guide.R
import cz.homm3guide.content.Link
import cz.homm3guide.content.TutorialSide
import cz.homm3guide.content.TutorialStep
import cz.homm3guide.ui.LocalApp
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.components.Banner
import cz.homm3guide.ui.components.BannerKind
import cz.homm3guide.ui.components.Bullet
import cz.homm3guide.ui.components.CiteChips
import cz.homm3guide.ui.components.CitedText
import cz.homm3guide.ui.components.Expandable
import cz.homm3guide.ui.components.Fact
import cz.homm3guide.ui.components.NumberBadge
import cz.homm3guide.ui.components.Panel
import cz.homm3guide.ui.components.Screen
import cz.homm3guide.ui.components.SectionTitle
import cz.homm3guide.ui.components.Tag
import cz.homm3guide.ui.components.relatedLinks
import cz.homm3guide.ui.follow
import cz.homm3guide.ui.nav.LocalNavigator
import cz.homm3guide.ui.nav.Route
import cz.homm3guide.ui.text

/**
 * The Introduction Scenario: the first game with a scripted first round. The steps can be ticked while a game with this
 * scenario is running; otherwise the page is only for reading.
 */
@Composable
fun TutorialScreen() {
    val guide = LocalGuide.current
    val app = LocalApp.current
    val navigator = LocalNavigator.current
    val tutorial = guide.content.tutorial
    val session by app.sessions.session.follow()
    val running = session?.takeIf { it.config.scenarioId == tutorial.id }
    val toggle: ((Int) -> Unit)? = running?.let {
        { step -> app.sessions.change { game -> game.copy(tutorialDone = if (step in game.tutorialDone) game.tutorialDone - step else game.tutorialDone + step) } }
    }
    // In the middle of the scripted round the page opens at the next step: below the introduction, the two sides, the map and two headings.
    val next = running?.takeIf { it.tutorialDone.isNotEmpty() }?.let { game -> tutorial.round.indexOfFirst { it.n !in game.tutorialDone } } ?: -1
    val above = listOfNotNull("about", tutorial.choice, "map", "setup", "round").size + tutorial.sides.size
    Screen(title = text(tutorial.title), state = rememberLazyListState(if (next < 0) 0 else above + next)) {
        item("about") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(stringResource(R.string.tutorial_about), style = MaterialTheme.typography.bodyLarge)
                Button(onClick = { navigator.open(if (running == null) Route.NewGame(tutorial.id) else Route.Game) }, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(if (running == null) R.string.tutorial_start else R.string.tutorial_resume))
                }
            }
        }
        items(tutorial.sides, key = { it.faction }) { SideCard(it) }
        tutorial.choice?.let { choice -> item("choice") { Bullet(text(choice)) } }
        item("map") {
            SectionTitle(stringResource(R.string.scenario_map))
            ScenarioMaps(tutorial.id, text(tutorial.title), Modifier.padding(top = 8.dp))
        }
        item("setup") {
            Expandable(stringResource(R.string.tutorial_setup), subtitle = pluralStringResource(R.plurals.steps, tutorial.setup.size, tutorial.setup.size), icon = "setup", key = "setup") {
                for (step in tutorial.setup) StepRow(step, done = false, onToggle = null)
            }
        }
        item("round") {
            SectionTitle(stringResource(R.string.tutorial_round))
            if (running != null) Text(stringResource(R.string.steps_done, running.tutorialDone.size, tutorial.round.size), style = MaterialTheme.typography.labelMedium)
        }
        items(tutorial.round, key = { "round/${it.n}" }) { step ->
            StepRow(step, done = running != null && step.n in running.tutorialDone, onToggle = toggle?.let { change -> { change(step.n) } })
        }
        item("later") { SectionTitle(stringResource(R.string.tutorial_later)) }
        itemsIndexed(tutorial.later, key = { index, _ -> "later/$index" }) { _, note -> Bullet(text(note.t), cites = note.c) }
        item("deviations") {
            SectionTitle(stringResource(R.string.tutorial_deviations))
            Text(stringResource(R.string.tutorial_deviations_about), style = MaterialTheme.typography.bodyMedium)
        }
        itemsIndexed(tutorial.deviations, key = { index, _ -> "deviation/$index" }) { _, note -> Bullet(text(note.t), cites = note.c) }
        tutorial.win?.let { win ->
            item("win") {
                SectionTitle(stringResource(R.string.scenario_goal))
                Text(text(win), style = MaterialTheme.typography.bodyLarge)
                tutorial.limit?.let { Text(text(it), style = MaterialTheme.typography.bodyLarge) }
            }
        }
        relatedLinks(listOf(Link(Link.ARTICLE, "rules/start/overview"), Link(Link.ARTICLE, "rules/rounds/turn")))
    }
}

@Composable
private fun SideCard(side: TutorialSide) {
    val guide = LocalGuide.current
    Panel {
        Text(text(side.player), style = MaterialTheme.typography.titleSmall)
        Fact(stringResource(R.string.hero), side.hero)
        Fact(stringResource(R.string.hero_ability_label), side.ability)
        Fact(stringResource(R.string.hero_specialty_label), side.specialty)
        guide.content.tutorial.decks.firstOrNull { it.player.startsWith(side.faction) }?.let { deck ->
            Fact(stringResource(R.string.hero_deck), deck.cards.map { "${it.count} × ${text(it.name)}" }.joinToString(", "))
        }
        CiteChips(side.cites)
    }
}

/** A numbered step. Steps that break the normal rules for the sake of learning say so. */
@Composable
private fun StepRow(step: TutorialStep, done: Boolean, onToggle: (() -> Unit)?) {
    val guide = LocalGuide.current
    val label = stringResource(R.string.step, step.n)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        if (onToggle == null) NumberBadge(step.n) else Checkbox(done, { onToggle() }, Modifier.semantics { contentDescription = label })
        Column(Modifier.weight(1f).padding(top = if (onToggle == null) 0.dp else 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            val who = step.who?.let { guide.faction(it) }
            val title = step.title?.let { text(it) }
            listOfNotNull(who, title).joinToString(": ").takeIf { it.isNotEmpty() }?.let { Text(it, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary) }
            CitedText(text(step.t), step.c, style = if (done) MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.outline) else MaterialTheme.typography.bodyLarge)
            if (step.exception) Tag(stringResource(R.string.tutorial_exception), icon = "info")
        }
    }
}
