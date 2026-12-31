// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide

import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteException
import androidx.test.core.app.ApplicationProvider
import cz.homm3guide.content.DocType
import cz.homm3guide.content.Lang
import cz.homm3guide.content.ProductFilter
import cz.homm3guide.content.UserPlace
import cz.homm3guide.data.Backup
import cz.homm3guide.data.ProfileChoice
import cz.homm3guide.data.ProfileFile
import cz.homm3guide.data.SearchDatabase
import cz.homm3guide.data.SearchResult
import cz.homm3guide.data.Settings
import cz.homm3guide.data.TextSize
import cz.homm3guide.data.ThemeMode
import cz.homm3guide.data.UserDatabase
import cz.homm3guide.engine.CampaignEntry
import cz.homm3guide.engine.CardValues
import cz.homm3guide.engine.Difficulty
import cz.homm3guide.engine.GameFactory
import cz.homm3guide.engine.GameSession
import cz.homm3guide.engine.RulingChoice
import cz.homm3guide.engine.ScenarioOutcome
import cz.homm3guide.engine.Seat
import cz.homm3guide.engine.SetupConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** Settings, the user's own data, the running game, backups and the search index, with the real databases. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class DataTest {
    private val guide: Guide = ApplicationProvider.getApplicationContext<GuideApplication>().guide

    @After
    fun close() = guide.close()

    /** Runs database work while the main thread keeps serving the parts that need it. */
    private fun <T> run(block: suspend CoroutineScope.() -> T): T = runBlocking(block = block)

    /** Lets everything that was put off to the main thread happen. */
    private fun settle(condition: () -> Boolean) {
        val end = System.nanoTime() + 10_000_000_000
        while (!condition()) {
            check(System.nanoTime() < end) { "did not happen in time" }
            shadowOf(android.os.Looper.getMainLooper()).idle()
            Thread.sleep(5)
        }
    }

    private fun game(title: String = "Test"): GameSession {
        val seats = listOf(Seat("A", "Castle", "castle/catherine-knight", 0), Seat("B", "Necropolis", null, 1))
        return GameFactory(guide.content).create("game-1", 1_000L, title, SetupConfig("mb-core/monks-retreat", seats, Difficulty.HARD, false), Lang.CS)
    }

    @Test
    fun `settings keep every value`() = run {
        val wanted = Settings(
            contentLanguage = Lang.EN, showOtherLanguage = false, owned = setOf("core", "rampart"), unconfirmed = setOf("naval-battles"),
            profile = ProfileChoice.NONE, difficulty = Difficulty.HARD, showSpoilers = true, theme = ThemeMode.DARK, textSize = TextSize.LARGEST,
            keepScreenOn = false, welcomeDone = true,
        )
        guide.settings.update { wanted }
        assertEquals(wanted, guide.settings.settings.first())
        guide.settings.update { it.copy(contentLanguage = null, difficulty = null) }
        assertEquals(wanted.copy(contentLanguage = null, difficulty = null), guide.settings.settings.first())
    }

    @Test
    fun `rulings, places and campaign results are kept and can be taken back`() = run {
        guide.user.save("R-03", RulingChoice(option = "faq-literal"))
        guide.user.save("R-25", RulingChoice(text = "  our way  "))
        assertEquals(mapOf("R-03" to RulingChoice("faq-literal"), "R-25" to RulingChoice(text = "our way")), guide.user.rulings.first())
        guide.user.save("R-03", RulingChoice())
        assertEquals(setOf("R-25"), guide.user.rulings.first().keys)

        guide.user.save(UserPlace("family", " Box 2 ", " top left "))
        guide.user.save(UserPlace("family", "Box 1", "bag"))
        assertEquals(listOf(UserPlace("family", "Box 1", "bag")), guide.user.places.first())
        guide.user.deletePlace("family")
        assertTrue(guide.user.places.first().isEmpty())

        guide.user.save("campaign", "one", CampaignEntry(ScenarioOutcome.WON, Difficulty.EASY, notes = "3 cards"))
        guide.user.save("campaign", "two", CampaignEntry(ScenarioOutcome.LOST))
        assertEquals(1, guide.user.campaigns.first().getValue("campaign").wonCount(listOf("one", "two")))
        guide.user.save("campaign", "one", null)
        assertEquals(setOf("two"), guide.user.campaigns.first().getValue("campaign").entries.keys)
    }

    @Test
    fun `Pack sides are kept by unit until they are emptied`() = run {
        guide.user.savePack("a", PACK)
        guide.user.savePack("b", CardValues(attack = 1))
        assertEquals(mapOf("a" to PACK, "b" to CardValues(attack = 1)), guide.user.packValues.first())
        guide.user.savePack("b", CardValues())
        assertEquals(setOf("a"), guide.user.packValues.first().keys)
        guide.user.savePack("a", CardValues())
        assertTrue(guide.user.packValues.first().isEmpty())
    }

    @Test
    fun `the running game is saved after every change`() {
        run { guide.sessions.load() }
        assertNull(guide.sessions.session.value)
        val game = game()
        guide.sessions.start(game)
        guide.sessions.change { it.copy(round = 2) }
        guide.sessions.change { it }
        guide.sessions.change { it.copy(round = 3) }
        settle { run { guide.user.session.first() }?.round == 3 }

        assertTrue(guide.sessions.canUndo.value)
        guide.sessions.undo()
        assertEquals(2, guide.sessions.session.value?.round)
        guide.sessions.undo()
        assertEquals(game, guide.sessions.session.value)
        assertFalse(guide.sessions.canUndo.value)
        guide.sessions.undo()
        settle { run { guide.user.session.first() } == game }

        // A new start of the app finds the game again.
        run { guide.sessions.load() }
        assertEquals(game, guide.sessions.session.value)
        guide.sessions.end()
        settle { run { guide.user.session.first() } == null }
    }

    @Test
    fun `a backup brings everything back`() {
        run {
            guide.settings.update { it.copy(owned = setOf("core"), difficulty = Difficulty.EASY) }
            guide.user.save("R-03", RulingChoice(option = "faq-literal"))
            guide.user.save(UserPlace("family", "Box 1", "bag"))
            guide.user.save("campaign", "one", CampaignEntry(ScenarioOutcome.WON))
            guide.user.save(guide.content.storage)
            guide.user.savePack("castle/griffins", PACK)
        }
        guide.sessions.start(game("Friday"))
        settle { run { guide.user.session.first() } != null }

        val file = run { guide.backup.create() }.toJson()
        run { guide.backup.reset() }
        assertEquals(Settings(), run { guide.settings.settings.first() })
        assertNull(guide.sessions.session.value)
        assertTrue(run { guide.user.rulings.first().isEmpty() && guide.user.places.first().isEmpty() && guide.user.campaigns.first().isEmpty() })
        assertNull(run { guide.user.ownProfile.first() })
        assertTrue(run { guide.user.packValues.first() }.isEmpty())

        val backup = Backup.parse(file)
        assertNotNull(file.take(300), backup)
        run { guide.backup.restore(backup!!) }
        assertEquals("Friday", guide.sessions.session.value?.title)
        assertEquals(setOf("core"), run { guide.settings.settings.first() }.owned)
        assertEquals("faq-literal", run { guide.user.rulings.first() }.getValue("R-03").option)
        assertEquals(1, run { guide.user.places.first() }.size)
        assertEquals(1, run { guide.user.campaigns.first() }.size)
        assertEquals(guide.content.storage, run { guide.user.ownProfile.first() })
        assertEquals(mapOf("castle/griffins" to PACK), run { guide.user.packValues.first() })
    }

    @Test
    fun `the backup of the device finds everything in one file`() {
        run { guide.sessions.load() }
        guide.sessions.start(game("Friday"))
        settle { run { guide.user.session.first() } != null }
        // The rules in res/xml name only this file.
        val file = ApplicationProvider.getApplicationContext<GuideApplication>().getDatabasePath(UserDatabase.FILE)
        val copy = file.copyTo(file.resolveSibling("restored.db"), overwrite = true)
        val titles = SQLiteDatabase.openDatabase(copy.path, null, SQLiteDatabase.OPEN_READONLY).use { database ->
            database.rawQuery("SELECT json FROM session", null).use { if (it.moveToFirst()) it.getString(0) else "" }
        }
        assertTrue(titles, titles.contains("Friday"))
    }

    @Test
    fun `other files are not taken for a backup or a profile`() {
        for (text in listOf("", "hello", "{}", "[]", """{"format":"something else","version":1}""", """{"format":"homm3-guide-backup","version":99}""")) {
            assertNull(text, Backup.parse(text))
            assertNull(text, ProfileFile.parse(text))
        }
        val profile = guide.content.storage
        val file = ProfileFile(profile = profile).toJson()
        assertEquals(profile, ProfileFile.parse(file))
        // A family in a unit that does not exist.
        val family = profile.families.first { it.units.isNotEmpty() }
        val broken = profile.copy(families = profile.families.map { if (it === family) it.copy(units = listOf("nowhere")) else it })
        assertNull(ProfileFile.parse(ProfileFile(profile = broken).toJson()))
    }

    private fun search(text: String, owned: Set<String> = emptySet(), onlyOwned: Boolean = false): SearchResult =
        run { guide.search.find(text, Lang.CS, guide.content.storage, ProductFilter(owned), onlyOwned) }

    @Test
    fun `the search works in both languages and without diacritics`() {
        for (query in listOf("odvetný útok", "ODVETNY UTOK", "retaliation")) {
            val hits = search(query).hits
            assertTrue(query, hits.take(3).any { it.type == DocType.ARTICLE && it.ref == "rules/combat/retaliation" })
        }
        assertEquals(DocType.TILE, search("F16").hits.first().type)
        assertTrue(search("r-03").hits.first().let { it.type == DocType.RULING && it.ref == "R-03" })
        assertTrue(search("xyzzy").hits.isEmpty())
        assertTrue(search("  ").hits.isEmpty())
        // Signs of the query language of the database must not break it.
        for (query in listOf("\"", "a*b", "NEAR", "-", "(", "R-03 OR \"x")) search(query)
    }

    @Test
    fun `when no entry has all the words the best partial ones are shown`() {
        val result = search("morálka xyzzy")
        assertTrue(result.partial)
        assertTrue(result.hits.isNotEmpty())
        assertFalse(search("morálka").partial)
    }

    @Test
    fun `entries of missing products are marked or left out`() {
        val all = search("Cove", owned = setOf("core"))
        assertTrue(all.hits.any { !it.owned })
        val owned = search("Cove", owned = setOf("core"), onlyOwned = true)
        assertTrue(owned.hits.all { it.owned })
        assertTrue(owned.hits.size < all.hits.size)
        assertEquals(all.hits.size, all.counts.values.sum())
    }

    @Test
    fun `the search knows where things lie in the boxes`() {
        assertTrue(search("kostky").hits.any { it.type == DocType.STORAGE })
    }

    @Test
    fun `a full storage is told, and the game goes on`() {
        run { guide.sessions.load() }
        var told = 0
        guide.scope.launch { guide.notSaved.collect { told++ } }
        guide.fillUp("userDatabase")
        guide.sessions.start(game("A long evening ".repeat(500)))
        settle { told == 1 }
        guide.sessions.change { it.copy(round = 2) }
        settle { told == 2 }
        assertEquals(2, guide.sessions.session.value?.round)
    }

    @Test
    fun `a backup that does not fit leaves the old data alone`() {
        run {
            guide.sessions.load()
            guide.user.save("R-03", RulingChoice(option = "faq-literal"))
        }
        guide.sessions.start(game("Friday"))
        settle { run { guide.user.session.first() } != null }
        guide.fillUp("userDatabase")
        val large = Backup(session = game("A long evening ".repeat(500)), settings = Settings(owned = setOf("core")))
        assertThrows(SQLiteException::class.java) { run { guide.backup.restore(large) } }
        assertEquals("Friday", run { guide.user.session.first() }?.title)
        assertEquals("Friday", guide.sessions.session.value?.title)
        assertEquals("faq-literal", run { guide.user.rulings.first() }.getValue("R-03").option)
        assertEquals(emptySet<String>(), run { guide.settings.settings.first() }.owned)
    }

    @Test
    fun `a full storage stops the search, but not the app`() {
        guide.fillUp("searchDatabase")
        assertTrue(search("morálka").failed)
    }

    @Test
    fun `closing in the middle of the work is quiet`() {
        val file = ApplicationProvider.getApplicationContext<GuideApplication>().getDatabasePath(SearchDatabase.FILE + "-wal")
        guide.start()
        settle { file.length() > 200_000 }
        guide.close()
        Thread.sleep(500)
        // Fails when something went wrong in the background.
        runTest { }
    }

    private companion object {
        val PACK = CardValues(attack = 4, defense = 1, hp = 5, initiative = 9)
    }
}
