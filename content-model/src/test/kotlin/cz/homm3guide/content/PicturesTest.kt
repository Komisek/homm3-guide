// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.content

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.sqrt

/** The crop map covers every entry of the content, and every reference in it can be followed. */
class PicturesTest {
    private val content = TestContent.repository
    private val book = content.pictures

    private val sections = content.components.products.flatMap { it.sections }

    /** Every entry that must have a picture, by its name. */
    private val entries: Map<String, List<String>> = buildMap {
        content.units.forEach { put("unit ${it.id}", it.pics) }
        content.heroes.forEach { put("hero ${it.id}", it.pics) }
        content.towns.forEach { town ->
            put("town ${town.faction}", town.pics)
            town.buildings.forEach { put("building ${town.faction} ${it.name}", it.pics) }
        }
        content.tiles.forEach { put("tile ${it.id}", it.pics) }
        content.locations.forEach { put("location ${it.id}", it.pics) }
        content.symbols.forEach { put("symbol ${it.id}", it.pics) }
        sections.forEach { section -> section.items.forEachIndexed { n, item -> put("part ${section.id} $n ${item.name.en}", item.pics) } }
        content.trays.forEach { put("tray ${it.id}", listOfNotNull(it.pic)) }
    }

    @Test
    fun `every entry of the content has a picture in an official document`() {
        val without = entries.filterValues { it.isEmpty() }.keys
        assertEquals(emptySet<String>(), without)
        entries.forEach { (name, pics) -> pics.forEach { assertNotNull("$name: $it", book.pictures[it]) } }
        // Cards, tokens, boards, books, dice, cubes and models: all of them are parts of the catalogue.
        assertEquals(1397, sections.sumOf { it.items.size })
        assertEquals(content.units.size + content.heroes.size + content.tiles.size, 369)
    }

    @Test
    fun `cards have a reverse side where the guides show one`() {
        content.heroes.forEach { assertEquals(it.id, 2, it.pics.size) }
        content.tiles.forEach { assertEquals(it.id, 2, it.pics.size) }
        content.towns.forEach { town ->
            assertEquals(town.faction, 2, town.pics.size)
            assertEquals(town.faction, 7, town.buildings.size)
            town.buildings.forEach { assertEquals("${town.faction}: ${it.name}", 2, it.pics.size) }
        }
        // The two faces of one Hero card are the same two pictures in the other order.
        content.heroes.forEach { assertEquals(it.id, it.pics.reversed(), content.hero(it.otherSide!!)!!.pics) }
    }

    @Test
    fun `different entries of one kind never share their front`() {
        fun differ(what: String, fronts: List<String>) =
            assertEquals(what, emptyMap<String, Int>(), fronts.groupingBy { it }.eachCount().filterValues { it > 1 })
        differ("units", content.units.map { it.pics.first() })
        differ("heroes", content.heroes.map { it.pics.first() })
        differ("tiles", content.tiles.map { it.pics.first() })
        differ("towns", content.towns.map { it.pics.first() })
        differ("buildings", content.towns.flatMap { town -> town.buildings.map { it.pics.last() } })
        differ("symbols", content.symbols.map { it.pics.first() })
    }

    @Test
    fun `every rectangle lies on an existing page of a known document`() {
        assertTrue("only ${book.pictures.size} pictures", book.pictures.size > 2000)
        for ((id, area) in book.pictures) {
            val document = book.documents[area.doc]
            assertTrue("$id: page ${area.page}", area.page in 0 until document.pages)
            // The name of a picture holds the printed page number, which counts from one.
            assertEquals(id, "${document.id}/${area.page + 1}", id.split('/').take(2).joinToString("/"))
            val (left, top, right, bottom) = area.at
            assertEquals(id, 4, area.at.size)
            assertTrue("$id: ${area.at}", left in 0 until right && top in 0 until bottom && right <= PictureArea.WHOLE && bottom <= PictureArea.WHOLE)
            assertTrue("$id: scale ${area.scale}", area.scale in 1.0..10.0)
            assertTrue("$id: ${area.print}", area.print.matches(PRINT))
        }
    }

    @Test
    fun `no picture takes more memory than a phone can spare`() {
        for ((id, area) in book.pictures) {
            val (width, height) = book.documents[area.doc].size
            val pixels = (area.at[2] - area.at[0]) * width * area.scale * (area.at[3] - area.at[1]) * height * area.scale / 1e8
            assertTrue("$id has $pixels pixels", pixels < 4_000_000)
        }
    }

    @Test
    fun `the outlines have the proportions of their shapes`() {
        for ((id, area) in book.pictures) {
            val expected = when (area.shape) {
                PictureShape.TILE -> 3 * sqrt(3f) / 5
                PictureShape.CIRCLE -> 1f
                else -> continue
            }
            assertTrue("$id: ${book.ratio(id)}", abs(book.ratio(id)!! / expected - 1) < 0.08)
        }
        content.tiles.forEach { tile -> tile.pics.forEach { assertEquals(it, PictureShape.TILE, book.pictures.getValue(it).shape) } }
    }

    @Test
    fun `documents come from the publisher over https and match the list of sources`() {
        assertEquals(book.documents.size, book.documents.map { it.id }.toSet().size)
        for ((index, document) in book.documents.withIndex()) {
            val source = content.document(document.id)
            assertNotNull(document.id, source)
            assertEquals(source!!.url, document.url)
            assertEquals(source.pages, document.pages)
            assertTrue(document.url, document.url.startsWith("https://archon-studio.com/files/"))
            assertTrue(document.product, content.product(document.product) != null || document.product in listOf("intro", "box-1", "box-2"))
            assertTrue(document.sha256, document.sha256.matches(Regex("[0-9a-f]{64}")))
            assertTrue(document.id, document.bytes > 100_000 && document.cached > 0 && document.size.size == 2)
            assertEquals(document.id, document.count, book.pictures.values.count { it.doc == index })
        }
    }

    @Test
    fun `every picture of a document is asked for once and every one is used`() {
        val inDocuments = book.documents.sumOf { document -> book.of(document).values.sumOf { it.size } }
        assertEquals(book.pictures.size, inDocuments)
        val used = entries.values.flatten() + content.figures.values.flatten().map { it.pic } + content.maps.values.flatten().map { it.pic } +
            content.units.mapNotNull { it.leaflet }
        assertEquals(emptySet<String>(), book.pictures.keys - used.toSet())
        assertEquals(emptySet<String>(), used.toSet() - book.pictures.keys)
    }

    @Test
    fun `models are shown for the units that have a picture of theirs`() {
        val models = content.units.mapNotNull { it.model }.toSet()
        assertEquals(emptySet<String>(), models - book.pictures.keys)
        // The guide of the base game shows no single models. All other factions are complete.
        val without = content.units.filter { it.kind == UnitKind.FACTION && it.model == null }
        assertEquals(setOf("Castle", "Dungeon", "Necropolis"), without.map { it.faction }.toSet())
        assertEquals(49, content.units.count { it.kind == UnitKind.FACTION && it.model != null })
    }

    @Test
    fun `every Town has the seven kinds of Building tiles`() {
        for (town in content.towns) {
            assertEquals(town.faction, setOf("bronze", "silver", "gold", "citadel", "city-hall", "mage-guild", "faction"), town.buildings.map { it.kind }.toSet())
            assertEquals(town.faction, 1, town.buildings.count { it.double })
            assertEquals(town.faction, (1..7).toList(), town.buildings.map { it.slot }.sortedBy { it })
            assertEquals("${town.faction}: every tile has its own front", 14, town.buildings.flatMap { it.pics }.toSet().size)
        }
    }

    @Test
    fun `figures explain something that exists`() {
        val steps = content.setup.map { it.id }.toSet()
        for ((place, figures) in content.figures) {
            assertTrue(place, figures.isNotEmpty())
            figures.forEach { assertNotNull("$place: no Czech title for ${it.pic}", it.title.cs) }
            val name = place.substringAfter('/')
            when (place.substringBefore('/')) {
                "rules" -> assertNotNull(place, content.article(place))
                "setup" -> assertTrue(place, name in steps)
                "location" -> assertNotNull(place, content.location(name))
                "family" -> assertNotNull(place, content.storage.kind(name))
                // s0 is the booklet itself.
                "tutorial" -> assertTrue(place, name == "s0" || name.drop(1).toInt() in 1..tutorialSize(name.first()))
                "play" -> Unit
                else -> error("Unknown place '$place'")
            }
        }
    }

    @Test
    fun `every family of components has a picture for the lists`() {
        assertEquals(emptyList<String>(), content.storage.kinds.map { it.id }.filter { "family/$it" !in content.figures })
    }

    private fun tutorialSize(list: Char) = when (list) {
        's' -> content.tutorial.setup.size
        'r' -> content.tutorial.round.size
        'l' -> content.tutorial.later.size
        else -> 0
    }

    // ------------------------------------------------------------------------------------------ pictures of the community

    @Test
    fun `pictures of the community only fill the gap of the official documents and name their source`() {
        val withPack = content.units.filter { it.pack != null }
        assertEquals(book.web.keys, withPack.map { it.pack }.toSet())
        assertEquals(book.web.size, withPack.size)
        for (unit in withPack) assertTrue(unit.id, unit.kind == UnitKind.FACTION || unit.kind == UnitKind.SUMMONED)
        // Either all of them or, without the site, none.
        if (book.sites.isNotEmpty()) content.units.filter { it.hasPackSide }.forEach { assertNotNull("${it.id} has no picture of the Pack side", it.pack) }
        for ((id, picture) in book.web) {
            val site = book.sites[picture.site]
            assertEquals(id, "${site.id}/${picture.file}", id)
            assertTrue(site.files, site.files.startsWith("https://") && site.files.endsWith("/") && site.home.startsWith("https://"))
            assertTrue(picture.file, picture.file.matches(Regex("[a-z0-9_-]+\\.webp")))
            assertTrue(id, picture.bytes in 1_000..1_000_000 && picture.size.size == 2 && picture.print.matches(PRINT))
            assertNotNull(id, content.product(picture.product))
            assertNull(id, book.pictures[id])
        }
        book.sites.forEach { assertNotNull(it.note.cs) }
    }

    // ------------------------------------------------------------------------------------------ maps

    @Test
    fun `every scenario with a map in its book has a drawn one`() {
        // The Battlefield modes are played on their board, without a map.
        val (modes, scenarios) = content.scenarioHeads.partition { it.kind == "battlefield-mode" }
        assertEquals(scenarios.map { it.id }.toSet(), content.maps.keys)
        assertEquals(61, scenarios.count { it.kind == "mission-book-scenario" })
        assertEquals(7, modes.size)
        for (scenario in scenarios.mapNotNull { content.scenario(it.id) }) {
            assertTrue(scenario.id, scenario.layoutPage in content.maps.getValue(scenario.id).map { it.page })
        }
    }

    @Test
    fun `maps name existing tiles, players and pages`() {
        for ((id, maps) in content.maps) {
            val head = content.scenarioHead(id)!!
            val players = maps.flatMap { it.players }
            assertEquals("$id draws a number of players twice", players.size, players.toSet().size)
            players.forEach { assertTrue("$id: $it players", head.players.contains(it)) }
            for (map in maps) {
                assertTrue(id, map.page in 1..content.document(head.book)!!.pages)
                assertTrue(id, map.tiles.isNotEmpty())
                for (tile in map.tiles) {
                    assertTrue("$id: ${tile.at}", tile.at[0] in 0f..map.width && tile.at[1] in 0f..map.height)
                    assertTrue("$id: ${tile.back}", tile.levels in listOf("I", "II-III", "IV-V", "VI-VII") && tile.layer in listOf(null, "sea", "subterranean"))
                    assertTrue(id, tile.zone == null || tile.zone in map.zones.indices)
                    tile.ids.forEach { assertNotNull("$id: tile $it", content.tile(it)) }
                }
                for (mark in map.marks) {
                    assertEquals("$id: ${mark.kind}", if (mark.kind == MarkKind.GATE) 2 else 1, mark.at.size)
                    mark.at.forEach { (x, y) -> assertTrue("$id: $x $y", x in 0f..map.width && y in 0f..map.height) }
                }
            }
        }
    }

    @Test
    fun `no two tiles of a map lie on top of each other`() {
        for ((id, maps) in content.maps) for (map in maps) {
            map.tiles.forEachIndexed { n, tile ->
                map.tiles.drop(n + 1).forEach { other ->
                    val distance = hypot(tile.at[0] - other.at[0], tile.at[1] - other.at[1])
                    // Tiles that touch have their middles sqrt(21) field radii apart.
                    assertTrue("$id: tiles at ${tile.at} and ${other.at}", distance > 4.4f)
                }
            }
        }
    }

    // ------------------------------------------------------------------------------------------ trays

    @Test
    fun `every compartment shows its model or the card of the unit`() {
        val cavities = content.trays.flatMap { it.cavities }
        for (cavity in cavities) {
            assertTrue(cavity.code, book.pictures.keys.containsAll(cavity.pics))
            assertTrue(cavity.code, cavity.pics.isNotEmpty() || content.unit(cavity.unit.orEmpty())!!.pics.isNotEmpty())
            // No guide says which of the two Heroes of a faction stands in which place.
            if (cavity.group in content.towns.map { it.faction }) assertEquals(cavity.code, if (cavity.kind == "hero") 2 else 1, cavity.pics.size.coerceAtLeast(1))
        }
        assertEquals(setOf("Castle", "Dungeon", "Necropolis"), cavities.filter { it.pics.isEmpty() }.map { it.group }.toSet())
    }

    @Test
    fun `every compartment of a tray has its place in the picture`() {
        for (tray in content.trays) for (cavity in tray.cavities) {
            assertTrue("${tray.id} ${cavity.code}", cavity.at.isNotEmpty())
            cavity.at.forEach { (x, y) -> assertTrue("${tray.id} ${cavity.code}", x in 0..PictureArea.WHOLE && y in 0..PictureArea.WHOLE) }
        }
    }

    private companion object {
        /** Eight by eight parts of the picture, one hexadecimal digit for the brightness of each. */
        val PRINT = Regex("[0-9a-f]{64}")
    }
}
