// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.engine

import cz.homm3guide.content.Lang
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RulingBookTest {
    private val content = TestContent.repository

    @Test
    fun `without choices the proposals of the review are used`() {
        val book = RulingBook(content, emptyMap())
        assertEquals("every-attack", book.reading("R-02"))
        assertEquals("combined", book.reading("R-03"))
        assertEquals("either-or", book.reading("R-18"))
        assertEquals("start-of-activation", book.reading("R-19"))
        assertEquals("recover-one", book.reading("R-34"))
        assertTrue(book.all().none { it.source == RulingSource.TABLE })
    }

    @Test
    fun `where the review proposes nothing the app does not either`() {
        val book = RulingBook(content, emptyMap())
        assertEquals(RulingSource.OPEN, book.state("R-25")!!.source)
        assertEquals(RulingSource.OPEN, book.state("R-27b")!!.source)
        assertNull(book.reading("R-25"))
        assertEquals("one clear answer", RulingSource.TEXT, book.state("R-05")!!.source)
    }

    @Test
    fun `a choice of the table is marked as such, even when it equals the proposal`() {
        val book = RulingBook(content, mapOf("R-02" to RulingChoice("first-attack"), "R-18" to RulingChoice("either-or")))
        assertEquals("first-attack", book.reading("R-02"))
        assertEquals(RulingSource.TABLE, book.state("R-02")!!.source)
        assertEquals(RulingSource.TABLE, book.state("R-18")!!.source)
    }

    @Test
    fun `own words replace the reading`() {
        val book = RulingBook(content, mapOf("R-03" to RulingChoice(text = "Hrdina jde vždy domů.")))
        val state = book.state("R-03")!!
        assertEquals(RulingSource.TABLE, state.source)
        assertEquals("Hrdina jde vždy domů.", state.ownText)
        assertNull(book.reading("R-03"))
    }

    @Test
    fun `unknown and empty choices are ignored`() {
        val book = RulingBook(content, mapOf("R-02" to RulingChoice("no-such-reading"), "R-03" to RulingChoice(text = "  ")))
        assertEquals(RulingSource.PROPOSED, book.state("R-02")!!.source)
        assertEquals(RulingSource.PROPOSED, book.state("R-03")!!.source)
    }

    @Test
    fun `the export says that nothing in it is official`() {
        val book = RulingBook(content, mapOf("R-02" to RulingChoice("first-attack")))
        val english = book.export(Lang.EN)
        assertTrue(english.startsWith("Table rulings (not official)"))
        assertTrue(english.contains("Chosen by the table: "))
        assertTrue(english.contains("R-25"))
        assertTrue(book.export(Lang.CS).startsWith("Domácí pravidla stolu (neoficiální)"))
        assertEquals(book.choosable().size, Regex("(?m)^R-\\d+").findAll(english).count())
    }

    @Test
    fun `campaign progress finds the next scenario`() {
        val order = content.scenarioHeads.filter { it.campaign?.id == "mb-core/castle-campaign" }.map { it.id }
        val start = CampaignProgress("mb-core/castle-campaign")
        assertEquals(order[0], start.next(order))
        val lost = start.with(order[0], CampaignEntry(ScenarioOutcome.LOST))
        assertEquals("a lost scenario is played again", order[0], lost.next(order))
        val won = order.fold(start) { progress, id -> progress.with(id, CampaignEntry(ScenarioOutcome.WON, Difficulty.NORMAL)) }
        assertNull(won.next(order))
        assertEquals(3, won.wonCount(order))
        assertEquals(order[1], won.with(order[1], null).next(order))
    }
}
