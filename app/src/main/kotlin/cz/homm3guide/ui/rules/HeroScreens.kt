// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.rules

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.homm3guide.R
import cz.homm3guide.content.Hero
import cz.homm3guide.content.Link
import cz.homm3guide.engine.startingDeck
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.components.Banner
import cz.homm3guide.ui.components.Bullet
import cz.homm3guide.ui.components.CiteChips
import cz.homm3guide.ui.components.EmptyNote
import cz.homm3guide.ui.components.FilterChips
import cz.homm3guide.ui.components.FilterField
import cz.homm3guide.ui.components.IconValue
import cz.homm3guide.ui.components.Missing
import cz.homm3guide.ui.components.NavRow
import cz.homm3guide.ui.components.Panel
import cz.homm3guide.ui.components.ProductTags
import cz.homm3guide.ui.components.Screen
import cz.homm3guide.ui.components.SectionTitle
import cz.homm3guide.ui.components.Tag
import cz.homm3guide.ui.components.TagRow
import cz.homm3guide.ui.components.containsWords
import cz.homm3guide.ui.components.relatedLinks
import cz.homm3guide.ui.nav.LocalNavigator
import cz.homm3guide.ui.nav.Route
import cz.homm3guide.ui.pictures.PartPictures
import cz.homm3guide.ui.pictures.PictureHint
import cz.homm3guide.ui.pictures.PictureRow
import cz.homm3guide.ui.pictures.Thumb
import cz.homm3guide.ui.pictures.shownAs

@Composable
fun HeroList() {
    val guide = LocalGuide.current
    var query by rememberSaveable { mutableStateOf("") }
    var faction by rememberSaveable { mutableStateOf<String?>(null) }
    val shown = guide.content.heroes.filter { hero ->
        (faction == null || hero.faction == faction) && containsWords(query, hero.name, hero.heroClass, hero.specialty, hero.ability)
    }
    Screen(title = stringResource(R.string.heroes), spacing = 2) {
        item("filter") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterField(query, { query = it }, stringResource(R.string.hero_filter))
                FilterChips(guide.content.factions.map { it.first }, faction, { guide.faction(it).orEmpty() }, { faction = it })
                PictureHint(guide.content.heroes.filter { guide.filter.fits(it.product) }.mapNotNull { it.pics.firstOrNull() })
            }
        }
        if (shown.isEmpty()) item("empty") { EmptyNote(stringResource(R.string.nothing_matches)) }
        for ((name, heroes) in shown.groupBy { it.faction }) {
            item("faction/$name") { SectionTitle(guide.faction(name).orEmpty()) }
            items(heroes, key = { it.id }) { HeroRow(it) }
        }
    }
}

@Composable
fun HeroRow(hero: Hero) {
    val guide = LocalGuide.current
    val navigator = LocalNavigator.current
    val owned = guide.filter.fits(hero.product)
    NavRow(
        title = hero.name,
        onClick = { navigator.open(Route.Hero(hero.id)) },
        subtitle = listOfNotNull(hero.heroClass, hero.specialty, stringResource(R.string.not_owned).takeIf { !owned }).joinToString(" · "),
        leading = { HeroThumb(hero, muted = !owned) },
        muted = !owned,
        values = { HeroStats(hero) },
    )
}

/** The card of a Hero, or the sign for might or magic while the picture is not there. */
@Composable
fun HeroThumb(hero: Hero, muted: Boolean = false) = Thumb(hero.pics.shownAs(hero.name), if (hero.isMagic) "wand" else "sword", width = 64.dp, height = 48.dp, muted = muted)

/** Attack, Defense, Power, Knowledge: the numbers printed on the Hero card. */
@Composable
private fun HeroStats(hero: Hero) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        IconValue("sword", "${hero.attack}", stringResource(R.string.attack))
        IconValue("shield", "${hero.defense}", stringResource(R.string.defense))
        IconValue("star-circle", "${hero.power}", stringResource(R.string.power))
        IconValue("book", "${hero.knowledge}", stringResource(R.string.knowledge))
    }
}

@Composable
fun HeroScreen(id: String) {
    val guide = LocalGuide.current
    val navigator = LocalNavigator.current
    val hero = guide.content.hero(id) ?: return Missing()
    Screen(title = hero.name) {
        item("tags") {
            TagRow {
                Tag(guide.faction(hero.faction).orEmpty(), icon = "town")
                Tag(hero.heroClass)
                Tag(stringResource(if (hero.isMagic) R.string.hero_magic else R.string.hero_might), icon = if (hero.isMagic) "wand" else "sword")
                ProductTags(listOf(hero.product))
            }
        }
        val other = hero.otherSide?.let(guide.content::hero)
        item("card") {
            val sides = listOfNotNull(hero.pics.shownAs(hero.name), other?.let { it.pics.shownAs(stringResource(R.string.hero_other_card, it.name)) })
            PictureRow(sides, height = 150.dp, icon = "helmet", showTitles = true)
        }
        item("stats") {
            Panel {
                BigStatRow {
                    BigStat("sword", hero.attack, stringResource(R.string.attack))
                    BigStat("shield", hero.defense, stringResource(R.string.defense))
                    BigStat("star-circle", hero.power, stringResource(R.string.power))
                    BigStat("book", hero.knowledge, stringResource(R.string.knowledge))
                }
            }
        }
        item("deck") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                SectionTitle(stringResource(R.string.hero_deck))
                PartPictures(remember(guide.content, hero) { startingDeck(guide.content, hero) }, "might-magic-cards")
                Bullet(stringResource(R.string.hero_ability, hero.ability))
                Bullet(stringResource(R.string.hero_specialty, hero.specialty))
                Text(
                    pluralStringResource(R.plurals.hero_deck_sum, hero.startingDeckSize, hero.startingDeckSize),
                    style = MaterialTheme.typography.titleSmall,
                )
            }
        }
        if (other != null) {
            item("other") {
                SectionTitle(stringResource(R.string.hero_other_side))
                NavRow(other.name, onClick = { navigator.open(Route.Hero(other.id)) }, subtitle = other.heroClass, leading = { HeroThumb(other) })
                if (!hero.pairVerified) Text(stringResource(R.string.hero_pair_unverified), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (hero.uncertain.isNotEmpty()) item("uncertain") { Banner(stringResource(R.string.uncertain_values)) }
        item("cites") {
            SectionTitle(stringResource(R.string.sources_of_text))
            CiteChips(hero.cites)
        }
        relatedLinks(listOf(Link(Link.ARTICLE, "rules/heroes/hero-card"), Link(Link.ARTICLE, "rules/setup/starting-deck"), Link(Link.ARTICLE, "rules/heroes/levels")))
    }
}
