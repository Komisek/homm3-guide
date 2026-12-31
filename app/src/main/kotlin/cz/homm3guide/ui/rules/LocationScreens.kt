// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.rules

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.homm3guide.R
import cz.homm3guide.content.BlockKind
import cz.homm3guide.content.MapLocation
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.components.Banner
import cz.homm3guide.ui.components.BlockView
import cz.homm3guide.ui.components.CiteChips
import cz.homm3guide.ui.components.EmptyNote
import cz.homm3guide.ui.components.FilterField
import cz.homm3guide.ui.components.Missing
import cz.homm3guide.ui.components.NavRow
import cz.homm3guide.ui.components.ProductTags
import cz.homm3guide.ui.components.RulingCard
import cz.homm3guide.ui.components.Screen
import cz.homm3guide.ui.components.SectionTitle
import cz.homm3guide.ui.components.Tag
import cz.homm3guide.ui.components.TagRow
import cz.homm3guide.ui.components.containsWords
import cz.homm3guide.ui.components.relatedLinks
import cz.homm3guide.ui.nav.LocalNavigator
import cz.homm3guide.ui.nav.Route
import cz.homm3guide.ui.pictures.Figures
import cz.homm3guide.ui.pictures.PictureHint
import cz.homm3guide.ui.pictures.PictureRow
import cz.homm3guide.ui.pictures.Thumb
import cz.homm3guide.ui.pictures.anyShownAs
import cz.homm3guide.ui.text

@Composable
fun LocationList() {
    val guide = LocalGuide.current
    var query by rememberSaveable { mutableStateOf("") }
    val shown = guide.content.locations.filter { containsWords(query, it.name.en, it.name.cs) }
    Screen(title = stringResource(R.string.locations), spacing = 2) {
        item("filter") {
            Column {
                FilterField(query, { query = it }, stringResource(R.string.location_filter))
                PictureHint(guide.content.locations.filter { guide.filter.fits(it.products) }.mapNotNull { it.pics.anyShownAs("")?.id })
            }
        }
        if (shown.isEmpty()) item("empty") { EmptyNote(stringResource(R.string.nothing_matches)) }
        for ((category, locations) in shown.groupBy { it.category }) {
            item("category/$category") { SectionTitle(categoryTitle(category)) }
            items(locations, key = { it.id }) { LocationRow(it) }
        }
    }
}

@Composable
fun LocationRow(location: MapLocation) {
    val guide = LocalGuide.current
    val navigator = LocalNavigator.current
    val owned = guide.filter.fits(location.products)
    NavRow(
        title = text(location.name),
        onClick = { navigator.open(Route.Location(location.id)) },
        subtitle = listOfNotNull(
            location.blocks.firstOrNull { it.k == BlockKind.SUMMARY }?.t?.let { text(it).replace("**", "") },
            stringResource(R.string.not_owned).takeIf { !owned },
        ).joinToString(" · "),
        leading = { Thumb(location.pics.anyShownAs(text(location.name)), location.icon, width = 72.dp, muted = !owned) },
        muted = !owned,
    )
}

@Composable
fun LocationScreen(id: String) {
    val guide = LocalGuide.current
    val location = guide.content.location(id) ?: return Missing()
    Screen(title = text(location.name)) {
        item("tags") {
            TagRow {
                if (location.name[guide.lang.other] != location.name[guide.lang]) Tag(location.name[guide.lang.other], icon = "language")
                ProductTags(location.products)
            }
        }
        item("category") { Banner(categoryText(location.category), title = categoryTitle(location.category)) }
        item("picture") { LocationPictures(location) }
        items(location.blocks) { BlockView(it) }
        if (location.rulings.isNotEmpty()) {
            item("rulings") { SectionTitle(stringResource(R.string.open_points_here)) }
            items(location.rulings, key = { it }) { RulingCard(it) }
        }
        if (location.cites.isNotEmpty()) {
            item("cites") {
                SectionTitle(stringResource(R.string.sources_of_text))
                CiteChips(location.cites)
            }
        }
        relatedLinks(location.related)
    }
}

/** The entry of the book with the picture of the field, and more pictures where the books have some. */
@Composable
private fun LocationPictures(location: MapLocation) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        PictureRow(listOfNotNull(location.pics.anyShownAs(text(location.name))), height = 150.dp, icon = location.icon)
        Figures("location/${location.id}")
    }
}

@Composable
private fun categoryTitle(id: String): String = stringResource(
    when (id) {
        "flaggable" -> R.string.location_flaggable
        "visitable" -> R.string.location_visitable
        "revisitable" -> R.string.location_revisitable
        else -> R.string.location_other
    },
)

@Composable
private fun categoryText(id: String): String = stringResource(
    when (id) {
        "flaggable" -> R.string.location_flaggable_text
        "visitable" -> R.string.location_visitable_text
        "revisitable" -> R.string.location_revisitable_text
        else -> R.string.location_other_text
    },
)
