// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.content

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StorageAndSetupTest {
    private val content = TestContent.repository
    private val storage = content.storage

    @Test
    fun `every family is in an existing place or marked as unknown`() {
        for (family in storage.families) {
            if (family.box != null) assertNotNull("${family.family}: ${family.box}", storage.box(family.box))
            for (id in family.units) {
                assertNotNull("${family.family}: $id", storage.unit(id))
                assertEquals("${family.family}: $id lies in another box", family.box, storage.boxOfUnit(id)?.id)
            }
        }
    }

    @Test
    fun `every family has a general name that fits all boxes`() {
        assertEquals(storage.kinds.map { it.id }.toSet(), storage.families.map { it.family }.toSet())
        assertEquals(storage.kinds.size, storage.kinds.distinctBy { it.id }.size)
        // Counts belong to the boxes of the example, not to every collection.
        for (kind in storage.kinds) assertTrue(kind.name.en, Lang.entries.all { kind.name[it].none(Char::isDigit) })
    }

    @Test
    fun `the setup steps only ask for families of the profile`() {
        val known = storage.families.map { it.family }.toSet()
        val asked = content.setup.flatMap { step -> step.take.map { it.family } }.toSet()
        assertEquals(emptySet<String>(), asked - known)
    }

    @Test
    fun `packing orders name existing places and every place once`() {
        for (order in storage.packing) {
            val named = order.steps.flatMap { it.units }
            named.forEach { assertNotNull("${order.box}: $it", storage.unit(it)) }
            assertEquals(order.box, named.size, named.toSet().size)
        }
    }

    @Test
    fun `trays of the profile exist`() {
        val trays = content.trays.map { it.id }.toSet()
        storage.boxes.flatMap { it.units }.mapNotNull { it.tray }.forEach { assertTrue(it, it in trays) }
    }

    @Test
    fun `a profile survives export and import`() {
        val text = ContentRepository.LENIENT.encodeToString(StorageProfile.serializer(), storage)
        assertEquals(storage, ContentRepository.STRICT.decodeFromString(StorageProfile.serializer(), text))
    }

    @Test
    fun `setup steps are numbered without gaps`() {
        // Steps that only the Battlefield modes have carry no number of the Rulebook.
        assertEquals((1..25).toList(), content.setup.filter { it.modes.isEmpty() || "standard" in it.modes }.map { it.n })
        assertTrue(content.setup.filter { it.n == null }.all { it.id.startsWith("bf-") && "standard" !in it.modes })
    }

    @Test
    fun `a recorded place replaces the one of the example`() {
        val family = content.storage.families.first { it.units.isNotEmpty() }.family
        val box = content.storage.boxes.first()

        val profile = content.storage.with(listOf(UserPlace(family, box.title.en, "small bag")))

        val found = profile.family(family).single()
        assertEquals(box.id, found.box)
        assertEquals(Confidence.USER, found.confidence)
        assertEquals("small bag", profile.unit(found.units.single())?.title?.en)
        assertEquals(content.storage.boxes.size, profile.boxes.size)
        assertEquals(content.storage.families.map { it.family }.toSet(), profile.families.map { it.family }.toSet())
    }

    @Test
    fun `without the example every family is there but has no place until one is recorded`() {
        val empty = content.storage.withoutPlaces(LText.same("nothing"))
        assertTrue(empty.boxes.isEmpty())
        assertTrue(empty.families.all { it.units.isEmpty() && it.confidence == Confidence.UNKNOWN })
        assertEquals(empty.families.size, empty.families.distinctBy { it.family }.size)

        val (first, second) = empty.families.map { it.family }
        val profile = empty.with(listOf(UserPlace(first, "Shoebox", "left"), UserPlace(second, "shoebox", "right"), UserPlace("no-such-family", "Shoebox", "")))

        assertEquals(listOf("Shoebox"), profile.boxes.map { it.title.en })
        assertEquals(listOf("left", "right"), profile.boxes.single().units.map { it.title.en })
        assertEquals(profile.boxes.single(), profile.boxOfUnit(profile.family(first).single().units.single()))
    }

    @Test
    fun `another owner can record places on top of a published profile`() {
        val family = storage.kinds.first().id
        val mine = storage.with(listOf(UserPlace(family, "Shoebox", "left"))).published(LText.same("Mine"))

        assertEquals("Mine", mine.title.en)
        assertTrue(mine.boxes.flatMap { it.units }.none { it.confidence == Confidence.USER || it.layer == StorageProfile.USER_LAYER })
        assertEquals("left", mine.unit(mine.family(family).single().units.single())?.title?.en)
        assertEquals("Shoebox", mine.box(mine.family(family).single().box)?.title?.en)

        val theirs = mine.with(listOf(UserPlace(family, "Shoebox", "right")))
        val units = theirs.boxes.flatMap { box -> box.units.map { it.id } }
        assertEquals(units.size, units.toSet().size)
        assertEquals("right", theirs.unit(theirs.family(family).single().units.single())?.title?.en)
    }

    @Test
    fun `an older profile learns new kinds of components`() {
        val old = storage.copy(kinds = storage.kinds.drop(1), families = storage.families.filter { it.family != storage.kinds.first().id })
        val completed = old.withKinds(storage.kinds)
        assertEquals(storage.kinds.toSet(), completed.kinds.toSet())
        assertEquals(Confidence.UNKNOWN, completed.family(storage.kinds.first().id).single().confidence)
        assertEquals(storage, storage.withKinds(storage.kinds))
    }
}
