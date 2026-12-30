// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.content

import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class TextsTest {

    @Test
    fun `a text can be a plain string or a pair`() {
        val texts = Json.decodeFromString(ListSerializer(LText.serializer()), """["Tower", {"en": "Castle", "cs": "Hrad"}]""")
        assertEquals(listOf(LText("Tower"), LText("Castle", "Hrad")), texts)
        assertEquals("""["Tower",{"en":"Castle","cs":"Hrad"}]""", Json.encodeToString(ListSerializer(LText.serializer()), texts))
    }

    @Test
    fun `a missing Czech text falls back to English and says so`() {
        val text = LText("Tower")
        assertEquals("Tower", text[Lang.CS])
        assertTrue(text.isFallback(Lang.CS))
        assertFalse(text.isFallback(Lang.EN))
        assertFalse(LText("Castle", "Hrad").isFallback(Lang.CS))
    }

    @Test
    fun `page references are read and written`() {
        assertEquals(Cite("rulebook", 30), Cite.parse("rulebook:30"))
        assertEquals(Cite("rulebook", 30, 31), Cite.parse("rulebook:30-31"))
        assertEquals("rulebook:30-31", Cite("rulebook", 30, 31).toString())
        for (bad in listOf("rulebook", "rulebook:", ":3", "rulebook:x", "rulebook:5-4", "rulebook:0")) {
            assertThrows(bad, IllegalArgumentException::class.java) { Cite.parse(bad) }
        }
    }

    @Test
    fun `languages are recognised by their code`() {
        assertEquals(Lang.CS, Lang.of("cs"))
        assertEquals(Lang.CS, Lang.of("cs-CZ"))
        assertEquals(Lang.EN, Lang.of("en-GB"))
        assertEquals(Lang.EN, Lang.of("de"))
        assertEquals(Lang.EN, Lang.of(null))
    }

    @Test
    fun `folding removes Czech diacritics and keeps the length`() {
        val text = "Příliš žluťoučký kůň ÚPĚL ďábelské ódy, 2 × šíp – Osada"
        assertEquals("prilis zlutoucky kun upel dabelske ody, 2 × sip – osada", TextNormalizer.fold(text))
        assertEquals(text.length, TextNormalizer.fold(text).length)
    }

    @Test
    fun `ids stay searchable`() {
        assertEquals(listOf("f16"), TextNormalizer.words("F16"))
        assertEquals(listOf("f11"), TextNormalizer.words("#F11"))
        assertEquals(listOf("r05", "r", "05"), TextNormalizer.words("R-05"))
        assertEquals(listOf("aap0602", "aa", "p06", "02"), TextNormalizer.words("AA-p06-02"))
        assertEquals(listOf("dragons", "dragon", "s"), TextNormalizer.words("Dragon's"))
    }

    @Test
    fun `an empty product selection does not filter`() {
        assertTrue(ProductFilter(emptySet()).fits(listOf("cove")))
        val owned = ProductFilter(setOf("core", "cove"))
        assertTrue(owned.fits(emptyList<String>()))
        assertTrue(owned.fits(listOf("cove", "naval-battles")))
        assertFalse(owned.fits(listOf("inferno")))
        assertEquals(listOf("inferno"), owned.missing(listOf("core", "inferno")))
    }
}
