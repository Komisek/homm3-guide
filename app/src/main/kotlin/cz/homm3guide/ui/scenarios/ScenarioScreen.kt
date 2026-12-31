// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.scenarios

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.homm3guide.R
import cz.homm3guide.content.Cite
import cz.homm3guide.content.LText
import cz.homm3guide.content.Link
import cz.homm3guide.content.ResourceSet
import cz.homm3guide.content.Scenario
import cz.homm3guide.content.ScenarioHead
import cz.homm3guide.content.TileNeed
import cz.homm3guide.engine.SetupPlanner
import cz.homm3guide.engine.tileType
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.boxes.TakeRow
import cz.homm3guide.ui.components.Banner
import cz.homm3guide.ui.components.BannerKind
import cz.homm3guide.ui.components.BlockView
import cz.homm3guide.ui.components.Bullet
import cz.homm3guide.ui.components.Expandable
import cz.homm3guide.ui.components.Fact
import cz.homm3guide.ui.components.GuideIcon
import cz.homm3guide.ui.components.IconValue
import cz.homm3guide.ui.components.LinkRow
import cz.homm3guide.ui.components.Missing
import cz.homm3guide.ui.components.NavRow
import cz.homm3guide.ui.components.Panel
import cz.homm3guide.ui.components.RulingCard
import cz.homm3guide.ui.components.Screen
import cz.homm3guide.ui.components.SectionTitle
import cz.homm3guide.ui.components.Spoiler
import cz.homm3guide.ui.components.Tag
import cz.homm3guide.ui.components.TagRow
import cz.homm3guide.ui.nav.LocalNavigator
import cz.homm3guide.ui.nav.Route
import cz.homm3guide.ui.pictures.PictureHint
import cz.homm3guide.ui.pictures.Shown
import cz.homm3guide.ui.pictures.SmallPictures
import cz.homm3guide.ui.pictures.Thumb
import cz.homm3guide.ui.pictures.shownAs
import cz.homm3guide.ui.text

/** One scenario in our own words. The story itself is only in the book. */
@Composable
fun ScenarioScreen(id: String) {
    val guide = LocalGuide.current
    val head = guide.content.scenarioHead(id) ?: return Missing()
    val scenario = guide.content.scenario(id)
    Screen(title = head.title) {
        item("tags") { Tags(head, scenario) }
        item("actions") { Actions(head) }
        head.campaign?.let { campaign ->
            item("campaign") {
                val navigator = LocalNavigator.current
                NavRow(campaign.name, onClick = { navigator.open(Route.Campaign(campaign.id)) }, subtitle = stringResource(R.string.campaign_part, campaign.index, campaign.of), icon = "campaign")
            }
        }
        item("needs") { Needs(head) }
        if (scenario == null) {
            item("mode") { Banner(stringResource(R.string.scenario_battlefield_hint)) }
            item("mode-link") { LinkRow(Link(Link.ARTICLE, if ("adventure" in id) "rules/battlefield/adventure" else if ("skirmish" in id) "rules/battlefield/skirmish" else "rules/battlefield/regular")) }
        } else {
            goal(scenario)
            players(scenario)
            map(scenario, head.title)
            start(scenario)
            rules(scenario)
            events(scenario)
            unclear(scenario, head)
        }
    }
}

@Composable
private fun Tags(head: ScenarioHead, scenario: Scenario?) {
    val guide = LocalGuide.current
    TagRow {
        Tag(modeName(head.mode), icon = modeIcon(head.mode))
        Tag(playersText(head.players), icon = "people")
        lengthText(head.length)?.let { Tag(it, icon = "clock") }
        Tag(guide.product(head.bookProduct), icon = "book")
        if (scenario != null && scenario.maxLevel < 7) Tag(stringResource(R.string.scenario_max_level, scenario.maxLevel), icon = "half-star")
    }
}

@Composable
private fun Actions(head: ScenarioHead) {
    val navigator = LocalNavigator.current
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Button(onClick = { navigator.open(Route.NewGame(head.id)) }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.scenario_set_up)) }
        OutlinedButton(onClick = { navigator.open(Cite(head.book, head.firstPage, head.lastPage)) }, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.scenario_open_page, head.pages))
        }
    }
}

@Composable
private fun Needs(head: ScenarioHead) {
    val guide = LocalGuide.current
    val missing = guide.filter.missing(head.products)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle(stringResource(R.string.scenario_needs))
        Text(guide.products(head.products), style = MaterialTheme.typography.bodyLarge)
        if (head.optional.isNotEmpty()) Text(stringResource(R.string.scenario_optional, guide.products(head.optional)), style = MaterialTheme.typography.bodyMedium)
        if (missing.isNotEmpty()) Banner(guide.products(missing), kind = BannerKind.CAUTION, title = stringResource(R.string.scenario_missing_title))
        Text(stringResource(R.string.scenario_needs_note), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun LazyListScope.goal(scenario: Scenario) {
    item("goal") {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionTitle(stringResource(R.string.scenario_goal))
            Lines(R.string.scenario_win, scenario.win, "trophy")
            Lines(R.string.scenario_loss, scenario.loss, "tomb")
            scenario.limit?.let { Lines(R.string.scenario_limit, listOf(it), "clock") }
        }
    }
}

@Composable
private fun Lines(title: Int, lines: List<LText>, icon: String) {
    if (lines.isEmpty()) return
    Panel {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GuideIcon(icon, tint = MaterialTheme.colorScheme.primary, size = 20.dp)
            Text(stringResource(title), style = MaterialTheme.typography.titleSmall)
        }
        if (lines.size == 1) Text(text(lines.single()), style = MaterialTheme.typography.bodyLarge) else for (line in lines) Bullet(text(line))
    }
}

private fun LazyListScope.players(scenario: Scenario) {
    if (listOf(scenario.teams, scenario.restriction, scenario.ai).all { it == null } && scenario.heroes.isEmpty()) return
    item("players") {
        val guide = LocalGuide.current
        val navigator = LocalNavigator.current
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionTitle(stringResource(R.string.scenario_players))
            scenario.teams?.let { Paragraph(R.string.scenario_teams, it) }
            scenario.restriction?.let { Paragraph(R.string.scenario_restriction, it) }
            for (hero in scenario.heroes.mapNotNull(guide.content::heroByName)) {
                NavRow(
                    hero.name,
                    onClick = { navigator.open(Route.Hero(hero.id)) },
                    subtitle = listOf(guide.faction(hero.faction), hero.heroClass).joinToString(" · "),
                    leading = { Thumb(hero.pics.shownAs(hero.name), "helmet") },
                )
            }
            scenario.ai?.let { Expandable(stringResource(R.string.scenario_ai), icon = "machine", key = "ai") { Text(text(it), style = MaterialTheme.typography.bodyLarge) } }
        }
    }
}

@Composable
private fun Paragraph(title: Int, value: LText) {
    Column {
        Text(stringResource(title), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text(value), style = MaterialTheme.typography.bodyLarge)
    }
}

private fun LazyListScope.map(scenario: Scenario, title: String) {
    item("map") {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionTitle(stringResource(R.string.scenario_map))
            ScenarioMaps(scenario.id, title)
            Panel { for (need in scenario.tiles) TileNeedRow(need) }
            scenario.pool?.let { Paragraph(R.string.scenario_pool, it) }
        }
    }
}

/** How many tiles of one kind, which back, which codes. */
@Composable
fun TileNeedRow(need: TileNeed) {
    val guide = LocalGuide.current
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        val counts = need.count?.toString() ?: need.byPlayers.values.distinct().joinToString("/").ifEmpty { "?" }
        Text("$counts×", Modifier.width(48.dp), style = MaterialTheme.typography.titleMedium)
        Column(Modifier.weight(1f)) {
            val type = text(tileType(guide.content, need))
            Text(if (need.back == null) type else stringResource(R.string.tile_need, type, need.back.orEmpty()), style = MaterialTheme.typography.bodyLarge)
            if (need.count == null && need.byPlayers.isNotEmpty()) {
                val parts = need.byPlayers.map { (players, count) -> pluralStringResource(R.plurals.players, players.toIntOrNull() ?: 0, players.toIntOrNull() ?: 0) + ": $count" }
                Text(parts.joinToString(" · "), style = MaterialTheme.typography.bodyMedium)
            }
            if (need.ids.isNotEmpty()) Text(need.ids.joinToString(", "), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
            need.note?.let { Text(text(it), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            SmallPictures(need.ids.mapNotNull(guide.content::tile).mapNotNull { tile -> tile.pics.firstOrNull()?.let { Shown(it, tile.id) } })
        }
        NeedSign(need)
    }
}

private fun LazyListScope.start(scenario: Scenario) {
    item("start") {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionTitle(stringResource(R.string.scenario_start))
            Panel {
                Fact(stringResource(R.string.level), "${scenario.startLevel}")
                scenario.resources?.let { Resources(R.string.starting_resources, it) }
                scenario.income?.let { Resources(R.string.starting_income, it) }
                Fact(stringResource(R.string.starting_buildings), scenario.buildings.map { text(it) }.joinToString(", ").ifEmpty { stringResource(R.string.not_printed) })
                Fact(stringResource(R.string.starting_units), scenario.units.map { text(it) }.joinToString(", ").ifEmpty { stringResource(R.string.not_printed) })
            }
            scenario.bonus?.let { Paragraph(R.string.starting_bonus, it) }
            if (scenario.special.isNotEmpty()) {
                Text(stringResource(R.string.scenario_special), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                for (line in scenario.special) Bullet(text(line))
            }
            ExtraParts(scenario)
        }
    }
}

/** The cards, models and tokens that only this scenario needs, with their pictures and places. */
@Composable
private fun ExtraParts(scenario: Scenario) {
    if (scenario.take.isEmpty()) return
    val guide = LocalGuide.current
    val parts = remember(guide.content, guide.profile, scenario) { SetupPlanner(guide.content, guide.profile, guide.owned).extras(scenario) }
    Expandable(stringResource(R.string.scenario_parts), icon = "cards", key = "parts") {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) { for (take in parts) TakeRow(take) }
        PictureHint(parts.flatMap { it.parts }.map { it.pic })
    }
}

/** Resources as printed. A dash means that the book does not name the resource. */
@Composable
private fun Resources(title: Int, set: ResourceSet) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(title), Modifier.weight(0.42f), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Column(Modifier.weight(0.58f)) {
            if (set.isPrinted) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    IconValue("gold", set.gold?.toString() ?: "–", stringResource(R.string.gold))
                    IconValue("materials", set.materials?.toString() ?: "–", stringResource(R.string.materials))
                    IconValue("valuables", set.valuables?.toString() ?: "–", stringResource(R.string.valuables))
                }
            } else {
                Text(stringResource(R.string.not_printed), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
    set.note?.let { Text(text(it), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
}

private fun LazyListScope.rules(scenario: Scenario) {
    val phases = listOf("before-start" to R.string.phase_before, "during" to R.string.phase_during, "end" to R.string.phase_end, "other" to R.string.phase_other)
    for ((phase, title) in phases) {
        val rules = scenario.rules.filter { it.phase == phase }
        if (rules.isEmpty()) continue
        item("rules/$phase") { SectionTitle(stringResource(title)) }
        itemsIndexed(rules, key = { index, _ -> "rules/$phase/$index" }) { index, rule ->
            if (rule.spoiler) Spoiler(stringResource(R.string.spoiler_rule), "rule/$phase/$index") { Bullet(text(rule.t)) } else Bullet(text(rule.t))
        }
    }
    scenario.carry?.let { carry ->
        item("carry") {
            SectionTitle(stringResource(R.string.scenario_carry))
            Text(text(carry), style = MaterialTheme.typography.bodyLarge)
        }
    }
}

private fun LazyListScope.events(scenario: Scenario) {
    if (scenario.events.isEmpty()) return
    item("events") { SectionTitle(stringResource(R.string.scenario_events)) }
    itemsIndexed(scenario.events, key = { index, _ -> "event/$index" }) { index, event ->
        val content = @Composable {
            Panel {
                Text(text(event.time), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                Text(text(event.t), style = MaterialTheme.typography.bodyLarge)
            }
        }
        if (event.spoiler) Spoiler(text(event.time), "event/$index", content) else content()
    }
}

/** What is wrong, open or disputed in the printed scenario. */
private fun LazyListScope.unclear(scenario: Scenario, head: ScenarioHead) {
    if (scenario.slips.isNotEmpty()) {
        item("slips") { SectionTitle(stringResource(R.string.scenario_slips)) }
        itemsIndexed(scenario.slips, key = { index, _ -> "slip/$index" }) { _, slip -> BlockView(slip) }
    }
    if (scenario.open.isNotEmpty()) {
        item("open") {
            Expandable(stringResource(R.string.scenario_open), subtitle = pluralStringResource(R.plurals.points, scenario.open.size, scenario.open.size), icon = "question", key = "open") {
                scenario.open.forEachIndexed { index, point ->
                    val line = @Composable { Bullet(text(point.t), cites = listOfNotNull(point.c)) }
                    if (point.spoiler) Spoiler(stringResource(R.string.spoiler_rule), "open/$index", line) else line()
                }
            }
        }
    }
    if (head.rulings.isNotEmpty()) {
        item("rulings") { SectionTitle(stringResource(R.string.open_points_here)) }
        itemsIndexed(head.rulings, key = { _, id -> "ruling/$id" }) { _, id -> RulingCard(id) }
    }
}
