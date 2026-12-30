// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.scenarios

import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import cz.homm3guide.R
import cz.homm3guide.content.Article
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.components.Banner
import cz.homm3guide.ui.components.GridTile
import cz.homm3guide.ui.components.Screen
import cz.homm3guide.ui.components.SectionTitle
import cz.homm3guide.ui.components.TableView
import cz.homm3guide.ui.components.TagRow
import cz.homm3guide.ui.components.NotOwnedTag
import cz.homm3guide.ui.components.TileGrid
import cz.homm3guide.ui.nav.LocalNavigator
import cz.homm3guide.ui.nav.Navigator
import cz.homm3guide.ui.nav.Route
import cz.homm3guide.ui.rules.ArticleRow

private fun LazyListScope.articles(title: Int, articles: List<Article>, navigator: Navigator) {
    item("rules") { SectionTitle(stringResource(title)) }
    items(articles, key = { it.id }) { article -> ArticleRow(article) { navigator.open(Route.Article(article.id)) } }
}

/** The Battlefield expansion: its modes and its rules in one place. */
@Composable
fun BattlefieldScreen() {
    val guide = LocalGuide.current
    val navigator = LocalNavigator.current
    Screen(title = stringResource(R.string.battlefield), spacing = 4) {
        item("about") {
            Banner(stringResource(R.string.battlefield_about))
            TagRow { NotOwnedTag(products = listOf("battlefield")) }
        }
        item("modes") { SectionTitle(stringResource(R.string.modes)) }
        items(guide.content.scenarioHeads.filter { it.kind == "battlefield-mode" }, key = { it.id }) { ScenarioRow(it) }
        guide.content.table("skirmish")?.let { table -> item("table") { TableView(table) } }
        articles(R.string.tab_rules, guide.content.articles.articles.filter { it.group == "N" }, navigator)
    }
}

/** The Tournament Book: the three scenarios, the scoring aid and the rules. */
@Composable
fun TournamentScreen() {
    val guide = LocalGuide.current
    val navigator = LocalNavigator.current
    Screen(title = stringResource(R.string.tournament), spacing = 4) {
        item("score") { TileGrid(listOf(GridTile("score", stringResource(R.string.score)) { navigator.open(Route.Score) })) }
        item("modes") { SectionTitle(stringResource(R.string.tab_scenarios)) }
        items(guide.content.scenarioHeads.filter { it.kind == "tournament-scenario" }, key = { it.id }) { ScenarioRow(it) }
        articles(R.string.tab_rules, guide.content.articles.articles.filter { it.group == "O" }, navigator)
    }
}
