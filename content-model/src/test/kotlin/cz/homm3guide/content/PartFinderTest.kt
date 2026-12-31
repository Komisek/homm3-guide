// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.content

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PartFinderTest {
    private val content = TestContent.repository
    private val finder = PartFinder(content)

    @Test
    fun `a tray code leads to the model`() {
        val part = finder.find("n8").first()
        assertEquals("N8", part.spot?.cavity?.code)
        assertEquals("B1-TM1", part.spot?.tray?.id)
        assertEquals("models", part.family)
    }

    @Test
    fun `names work in both languages and without diacritics`() {
        for (query in listOf("Halberdiers", "halapartnici", "HALAPARTNÍCI")) {
            val found = finder.find(query)
            assertEquals(query, "C1", found.first().spot?.cavity?.code)
            assertTrue(query, found.any { it.section?.id?.startsWith("core/neutral-unit") == true })
        }
        assertEquals("dice", finder.find("kostky utoku").first().family)
        assertEquals("fortification", finder.find("Arrow Tower").first().family)
        assertEquals("round-tracker", finder.find("počítadlo kol").first().family)
    }

    @Test
    fun `the heading and the product count too, but names come first`() {
        val monoliths = finder.find("monolith")
        assertEquals(setOf("tokens", "models"), monoliths.map { it.family }.toSet())
        assertTrue(finder.find("spell cove").all { it.product == "cove" })
        assertTrue(finder.find("žeton pohybu").isNotEmpty())
        assertTrue(finder.find("").isEmpty())
        assertTrue(finder.find("xyzzy").isEmpty())
        assertTrue("a mark alone finds nothing", finder.find("#").isEmpty())
    }

    @Test
    fun `lines with one name are counted together`() {
        val boxes = finder.find("pandora box").filter { it.product == "sg-regular" }
        assertEquals(1, boxes.size)
        assertEquals(20, boxes.single().count)
    }

    @Test
    fun `whatever is found has a picture`() {
        assertEquals("cg-core/36/necropolis-hero-miniature-a", finder.find("n8").first().pic)
        // The guides show no model of the units of the base game, so the card stands for it.
        assertEquals(content.unit("core/castle/halberdiers")!!.pics.first(), finder.find("c1").first().pic)
        for (query in listOf("card", "token", "tile", "model", "book", "dice", "board")) {
            val found = finder.find(query)
            assertTrue(query, found.isNotEmpty())
            for (part in found) assertTrue("$query: ${part.name.en}", part.pic in content.pictures.pictures)
        }
    }

    @Test
    fun `the parts of all families together are the whole catalogue`() {
        val catalogue = content.components
        val families = content.storage.kinds.flatMap { catalogue.of(it.id) }.flatMap { it.sections }
        assertEquals(catalogue.products.flatMap { it.sections }.sumOf { it.items.size }, families.sumOf { it.items.size })
        val mixed = catalogue.products.flatMap { it.sections }.first { it.families.size > 1 }
        val parts = mixed.families.map { mixed.only(it)!! }
        assertEquals(mixed.sum, parts.sumOf { it.pieces!! })
        assertEquals(mixed.items.toSet(), parts.flatMap { it.items }.toSet())
    }

    @Test
    fun `every part belongs to a family of the storage profile`() {
        val known = content.storage.families.map { it.family }.toSet()
        val sections = content.components.products.flatMap { it.sections }
        assertEquals(emptySet<String>(), sections.flatMap { s -> listOf(s.family) + s.items.mapNotNull { it.family } }.toSet() - known)
        for (section in sections) assertNotNull(section.id, content.product(section.product))
    }

    @Test
    fun `units in the trays have a card`() {
        for (tray in content.trays) {
            assertNotNull(tray.id, content.storage.unitOfTray(tray.id))
            for (cavity in tray.cavities) {
                if (cavity.kind == "unit" || cavity.kind == "war_machine") assertNotNull(cavity.code, content.unit(cavity.unit.orEmpty())) else assertNull(cavity.unit)
                assertTrue("${cavity.code} has no heading", cavity.groupName != null || content.town(cavity.group.orEmpty()) != null)
            }
        }
    }

    @Test
    fun `places depend on the products, but a recorded one always counts`() {
        val storage = content.storage
        assertEquals(listOf("B1"), storage.places("map-tiles", listOf("core")).map { it.box })
        assertEquals(listOf("B1", "B2"), storage.places("map-tiles", listOf("cove", "core")).map { it.box })
        assertEquals(emptyList<String>(), storage.places("map-tiles", listOf("naval-battles")).map { it.box })
        val own = storage.with(listOf(UserPlace("map-tiles", "Shelf", "blue bag")))
        assertEquals(listOf("blue bag"), own.places("map-tiles", listOf("core")).map { own.unit(it.units.single())?.title?.en })
        val empty = storage.withoutPlaces(LText.same("none"))
        assertEquals(listOf(null), empty.places("map-tiles", listOf("core")).map { it.box })
        val first = empty.with(listOf(UserPlace("dice", "My box", "lid")))
        assertEquals("My box", first.box(first.places("dice", listOf("core")).single().box)?.title?.en)
    }
}
