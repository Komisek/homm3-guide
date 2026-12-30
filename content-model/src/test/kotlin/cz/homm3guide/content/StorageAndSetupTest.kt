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
        assertEquals((1..content.setup.size).toList(), content.setup.map { it.n })
    }
}
