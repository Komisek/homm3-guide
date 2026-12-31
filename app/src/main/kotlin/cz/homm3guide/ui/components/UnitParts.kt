// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import cz.homm3guide.R
import cz.homm3guide.content.Cost
import cz.homm3guide.content.GameUnit
import cz.homm3guide.content.UnitKind
import cz.homm3guide.content.UnitType
import cz.homm3guide.engine.CardValues
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.pictures.Shown
import cz.homm3guide.ui.pictures.Thumb
import cz.homm3guide.ui.pictures.isOnDevice
import cz.homm3guide.ui.pictures.shownAs

fun typeName(type: UnitType): Int = when (type) {
    UnitType.GROUND -> R.string.type_ground
    UnitType.FLYING -> R.string.type_flying
    UnitType.RANGED -> R.string.type_ranged
}

fun typeIcon(type: UnitType): String = when (type) {
    UnitType.GROUND -> "boot"
    UnitType.FLYING -> "wing"
    UnitType.RANGED -> "bow"
}

/** A small icon with a number. Screen readers hear the [label] instead of the icon. */
@Composable
fun IconValue(icon: String, value: String, label: String, modifier: Modifier = Modifier) {
    Row(
        modifier.clearAndSetSemantics { contentDescription = "$label: $value" },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        GuideIcon(icon, tint = MaterialTheme.colorScheme.primary, size = 17.dp)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}

/** Attack, Defense, Health Points and Initiative in one line. Unknown values show a question mark. */
@Composable
fun StatLine(values: CardValues, modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        IconValue("sword", values.attack?.toString() ?: "?", stringResource(R.string.attack))
        IconValue("shield", values.defense?.toString() ?: "?", stringResource(R.string.defense))
        IconValue("heart", values.hp?.toString() ?: "?", stringResource(R.string.hp))
        IconValue("feather", values.initiative?.toString() ?: "?", stringResource(R.string.initiative))
    }
}

val GameUnit.values: CardValues get() = CardValues(attack, defense, hp, initiative)

/** A price as icons with numbers; zeros are left out. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CostLine(cost: Cost, modifier: Modifier = Modifier) {
    FlowRow(modifier, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        if (cost.gold > 0) IconValue("gold", "${cost.gold}", stringResource(R.string.gold))
        if (cost.materials > 0) IconValue("materials", "${cost.materials}", stringResource(R.string.materials))
        if (cost.valuables > 0) IconValue("valuables", "${cost.valuables}", stringResource(R.string.valuables))
        if (cost == Cost()) Text(stringResource(R.string.free), style = MaterialTheme.typography.bodyMedium)
    }
}

/**
 * The sign of a unit in a list: its card with the star of the tier in the corner, or only the star while the picture is not there. A [pack]
 * shows its Pack side, if that picture is on the device. The other side follows in the enlarged view.
 */
@Composable
fun UnitBadge(unit: GameUnit, pack: Boolean = false, height: Dp = 60.dp) {
    val tier = unit.tier
    val icon = if (unit.kind == UnitKind.WAR_MACHINE) "machine" else "people"
    val sides = unit.sides()
    val card = if (pack) sides.lastOrNull { isOnDevice(it.id) } ?: sides.firstOrNull() else sides.firstOrNull()
    Box(contentAlignment = Alignment.BottomEnd) {
        Thumb(card, icon, width = height * 0.74f, height = height, list = sides) { if (tier != null) TierStar(tier, size = 34.dp) else IconBadge(icon, muted = true) }
        if (tier != null && card != null && isOnDevice(card.id)) {
            TierStar(tier, Modifier.background(MaterialTheme.colorScheme.surface, CircleShape).padding(1.dp), size = 20.dp)
        }
    }
}

/** The Few side of a Unit card, and its Pack side when some site shows one. */
@Composable
fun GameUnit.sides(): List<Shown> {
    val name = this[LocalGuide.current.lang]
    val front = pics.shownAs(if (hasPackSide || pack != null) "$name · ${stringResource(R.string.side_few)}" else name)
    return listOfNotNull(front, pack?.let { Shown(it, "$name · ${stringResource(R.string.side_pack)}") })
}

/** Where a unit card belongs: its faction, or the kind of card. */
@Composable
fun unitGroup(unit: GameUnit): String = when (unit.kind) {
    UnitKind.FACTION -> LocalGuide.current.faction(unit.faction).orEmpty()
    UnitKind.NEUTRAL -> stringResource(R.string.unit_neutral)
    UnitKind.SUMMONED -> stringResource(R.string.unit_summoned)
    UnitKind.CREATURE_BANK -> stringResource(R.string.unit_bank)
    UnitKind.WAR_MACHINE -> stringResource(R.string.unit_machine)
}
