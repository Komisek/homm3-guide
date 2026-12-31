// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide

import androidx.activity.compose.setContent
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToKey
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import cz.homm3guide.content.Lang
import cz.homm3guide.engine.CombatState
import cz.homm3guide.engine.Difficulty
import cz.homm3guide.engine.GameFactory
import cz.homm3guide.engine.GameSession
import cz.homm3guide.engine.Opponent
import cz.homm3guide.engine.Seat
import cz.homm3guide.engine.SetupConfig
import cz.homm3guide.engine.SetupPlanner
import cz.homm3guide.engine.Side
import cz.homm3guide.engine.Stage
import cz.homm3guide.engine.TownAction
import cz.homm3guide.ui.GuideApp
import cz.homm3guide.ui.nav.Route
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.robolectric.annotation.Config

/**
 * Draws the pictures of the README files. After a change of these screens copy build/screens/readme-* to docs/screenshots. They show the app
 * as it is without a download, so there is no picture of the game on them, and there must never be one.
 */
abstract class ReadmePicturesTest(private val lang: Lang) : AppTest() {

    private lateinit var controller: NavHostController

    /** With [act], something is done on the page before it is drawn. */
    private fun draw(name: String, route: Route, session: GameSession? = null, act: () -> Unit = {}) {
        compose.runOnUiThread {
            session?.let(guide.sessions::start)
            controller.navigate(route) { popUpTo(Route.Play) }
        }
        compose.waitForIdle()
        assertEquals("$route exists", 0, count(compose.activity.getString(R.string.missing_title)))
        act()
        picture("readme-${lang.name.lowercase()}-$name")
    }

    @Test
    fun `pictures for the README`() {
        val content = guide.content
        val storage = content.storage
        val owned = storage.boxes.flatMap { it.products }.toSet()
        runBlocking { guide.settings.update { it.copy(welcomeDone = true, owned = owned) } }
        compose.runOnUiThread {
            compose.activity.setContent {
                controller = rememberNavController()
                GuideApp(guide, controller)
            }
        }
        compose.waitForIdle()

        val player = if (lang == Lang.CS) "Hráč" else "Player"
        val seats = listOf(Seat("$player 1", "Castle", "castle/catherine-knight"), Seat("$player 2", "Necropolis", "necropolis/sandro-necromancer"))
        val config = SetupConfig("mb-core/brave-new-world", seats, Difficulty.NORMAL)
        val steps = SetupPlanner(content, storage, owned).plan(config).steps
        val setup = GameFactory(content).create("readme", 0, "Brave New World", config, lang)
        val ready = steps.takeWhile { it.id != "models" }.flatMap { step -> step.parts.map { it.id } }.toSet()
        draw("setup", Route.Setup, setup.copy(setupDone = ready))

        val game = setup.copy(stage = Stage.PLAYING, round = 3)
        draw("round", Route.Game, game)
        val town = game.players.first().copy(buildings = setOf("City Hall", "Citadel", "bronze"), usedActions = setOf(TownAction.POPULATION), experience = 3)
        draw("player", Route.Game, game.copy(players = listOf(town) + game.players.drop(1))) {
            compose.onNode(hasText(town.name) and isSelectable()).performClick()
            compose.onNodeWithTag("list").performScrollToKey("0/town")
        }

        fun CombatState.with(side: Side, id: String) = content.unit(id)!!.let { with(side, it, if (lang == Lang.CS) it.nameCs ?: it.name else it.name) }
        val combat = CombatState(Opponent.NEUTRAL, attacker = 0, fieldLevel = 2, started = true)
            .with(Side.ATTACKER, "core/castle/griffins").with(Side.ATTACKER, "core/castle/marksmen")
            .with(Side.DEFENDER, "core/neutral/skeletons").with(Side.DEFENDER, "core/neutral/zombies")
        draw("combat", Route.Combat, game.copy(combat = combat))

        draw("rules", Route.Article("rules/combat/ranged"))
        draw("boxes", Route.Tray("B1-TM1", "C8"))
        draw("map", Route.Scenario("mb-core/unholy-quest")) { compose.onNodeWithTag("list").performScrollToKey("map") }
        draw("pictures", Route.Pictures)
    }
}

@Config(sdk = [35], qualifiers = "en-rUS-w411dp-h891dp-hdpi")
class EnglishReadmePicturesTest : ReadmePicturesTest(Lang.EN)

@Config(sdk = [35], qualifiers = "cs-rCZ-w411dp-h891dp-hdpi")
class CzechReadmePicturesTest : ReadmePicturesTest(Lang.CS)
