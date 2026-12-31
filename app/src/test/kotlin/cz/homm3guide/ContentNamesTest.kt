// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide

import cz.homm3guide.content.Block
import cz.homm3guide.content.BlockKind
import cz.homm3guide.content.ContentRepository
import cz.homm3guide.content.FolderContentSource
import cz.homm3guide.content.Link
import cz.homm3guide.engine.TownAction
import cz.homm3guide.ui.drawings.DIAGRAMS
import cz.homm3guide.ui.drawings.drawingOf
import cz.homm3guide.ui.drawings.drawingRatio
import cz.homm3guide.ui.icons.GuideIcons
import cz.homm3guide.ui.nav.Navigator
import cz.homm3guide.ui.nav.Route
import cz.homm3guide.ui.play.townAction
import kotlinx.serialization.ExperimentalSerializationApi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** What the content only names - icons, drawings, screens - has to exist in the app. */
class ContentNamesTest {
    private val content = ContentRepository(FolderContentSource(File(System.getProperty("content.dir")!!)))
    private val blocks: List<Block> get() = with(content) { articles.articles.flatMap { it.blocks } + locations.flatMap { it.blocks } + setup.flatMap { it.blocks } }

    @Test
    fun `every icon exists`() {
        val named = with(content) { articles.groups.map { it.icon } + locations.map { it.icon } + symbols.map { it.icon } + blocks.mapNotNull { it.icon } }
        assertEquals(emptyList<String>(), named.filterNot(GuideIcons::has).distinct())
    }

    @Test
    fun `every drawing exists, and every diagram is used`() {
        val named = blocks.filter { it.k == BlockKind.DIAGRAM }.map { it.id!! }.distinct()
        assertEquals(emptyList<String>(), named.filter { content.drawingRatio(drawingOf(it)) == null })
        assertEquals(emptySet<String>(), DIAGRAMS.keys - named.toSet())
    }

    @Test
    fun `an action has a sign, a price and a rule behind it`() {
        val actions = blocks.filter { it.k == BlockKind.ACTION }
        assertEquals(10, actions.size)
        for (action in actions) {
            assertTrue("$action", action.icon != null && action.cost != null && action.link!!.kind == Link.ARTICLE)
            assertTrue("$action", action.pic == null || action.pic in content.pictures.pictures)
        }
        assertTrue(blocks.filter { it.k != BlockKind.ACTION }.none { it.cost != null || it.link != null || it.pic != null })
    }

    @Test
    fun `an action costs one of the three tokens of the Town or a Movement Point`() {
        val actions = content.article("rules/rounds/turn")!!.blocks.filter { it.k == BlockKind.ACTION }
        val (town, others) = actions.partition { content.kits.townAction(it) != null }
        assertEquals(TownAction.entries, town.map { content.kits.townAction(it) })
        val movement = content.kits.shared.getValue("movement").pic
        assertEquals("Movement, turning up and placing tiles, using a field again, one more Combat round", 5, others.count { it.pic == movement })
        for (faction in content.kits.factions.values) assertEquals(TownAction.entries.size, faction.getValue("used").size)
    }

    @Test
    fun `every link leads to a screen`() {
        val links: List<Link> = with(content) {
            blocks.mapNotNull { it.link } + articles.articles.flatMap { it.related } + rulings.flatMap { it.related } + locations.flatMap { it.related } +
                symbols.flatMap { it.related } + setup.flatMap { it.related } + modules.flatMap { it.related } + glossary.terms.mapNotNull { it.link }
        }
        assertEquals(emptyList<Link>(), links.filter { Navigator.route(it) == null }.distinct())
    }

    @OptIn(ExperimentalSerializationApi::class)
    @Test
    fun `the walk through all pages leaves no kind of page out`() {
        val visited = everyRoute(content).map { it::class.qualifiedName }.toSet()
        val known = Route.serializer().descriptor.getElementDescriptor(1)
        assertEquals(emptyList<String>(), (0 until known.elementsCount).map(known::getElementName).filter { it !in visited })
    }
}
