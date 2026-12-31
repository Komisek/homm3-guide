// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.rules

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import cz.homm3guide.R
import cz.homm3guide.content.Cost
import cz.homm3guide.content.GameUnit
import cz.homm3guide.content.Link
import cz.homm3guide.content.Tier
import cz.homm3guide.content.UnitKind
import cz.homm3guide.engine.CardValues
import cz.homm3guide.ui.LocalApp
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.components.Banner
import cz.homm3guide.ui.components.BannerKind
import cz.homm3guide.ui.components.CardValuesSheet
import cz.homm3guide.ui.components.CiteChips
import cz.homm3guide.ui.components.CitedText
import cz.homm3guide.ui.components.CostLine
import cz.homm3guide.ui.components.EmptyNote
import cz.homm3guide.ui.components.Fact
import cz.homm3guide.ui.components.FilterChips
import cz.homm3guide.ui.components.FilterField
import cz.homm3guide.ui.components.GuideIcon
import cz.homm3guide.ui.components.Missing
import cz.homm3guide.ui.components.NavRow
import cz.homm3guide.ui.components.Panel
import cz.homm3guide.ui.components.ProductTags
import cz.homm3guide.ui.components.Screen
import cz.homm3guide.ui.components.SectionTitle
import cz.homm3guide.ui.components.StatLine
import cz.homm3guide.ui.components.Tag
import cz.homm3guide.ui.components.TagRow
import cz.homm3guide.ui.components.TierStar
import cz.homm3guide.ui.components.UnitBadge
import cz.homm3guide.ui.components.containsWords
import cz.homm3guide.ui.components.relatedLinks
import cz.homm3guide.ui.components.sides
import cz.homm3guide.ui.components.tierName
import cz.homm3guide.ui.components.typeIcon
import cz.homm3guide.ui.components.typeName
import cz.homm3guide.ui.components.unitGroup
import cz.homm3guide.ui.components.values
import cz.homm3guide.ui.nav.LocalNavigator
import cz.homm3guide.ui.nav.Route
import cz.homm3guide.ui.pictures.PictureHint
import cz.homm3guide.ui.pictures.PictureRow
import cz.homm3guide.ui.pictures.Shown
import cz.homm3guide.ui.pictures.isOnDevice
import cz.homm3guide.ui.pictures.shownAs
import cz.homm3guide.ui.text

/** What the list of units can be narrowed down to: a faction, or a kind of card outside the factions. */
private val KINDS = listOf(UnitKind.NEUTRAL, UnitKind.SUMMONED, UnitKind.CREATURE_BANK, UnitKind.WAR_MACHINE)

@Composable
fun UnitList() {
    val guide = LocalGuide.current
    var query by rememberSaveable { mutableStateOf("") }
    var group by rememberSaveable { mutableStateOf<String?>(null) }
    var tier by rememberSaveable { mutableStateOf<Tier?>(null) }
    val factions = guide.content.factions.map { it.first }
    val shown = guide.content.units.filter { unit ->
        (group == null || unit.faction == group || unit.kind.name == group) && (tier == null || unit.tier == tier) &&
            containsWords(query, unit.name, unit.nameCs)
    }
    Screen(title = stringResource(R.string.units), spacing = 2) {
        item("filter") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterField(query, { query = it }, stringResource(R.string.unit_filter))
                FilterChips(
                    options = factions + KINDS.map { it.name },
                    selected = group,
                    label = { id -> KINDS.firstOrNull { it.name == id }?.let { kindName(it) } ?: guide.faction(id).orEmpty() },
                    onSelect = { group = it },
                )
                FilterChips(Tier.entries, tier, { stringResource(tierName(it)) }, { tier = it })
                PictureHint(guide.content.units.filter { guide.filter.fits(it.product) }.mapNotNull { it.pics.firstOrNull() })
            }
        }
        if (shown.isEmpty()) item("empty") { EmptyNote(stringResource(R.string.nothing_matches)) }
        for ((name, units) in shown.groupBy { it.faction ?: it.kind.name }) {
            item("group/$name") { SectionTitle(unitGroup(units.first())) }
            items(units, key = { it.id }) { UnitRow(it) }
        }
    }
}

@Composable
private fun kindName(kind: UnitKind): String = stringResource(
    when (kind) {
        UnitKind.FACTION -> R.string.term_faction
        UnitKind.NEUTRAL -> R.string.unit_neutral
        UnitKind.SUMMONED -> R.string.unit_summoned
        UnitKind.CREATURE_BANK -> R.string.unit_bank
        UnitKind.WAR_MACHINE -> R.string.unit_machine
    },
)

@Composable
fun UnitRow(unit: GameUnit) {
    val guide = LocalGuide.current
    val navigator = LocalNavigator.current
    val owned = guide.filter.fits(unit.product)
    Column {
        NavRow(
            title = unit[guide.lang],
            onClick = { navigator.open(Route.UnitCard(unit.id)) },
            subtitle = listOfNotNull(
                unit[guide.lang.other].takeIf { guide.settings.showOtherLanguage && it != unit[guide.lang] },
                stringResource(R.string.not_owned).takeIf { !owned },
            ).joinToString(" · "),
            leading = { UnitBadge(unit) },
            muted = !owned,
            values = { if (unit.hp != null) StatLine(unit.values) },
        )
    }
}

@Composable
fun UnitScreen(id: String) {
    val guide = LocalGuide.current
    val unit = guide.content.unit(id) ?: return Missing()
    Screen(title = unit[guide.lang]) {
        item("head") {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                unit.tier?.let { TierStar(it, size = 48.dp) }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (unit[guide.lang.other] != unit[guide.lang]) Text(unit[guide.lang.other], style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    TagRow {
                        Tag(unitGroup(unit))
                        unit.type?.let { Tag(stringResource(typeName(it)), icon = typeIcon(it)) }
                        unit.tier?.let { Tag(stringResource(tierName(it))) }
                        ProductTags(listOf(unit.product))
                    }
                }
            }
        }
        item("pictures") { UnitPictures(unit) }
        if (unit.hp != null) item("stats") { StatPanel(unit) }
        item("ability") {
            SectionTitle(stringResource(R.string.ability))
            Text(
                unit.ability?.let { text(it) } ?: stringResource(if (unit.abilityState == "unknown") R.string.unknown else R.string.unit_no_ability),
                style = MaterialTheme.typography.bodyLarge,
            )
        }
        unit.doubt?.let { doubt -> item("doubt") { Banner(text(doubt), kind = BannerKind.CAUTION) } }
        if (unit.hasPackSide) item("pack") { PackPanel(unit) }
        item("price") { Prices(unit) }
        item("cites") {
            SectionTitle(stringResource(R.string.sources_of_text))
            CiteChips(unit.cites)
        }
        relatedLinks(
            when (unit.kind) {
                UnitKind.FACTION -> listOf("rules/units/abilities", "rules/units/few-pack", "rules/town/recruit-reinforce")
                UnitKind.NEUTRAL -> listOf("rules/units/neutral", "rules/units/abilities", "rules/combat/neutral-setup")
                else -> listOf("rules/units/abilities")
            }.filter { guide.content.article(it) != null }.map { Link(Link.ARTICLE, it) },
        )
    }
}

/** The card and the model. The Pack side comes from the fan wiki when it is loaded, otherwise the official leaflet shows it in small. */
@Composable
private fun UnitPictures(unit: GameUnit) {
    val name = unit[LocalGuide.current.lang]
    val pack = unit.pack?.takeIf { isOnDevice(it) }
    val pictures = listOfNotNull(
        unit.pics.shownAs(if (unit.hasPackSide) stringResource(R.string.unit_few_side) else name),
        pack?.let { Shown(it, stringResource(R.string.side_pack)) } ?: unit.leaflet?.let { Shown(it, stringResource(R.string.unit_leaflet)) },
        unit.model?.let { Shown(it, stringResource(R.string.kind_unit)) },
    )
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        PictureRow(pictures, height = 176.dp, icon = "people", showTitles = true)
        if (unit.pack != null && pack == null && unit.pics.all { isOnDevice(it) }) {
            val navigator = LocalNavigator.current
            Text(stringResource(R.string.unit_pack_wiki), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            TextButton(onClick = { navigator.open(Route.Pictures) }) { Text(stringResource(R.string.pictures_missing_open)) }
        }
    }
}

@Composable
private fun StatPanel(unit: GameUnit) {
    Panel {
        if (unit.hasPackSide) Text(stringResource(R.string.unit_few_side), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        BigStats(unit.values)
    }
}

@Composable
private fun BigStats(values: CardValues) {
    BigStatRow {
        BigStat("sword", values.attack, stringResource(R.string.attack))
        BigStat("shield", values.defense, stringResource(R.string.defense))
        BigStat("heart", values.hp, stringResource(R.string.hp))
        BigStat("feather", values.initiative, stringResource(R.string.initiative))
    }
}

/** The Pack side is not printed in the books. Players can add the numbers of their own card. */
@Composable
private fun PackPanel(unit: GameUnit) {
    val app = LocalApp.current
    val values = LocalGuide.current.units.pack(unit.id)
    var editing by rememberSaveable { mutableStateOf(false) }
    val isEmpty = values == CardValues()
    Panel {
        Text(
            stringResource(if (isEmpty) R.string.side_pack else R.string.unit_pack_yours),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (isEmpty) Text(stringResource(R.string.unit_pack_side), style = MaterialTheme.typography.bodyMedium) else BigStats(values)
        TextButton(onClick = { editing = true }) { Text(stringResource(if (isEmpty) R.string.values_enter else R.string.change)) }
    }
    if (editing) {
        CardValuesSheet("${unit[LocalGuide.current.lang]} · ${stringResource(R.string.side_pack)}", stringResource(R.string.values_pack_note), values, onClose = { editing = false }, card = unit.sides().getOrNull(1)) { typed ->
            app.launch { user.savePack(unit.id, typed) }
        }
    }
}

/** The [BigStat] values of a card next to each other, in two lines where one is too short. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BigStatRow(content: @Composable () -> Unit) {
    FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalArrangement = Arrangement.spacedBy(8.dp)) { content() }
}

@Composable
fun BigStat(icon: String, value: Int?, label: String) {
    Column(Modifier.padding(horizontal = 6.dp).semantics(mergeDescendants = true) {}, horizontalAlignment = Alignment.CenterHorizontally) {
        GuideIcon(icon, tint = MaterialTheme.colorScheme.primary)
        Text(value?.toString() ?: "?", style = MaterialTheme.typography.headlineSmall)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun Prices(unit: GameUnit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle(stringResource(R.string.unit_card))
        Price(R.string.recruitment, unit.recruit)
        Price(R.string.reinforcement, unit.reinforce)
        unit.factoryPrice?.let { Fact(stringResource(R.string.unit_price_factory), "$it ${stringResource(R.string.gold)}") }
        unit.tradingPostPrice?.let { Fact(stringResource(R.string.unit_price_post), "$it ${stringResource(R.string.gold)}") }
        unit.copies?.let { Fact(stringResource(R.string.unit_copies), "$it") }
    }
}

@Composable
private fun Price(label: Int, cost: Cost?) {
    if (cost != null) Fact(stringResource(label)) { CostLine(cost) }
}
