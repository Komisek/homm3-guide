// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.play

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import cz.homm3guide.R
import cz.homm3guide.content.UnitType
import cz.homm3guide.engine.Fighter
import cz.homm3guide.engine.Opponent
import cz.homm3guide.engine.PlannedTake
import cz.homm3guide.engine.SetupPlanner
import cz.homm3guide.engine.Side
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.components.IconBadge
import cz.homm3guide.ui.components.TierStar
import cz.homm3guide.ui.components.UnitBadge
import cz.homm3guide.ui.components.sides
import cz.homm3guide.ui.drawings.drawingOf
import cz.homm3guide.ui.drawings.drawingRatio
import cz.homm3guide.ui.drawings.guardsId
import cz.homm3guide.ui.pictures.Shown
import cz.homm3guide.ui.pictures.Thumb

// What a Combat looks like on the table: the cards of the units, the board with its walls and guards, and the parts that have to be fetched.

/** The sign of a unit in Combat: its card with the side that lies up now. */
@Composable
fun FighterBadge(fighter: Fighter, height: Dp = 60.dp) {
    val unit = LocalGuide.current.units.unit(fighter.unitId)
    val tier = fighter.tier
    when {
        unit != null -> UnitBadge(unit, fighter.pack, height)
        fighter.tower -> Thumb(fighter.cards().single(), "tower", width = height * CARD_WIDTH, height = height) { IconBadge("tower", muted = true) }
        tier != null -> TierStar(tier, size = 34.dp)
        else -> IconBadge("people", muted = true)
    }
}

/** A little more than the width of a card with this height, so that the names in a list stand below each other. */
private const val CARD_WIDTH = 0.74f

/** The card of a unit with both sides, the one that lies up first, or the card of the Arrow Tower. */
@Composable
fun Fighter.cards(): List<Shown> {
    val guide = LocalGuide.current
    if (tower) return listOf(Shown(guide.content.kits.shared.getValue("arrow-tower").pic, stringResource(R.string.arrow_tower)))
    val sides = guide.units.unit(unitId)?.sides().orEmpty()
    return if (pack) sides.reversed() else sides
}

/** The games in which nobody places the guards against you: the rules fix the place of each one (Rulebook p29). */
private val GUARDS_BY_RULE = setOf("campaign", "solo", "cooperative")

/** The drawing of the board for exactly this Combat. In solo and cooperative games the listed guards already stand on it. */
@Composable
fun boardOf(table: CombatTable): String {
    val content = LocalGuide.current.content
    val combat = table.combat
    if (combat.battlefieldBoard) return drawingOf(if (combat.siege) "hex-siege" else "hex-board")
    if (combat.siege) return drawingOf("siege")
    val isByRule = combat.opponent == Opponent.NEUTRAL && table.isGame && (table.session.players.size == 1 || gameContent(table.session).head?.mode in GUARDS_BY_RULE)
    val guards = guardsId(combat.fighters.filter { it.side == Side.DEFENDER }.mapNotNull { it.unitId })
    return if (isByRule && content.drawingRatio(guards) != null) guards else drawingOf("combat-board")
}

/** The drawing of where a unit may go and whom it reaches. On the Battlefield board that depends on its Initiative, so there is none. */
fun movesOf(table: CombatTable, fighter: Fighter): String? = when {
    table.combat.battlefieldBoard || fighter.tower -> null
    fighter.type == UnitType.RANGED -> drawingOf("ranged")
    else -> drawingOf("unit-moves")
}

/** What has to be fetched for this Combat, and from where. The final battle of a Battlefield mode is fought on the board that is already there. */
@Composable
fun partsOf(table: CombatTable): List<PlannedTake> {
    val guide = LocalGuide.current
    val combat = table.combat
    if (table.isFinalBattle) return emptyList()
    return remember(guide.content, guide.profile, combat.siege, combat.battlefieldBoard) { SetupPlanner(guide.content, guide.profile, guide.owned).combatParts(combat.siege, combat.battlefieldBoard) }
}
