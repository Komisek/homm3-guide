// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.data

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Fts4
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Transaction

/** A search entry as it is shown. [id] is also the row id of its [IndexRow]. */
@Entity(tableName = "entry")
data class EntryRow(
    @PrimaryKey val id: Int,
    val type: String,
    val ref: String,
    val titleEn: String,
    val titleCs: String?,
    val subtitleEn: String?,
    val subtitleCs: String?,
    val bodyEn: String,
    val bodyCs: String?,
    /** Product ids, separated by spaces. Empty means "always". */
    val products: String,
)

/** The folded words of an entry (lower case, no diacritics), see TextNormalizer. */
@Fts4
@Entity(tableName = "words")
data class IndexRow(
    @PrimaryKey @ColumnInfo(name = "rowid") val id: Int,
    val titleEn: String,
    val titleCs: String,
    val keywords: String,
    val headings: String,
    val body: String,
)

/** The version of the content that the index was built from. */
@Entity(tableName = "built")
data class BuiltRow(@PrimaryKey val id: Int, val version: String)

/** An entry together with the folded columns that the ranking needs. */
data class Hit(
    val id: Int,
    val type: String,
    val ref: String,
    val titleEn: String,
    val titleCs: String?,
    val subtitleEn: String?,
    val subtitleCs: String?,
    val bodyEn: String,
    val bodyCs: String?,
    val products: String,
    val foldedEn: String,
    val foldedCs: String,
    val keywords: String,
    val headings: String,
)

@Dao
interface SearchDao {
    @Query(
        "SELECT entry.*, words.titleEn AS foldedEn, words.titleCs AS foldedCs, words.keywords, words.headings " +
            "FROM words JOIN entry ON entry.id = words.rowid WHERE words MATCH :query",
    )
    suspend fun find(query: String): List<Hit>

    @Query("SELECT version FROM built LIMIT 1")
    suspend fun version(): String?

    @Query("SELECT COUNT(*) FROM words")
    suspend fun size(): Int

    @Insert
    suspend fun insertEntries(rows: List<EntryRow>)

    @Insert
    suspend fun insertWords(rows: List<IndexRow>)

    @Insert
    suspend fun insertVersion(row: BuiltRow)

    @Query("DELETE FROM entry")
    suspend fun deleteEntries()

    @Query("DELETE FROM words")
    suspend fun deleteWords()

    @Query("DELETE FROM built")
    suspend fun deleteVersion()

    /** All or nothing: a killed app never leaves half an index behind. */
    @Transaction
    suspend fun replace(entries: List<EntryRow>, words: List<IndexRow>, version: String) {
        deleteVersion()
        deleteWords()
        deleteEntries()
        insertEntries(entries)
        insertWords(words)
        insertVersion(BuiltRow(1, version))
    }
}

@Database(entities = [EntryRow::class, IndexRow::class, BuiltRow::class], version = 1)
abstract class SearchDatabase : RoomDatabase() {
    abstract fun dao(): SearchDao

    companion object {
        /** Not part of the backup: the index can always be made again from the content. */
        const val FILE = "guide-search.db"
    }
}
