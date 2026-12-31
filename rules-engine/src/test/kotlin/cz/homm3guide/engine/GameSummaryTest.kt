// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.engine

import cz.homm3guide.content.Lang
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class GameSummaryTest {
    private val content = TestContent.repository

    private val session: GameSession = run {
        val seats = listOf(Seat("Anna", "Castle", "castle/catherine-knight", 0), Seat("Petr", "Necropolis", null, 1))
        GameFactory(content).create("game", 0L, "Monk's Retreat", SetupConfig("mb-core/monks-retreat", seats, Difficulty.HARD), Lang.CS)
            .copy(round = 4, notes = "Petr hosts the next evening.")
            .player(0) {
                it.copy(experience = 3, pool = Purse(15, 4, 1), army = emptyList(), buildings = setOf("City Hall", "bronze"))
                    .withUnit(content.unit("core/castle/marksmen")!!, "Marksmen", pack = true).withUnit("Wolves", null)
            }
            .player(1) { it.copy(experience = 0, pool = Purse(), army = emptyList(), buildings = emptySet()) }
    }

    @Test
    fun `the state of a game in plain words`() {
        assertEquals(
            """
            Monk's Retreat
            Round 4 of 7 · Hard

            Anna · Castle · Catherine
            Level 2 and a half · 15 Gold, 4 Building Materials, 1 Valuables
            Army: Marksmen (Pack), Wolves
            Buildings: City Hall, Bronze Dwelling

            Petr · Necropolis
            Level 1 · 0 Gold, 0 Building Materials, 0 Valuables

            Notes: Petr hosts the next evening.
            """.trimIndent(),
            GameSummary(content, Lang.EN).of(session),
        )
    }

    @Test
    fun `the same in Czech, and without what is not there`() {
        val lines = GameSummary(content, Lang.CS).of(session.copy(lastRound = null, notes = " ")).lines()
        assertEquals("4. kolo · Obtížná", lines[1])
        assertEquals("Anna · Hrad · Catherine", lines[3])
        assertEquals("Úroveň 2 a půl · zlato 15, stavební materiály 4, cennosti 1", lines[4])
        assertEquals("Armáda: elitní střelci (tlupa), Wolves", lines[5])
        assertEquals("Budovy: City Hall, bronzový příbytek", lines[6])
        assertFalse(lines.any { "Poznámky" in it })
    }
}
