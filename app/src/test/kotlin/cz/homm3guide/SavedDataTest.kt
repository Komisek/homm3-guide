// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide

import cz.homm3guide.content.Block
import cz.homm3guide.content.BlockKind
import cz.homm3guide.content.Cite
import cz.homm3guide.content.ComponentKind
import cz.homm3guide.content.Confidence
import cz.homm3guide.content.LText
import cz.homm3guide.content.Lang
import cz.homm3guide.content.PackingOrder
import cz.homm3guide.content.PackingStep
import cz.homm3guide.content.StorageBox
import cz.homm3guide.content.StorageFamily
import cz.homm3guide.content.StorageGap
import cz.homm3guide.content.StorageProfile
import cz.homm3guide.content.StorageUnit
import cz.homm3guide.content.Tier
import cz.homm3guide.content.UnitType
import cz.homm3guide.content.UserPlace
import cz.homm3guide.data.Backup
import cz.homm3guide.data.ProfileChoice
import cz.homm3guide.data.Settings
import cz.homm3guide.data.TextSize
import cz.homm3guide.data.ThemeMode
import cz.homm3guide.engine.ArmyUnit
import cz.homm3guide.engine.CampaignEntry
import cz.homm3guide.engine.CampaignProgress
import cz.homm3guide.engine.CardValues
import cz.homm3guide.engine.CombatEnding
import cz.homm3guide.engine.CombatState
import cz.homm3guide.engine.Countdown
import cz.homm3guide.engine.Difficulty
import cz.homm3guide.engine.EndWay
import cz.homm3guide.engine.Fighter
import cz.homm3guide.engine.GameSession
import cz.homm3guide.engine.Leader
import cz.homm3guide.engine.Morale
import cz.homm3guide.engine.Opponent
import cz.homm3guide.engine.PlayerState
import cz.homm3guide.engine.Purse
import cz.homm3guide.engine.RulingChoice
import cz.homm3guide.engine.ScenarioOutcome
import cz.homm3guide.engine.Seat
import cz.homm3guide.engine.SetupConfig
import cz.homm3guide.engine.Side
import cz.homm3guide.engine.Stage
import cz.homm3guide.engine.TownAction
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * An update must not lose the data of its users. Every backup file here was written by the version in its name with a value in every field;
 * the database keeps games in the same form. When this test fails, do not change the file: give new fields a default and
 * let renamed ones still be read under their old name.
 */
class SavedDataTest {

    private fun read(version: String): Backup? = Backup.parse(checkNotNull(javaClass.getResource("/backup-$version.json")).readText())

    @Test
    fun `everything that version 0_8_0 saved can still be read`() = assertEquals(SAVED, read("0.8.0"))

    @Test
    fun `everything that version 0_9_0 saved can still be read`() = assertEquals(SAVED_WITH_PICTURES, read("0.9.0"))

    private companion object {
        val SETTINGS = Settings(
            contentLanguage = Lang.EN, showOtherLanguage = false, owned = setOf("core", "rampart"), unconfirmed = setOf("naval-battles"),
            profile = ProfileChoice.OWN, difficulty = Difficulty.HARD, showSpoilers = true, theme = ThemeMode.DARK, textSize = TextSize.LARGEST,
            keepScreenOn = false, welcomeDone = true,
        )

        val PLAYER = PlayerState(
            name = "A", faction = "Castle", heroId = "castle/catherine-knight", team = 1, experience = 5, pool = Purse(12, 4, 1), income = Purse(10, 2, 1),
            usedActions = TownAction.entries.toSet(), buildings = setOf("City Hall"), expertUsed = 1, expertBonus = 1, moves = 2, secondaryHero = true,
            secondaryMoves = 1, morale = Morale.NEGATIVE, discardHand = true, army = listOf(ArmyUnit(1, "Griffins", "core/castle/griffins", pack = true)),
            incomeTaken = true, turnDone = true,
        )

        val FIGHTER = Fighter(
            key = 1, side = Side.ATTACKER, name = "Griffins", unitId = "core/castle/griffins", armyKey = 1, tier = Tier.BRONZE, type = UnitType.FLYING,
            few = CardValues(2, 0, 4, 6), packValues = CardValues(4, 1, 5, 9), pack = true, damage = 2, actedAt = 9, retaliated = true, defending = true,
            paralysed = true, defeated = true,
        )

        val COMBAT = CombatState(
            opponent = Opponent.HERO, attacker = 0, defender = 1, fieldLevel = 4, attackerLeader = Leader.SECONDARY, defenderLeader = Leader.NOBODY,
            siege = true, battlefieldBoard = true, token = Side.DEFENDER, round = 2, fighters = listOf(FIGHTER, Fighter(2, Side.DEFENDER, "Arrow Tower", tower = true)),
            spellCast = setOf(Side.ATTACKER), started = true, ending = CombatEnding(EndWay.SURRENDER, Side.DEFENDER),
        )

        val SESSION = GameSession(
            id = "game", startedAt = 1_000, title = "Friday",
            config = SetupConfig("mb-core/brave-new-world", listOf(Seat("A", "Castle", "castle/catherine-knight", 1), Seat("B")), Difficulty.IMPOSSIBLE, true),
            stage = Stage.PLAYING, setupDone = setOf("hero/0"), setupSkipped = setOf("map"), round = 3, lastRound = 9, everyRoundPays = true,
            startsAlternate = true, maxLevel = 5, roundTasks = setOf("tracker"), players = listOf(PLAYER, PlayerState("B", morale = Morale.POSITIVE)), active = 1,
            combat = COMBAT, countdowns = listOf(Countdown(1, "Time token", 2)), tutorialDone = setOf(1, 2), eventsDone = setOf(0),
            score = listOf(mapOf(0 to 1), mapOf(2 to 3)), packed = setOf("sweep/dice"), notes = "Bring snacks",
        )

        val PROFILE = StorageProfile(
            id = StorageProfile.PUBLISHED, title = LText("My boxes", "Moje krabice"), note = LText("Note", "Poznámka"),
            boxes = listOf(
                StorageBox(
                    "B1", LText("Box 1", "Krabice 1"), listOf("core"), listOf(Block(BlockKind.BULLET, LText("Lid", "Víko"), c = listOf(Cite("rulebook", 5, 6)))),
                    listOf(StorageUnit("B1/A", LText("Bag", "Sáček"), Confidence.PHOTO, layer = 1, tray = "B1-TM1", state = "sealed", blocks = listOf(Block(BlockKind.CAUTION, LText("Red"))))),
                ),
            ),
            kinds = listOf(ComponentKind("dice", LText("Dice", "Kostky"), LText("Three colours", "Tři barvy"))),
            families = listOf(StorageFamily("dice", "B1", listOf("B1/A"), LText("Dice", "Kostky"), LText("Three colours", "Tři barvy"), LText("Two are spare"), Confidence.INVENTORY)),
            packing = listOf(PackingOrder("B1", Confidence.INFERRED, listOf(PackingStep(LText("Bag first"), listOf("B1/A"))), listOf(Block(BlockKind.CAUTION, LText("Gently"))))),
            gaps = listOf(StorageGap("B1", LText("Which bag?"), LText("No label"), LText("Look"))),
        )

        val SAVED = Backup(
            settings = SETTINGS,
            session = SESSION,
            rulings = mapOf("R-03" to RulingChoice("combined"), "R-22" to RulingChoice(text = "Only artifacts")),
            places = listOf(UserPlace("dice", "Box 1", "on top")),
            campaigns = listOf(CampaignProgress("castle", mapOf("mb-core/homecoming" to CampaignEntry(ScenarioOutcome.WON, Difficulty.EASY, "castle/catherine-knight", "2 cards", 5_000)))),
            profile = PROFILE,
            packValues = mapOf("core/castle/griffins" to CardValues(4, 1, 5, 9)),
        )

        /** Version 0.9.0 brought the choices for the download of the pictures, and the first building of a tile with two. */
        val SAVED_WITH_PICTURES = SAVED.copy(
            settings = SETTINGS.copy(picturesOnlyOnWifi = false, picturesFromWeb = false),
            session = SESSION.copy(players = listOf(PLAYER.copy(buildings = PLAYER.buildings + "bronze")) + SESSION.players.drop(1)),
        )
    }
}
