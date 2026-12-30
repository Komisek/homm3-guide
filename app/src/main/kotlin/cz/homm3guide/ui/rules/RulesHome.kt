// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.rules

import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import cz.homm3guide.R
import cz.homm3guide.content.Article
import cz.homm3guide.content.BlockKind
import cz.homm3guide.content.RuleStatus
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.components.BlockView
import cz.homm3guide.ui.components.CiteChips
import cz.homm3guide.ui.components.GridTile
import cz.homm3guide.ui.components.Missing
import cz.homm3guide.ui.components.NavRow
import cz.homm3guide.ui.components.ProductTags
import cz.homm3guide.ui.components.RulingCard
import cz.homm3guide.ui.components.Screen
import cz.homm3guide.ui.components.SectionTitle
import cz.homm3guide.ui.components.StatusBanner
import cz.homm3guide.ui.components.Tag
import cz.homm3guide.ui.components.TagRow
import cz.homm3guide.ui.components.TileGrid
import cz.homm3guide.ui.components.relatedLinks
import cz.homm3guide.ui.nav.LocalNavigator
import cz.homm3guide.ui.nav.Route
import cz.homm3guide.ui.text

/** First screen of the tab: the lists of cards and terms, then the rules by subject. */
@Composable
fun RulesHome() {
    val guide = LocalGuide.current
    val navigator = LocalNavigator.current
    Screen(title = stringResource(R.string.tab_rules), isTab = true, spacing = 4) {
        item("tiles") {
            TileGrid(
                listOf(
                    GridTile("faq", stringResource(R.string.faq)) { navigator.open(Route.Faq) },
                    GridTile("question", stringResource(R.string.rulings)) { navigator.open(Route.Rulings) },
                    GridTile("star-circle", stringResource(R.string.symbols)) { navigator.open(Route.Symbols()) },
                    GridTile("letters", stringResource(R.string.glossary)) { navigator.open(Route.Glossary()) },
                    GridTile("people", stringResource(R.string.units)) { navigator.open(Route.Units) },
                    GridTile("helmet", stringResource(R.string.heroes)) { navigator.open(Route.Heroes) },
                    GridTile("town", stringResource(R.string.towns)) { navigator.open(Route.Towns) },
                    GridTile("obelisk", stringResource(R.string.locations)) { navigator.open(Route.Locations) },
                    GridTile("tiles", stringResource(R.string.map_tiles)) { navigator.open(Route.Tiles()) },
                    GridTile("table", stringResource(R.string.catalogue)) { navigator.open(Route.Catalogue) },
                ),
            )
        }
        item("title") { SectionTitle(stringResource(R.string.rules_by_subject)) }
        items(guide.content.articles.groups, key = { it.id }) { group ->
            val articles = guide.content.articles.articles.filter { it.group == group.id }
            NavRow(
                title = text(group.title),
                onClick = { articles.singleOrNull()?.let { navigator.open(Route.Article(it.id)) } ?: navigator.open(Route.Group(group.id)) },
                icon = group.icon,
                subtitle = pluralStringResource(R.plurals.articles, articles.size, articles.size),
            )
        }
    }
}

@Composable
fun GroupScreen(id: String) {
    val guide = LocalGuide.current
    val navigator = LocalNavigator.current
    val group = guide.content.articles.groups.firstOrNull { it.id == id } ?: return Missing()
    Screen(title = text(group.title), spacing = 4) {
        items(guide.content.articles.articles.filter { it.group == id }, key = { it.id }) { article ->
            ArticleRow(article) { navigator.open(Route.Article(article.id)) }
        }
    }
}

@Composable
fun ArticleRow(article: Article, onClick: () -> Unit) {
    val owned = LocalGuide.current.filter.fits(article.products)
    NavRow(
        title = text(article.title),
        onClick = onClick,
        subtitle = listOfNotNull(article.summary?.let { text(it).replace("**", "") }, stringResource(R.string.not_owned).takeIf { !owned }).joinToString(" · "),
        muted = !owned,
    )
}

/** One subject of the rules: the text, the open points that touch it, the pages of the books and related subjects. */
@Composable
fun ArticleScreen(id: String) {
    val guide = LocalGuide.current
    val article = guide.content.article(id) ?: return Missing()
    val group = guide.content.articles.groups.first { it.id == article.group }
    Screen(title = text(article.title)) {
        item("tags") {
            TagRow {
                Tag(text(group.title), icon = group.icon)
                ProductTags(article.products)
            }
        }
        if (article.status != RuleStatus.OFFICIAL) item("status") { StatusBanner(article.status) }
        // Steps and points of one list stand a little closer together than paragraphs; the list keeps the same distance.
        items(article.blocks.size, key = { "block/$it" }, contentType = { article.blocks[it].k == BlockKind.DIAGRAM }) { BlockView(article.blocks[it]) }
        if (article.rulings.isNotEmpty()) {
            item("rulings") { SectionTitle(stringResource(R.string.open_points_here)) }
            items(article.rulings, key = { "ruling/$it" }) { RulingCard(it) }
        }
        if (article.cites.isNotEmpty()) {
            item("cites") {
                SectionTitle(stringResource(R.string.sources_of_text))
                CiteChips(article.cites)
            }
        }
        relatedLinks(article.related)
        val terms = article.terms.mapNotNull(guide.content::term)
        if (terms.isNotEmpty() && guide.settings.showOtherLanguage) {
            item("terms") {
                SectionTitle(stringResource(R.string.terms_here))
                for (term in terms) {
                    val other = term[guide.lang.other]
                    Text(if (other == term[guide.lang]) other else "${term[guide.lang]} = $other", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}
