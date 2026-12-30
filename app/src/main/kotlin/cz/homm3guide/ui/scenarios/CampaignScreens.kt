// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.scenarios

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import cz.homm3guide.R
import cz.homm3guide.content.CampaignRef
import cz.homm3guide.content.Link
import cz.homm3guide.content.ScenarioHead
import cz.homm3guide.engine.CampaignEntry
import cz.homm3guide.engine.Difficulty
import cz.homm3guide.engine.ScenarioOutcome
import cz.homm3guide.ui.GuideState
import cz.homm3guide.ui.LocalApp
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.WithTextSize
import cz.homm3guide.ui.components.Banner
import cz.homm3guide.ui.components.ChoiceChips
import cz.homm3guide.ui.components.GuideIcon
import cz.homm3guide.ui.components.Missing
import cz.homm3guide.ui.components.NavRow
import cz.homm3guide.ui.components.ProductTags
import cz.homm3guide.ui.components.ProgressLine
import cz.homm3guide.ui.components.Screen
import cz.homm3guide.ui.components.SectionTitle
import cz.homm3guide.ui.components.Tag
import cz.homm3guide.ui.components.TagRow
import cz.homm3guide.ui.components.relatedLinks
import cz.homm3guide.ui.nav.LocalNavigator
import cz.homm3guide.ui.nav.Route
import cz.homm3guide.ui.play.difficultyName
import cz.homm3guide.ui.theme.LocalGameColors
import java.text.DateFormat
import java.util.Date

/** The scenarios of one campaign in the order of play. */
private fun GuideState.scenariosOf(campaign: String): List<ScenarioHead> =
    content.scenarioHeads.filter { it.campaign?.id == campaign }.sortedBy { it.campaign?.index }

@Composable
fun CampaignList() {
    val guide = LocalGuide.current
    val navigator = LocalNavigator.current
    val campaigns: List<CampaignRef> = guide.content.scenarioHeads.mapNotNull { it.campaign }.distinctBy { it.id }
    Screen(title = stringResource(R.string.campaigns), spacing = 4) {
        items(campaigns, key = { it.id }) { campaign ->
            val order = guide.scenariosOf(campaign.id)
            val won = guide.campaign(campaign.id).wonCount(order.map { it.id })
            NavRow(
                title = campaign.name,
                onClick = { navigator.open(Route.Campaign(campaign.id)) },
                subtitle = listOfNotNull(
                    guide.faction(campaign.faction),
                    guide.product(order.first().bookProduct),
                    stringResource(R.string.campaign_won, won, order.size),
                ).joinToString(" · "),
                icon = if (won == order.size) "trophy" else "campaign",
                muted = order.any { guide.filter.missing(it.products).isNotEmpty() },
            )
        }
        relatedLinks(listOf("rules/solo/campaign", "rules/solo/campaign-deck", "rules/solo/ai-hero").map { Link(Link.ARTICLE, it) })
    }
}

/** One campaign: what was played, what comes next, and the notes the players keep between the scenarios. */
@Composable
fun CampaignScreen(id: String) {
    val guide = LocalGuide.current
    val order = guide.scenariosOf(id)
    val campaign = order.firstOrNull()?.campaign ?: return Missing()
    val progress = guide.campaign(id)
    val next = progress.next(order.map { it.id })
    var editing by rememberSaveable { mutableStateOf<String?>(null) }
    Screen(title = campaign.name, spacing = 4) {
        item("head") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                TagRow {
                    Tag(guide.faction(campaign.faction).orEmpty(), icon = "town")
                    ProductTags(listOf(order.first().bookProduct))
                }
                val won = progress.wonCount(order.map { it.id })
                Text(stringResource(R.string.campaign_won, won, order.size), style = MaterialTheme.typography.titleSmall)
                ProgressLine(won, order.size)
                Banner(stringResource(R.string.campaign_spoilers))
            }
        }
        items(order, key = { it.id }) { head ->
            Column {
                ScenarioRow(head, number = head.campaign?.index) { ResultMark(progress.entries[head.id], isNext = head.id == next) }
                progress.entries[head.id]?.let { EntryLine(it) }
                TextButton(onClick = { editing = head.id }) {
                    Text(stringResource(if (progress.entries[head.id] == null) R.string.campaign_add_result else R.string.campaign_edit_result))
                }
            }
        }
        relatedLinks(listOf("rules/solo/campaign", "rules/solo/campaign-deck", "rules/solo/ai-hero", "rules/solo/ai-movement", "rules/solo/ai-combat").map { Link(Link.ARTICLE, it) })
    }
    order.firstOrNull { it.id == editing }?.let { head -> ResultSheet(id, head, progress.entries[head.id]) { editing = null } }
}

@Composable
private fun ResultMark(entry: CampaignEntry?, isNext: Boolean) {
    when {
        entry?.outcome == ScenarioOutcome.WON -> GuideIcon("trophy", label = stringResource(R.string.outcome_won), tint = LocalGameColors.current.good)
        entry?.outcome == ScenarioOutcome.LOST -> GuideIcon("undo", label = stringResource(R.string.outcome_lost), tint = MaterialTheme.colorScheme.error)
        isNext -> Tag(stringResource(R.string.campaign_next), color = MaterialTheme.colorScheme.primaryContainer, onColor = MaterialTheme.colorScheme.onPrimaryContainer)
    }
}

@Composable
private fun EntryLine(entry: CampaignEntry) {
    val guide = LocalGuide.current
    val facts = listOfNotNull(
        stringResource(if (entry.outcome == ScenarioOutcome.WON) R.string.outcome_won else R.string.outcome_lost),
        entry.difficulty?.let { difficultyName(it) },
        entry.heroId?.let(guide.content::hero)?.name,
        entry.date?.let { DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(it)) },
    )
    Column(Modifier.padding(start = 60.dp)) {
        Text(facts.joinToString(" · "), style = MaterialTheme.typography.bodyMedium)
        if (entry.notes.isNotBlank()) Text(entry.notes, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ResultSheet(campaign: String, head: ScenarioHead, entry: CampaignEntry?, onClose: () -> Unit) {
    val guide = LocalGuide.current
    val app = LocalApp.current
    var outcome by remember { mutableStateOf(entry?.outcome) }
    var difficulty by remember { mutableStateOf(entry?.difficulty) }
    var hero by remember { mutableStateOf(entry?.heroId) }
    var notes by remember { mutableStateOf(entry?.notes.orEmpty()) }
    val heroes = guide.content.heroes.filter { it.faction == head.campaign?.faction }
    val save = { result: CampaignEntry? ->
        app.launch { user.save(campaign, head.id, result) }
        onClose()
    }
    ModalBottomSheet(onDismissRequest = onClose, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        WithTextSize {
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).navigationBarsPadding().padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(head.title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
                ChoiceChips(
                    options = ScenarioOutcome.entries,
                    selected = outcome,
                    label = { stringResource(if (it == ScenarioOutcome.WON) R.string.outcome_won else R.string.outcome_lost) },
                    onSelect = { outcome = it },
                )
                SectionTitle(stringResource(R.string.difficulty))
                ChoiceChips(Difficulty.entries, difficulty, { difficultyName(it) }, { difficulty = it }, none = true)
                SectionTitle(stringResource(R.string.hero))
                ChoiceChips(heroes.map { it.id }, hero, { guide.content.hero(it)?.name.orEmpty() }, { hero = it }, none = true)
                OutlinedTextField(notes, { notes = it }, Modifier.fillMaxWidth(), label = { Text(stringResource(R.string.campaign_notes)) }, minLines = 3)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        enabled = outcome != null,
                        onClick = { outcome?.let { save(CampaignEntry(it, difficulty, hero, notes.trim(), entry?.date ?: System.currentTimeMillis())) } },
                    ) { Text(stringResource(R.string.save)) }
                    if (entry != null) TextButton(onClick = { save(null) }) { Text(stringResource(R.string.delete)) }
                    TextButton(onClick = onClose) { Text(stringResource(R.string.cancel)) }
                }
            }
        }
    }
}
