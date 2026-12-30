// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

// Everything the user makes: the running game, table rulings, recorded places, campaign results, an own profile.
// Larger values are stored as JSON, because the app always reads and writes them as a whole.

@Entity(tableName = "session")
data class SessionRow(@PrimaryKey val id: String, val updatedAt: Long, val json: String)

@Entity(tableName = "ruling")
data class RulingRow(@PrimaryKey val id: String, val option: String?, val text: String?)

@Entity(tableName = "place")
data class PlaceRow(@PrimaryKey val family: String, val box: String, val place: String)

@Entity(tableName = "campaign")
data class CampaignRow(@PrimaryKey val id: String, val json: String)

/** Single documents, for example the imported storage profile. */
@Entity(tableName = "document")
data class DocumentRow(@PrimaryKey val id: String, val json: String)

@Dao
interface UserDao {
    @Query("SELECT * FROM session ORDER BY updatedAt DESC LIMIT 1")
    fun session(): Flow<SessionRow?>

    @Upsert
    suspend fun save(row: SessionRow)

    @Query("DELETE FROM session WHERE id != :id")
    suspend fun deleteOtherSessions(id: String)

    /** There is only one running game: saving a new one replaces the old one. */
    @Transaction
    suspend fun replaceSession(row: SessionRow) {
        deleteOtherSessions(row.id)
        save(row)
    }

    @Query("DELETE FROM session")
    suspend fun deleteSessions()

    @Query("SELECT * FROM ruling")
    fun rulings(): Flow<List<RulingRow>>

    @Upsert
    suspend fun save(row: RulingRow)

    @Query("DELETE FROM ruling WHERE id = :id")
    suspend fun deleteRuling(id: String)

    @Query("DELETE FROM ruling")
    suspend fun deleteRulings()

    @Query("SELECT * FROM place ORDER BY family")
    fun places(): Flow<List<PlaceRow>>

    @Upsert
    suspend fun save(row: PlaceRow)

    @Query("DELETE FROM place WHERE family = :family")
    suspend fun deletePlace(family: String)

    @Query("DELETE FROM place")
    suspend fun deletePlaces()

    @Query("SELECT * FROM campaign")
    fun campaigns(): Flow<List<CampaignRow>>

    @Upsert
    suspend fun save(row: CampaignRow)

    @Query("DELETE FROM campaign")
    suspend fun deleteCampaigns()

    @Query("SELECT * FROM document WHERE id = :id")
    fun document(id: String): Flow<DocumentRow?>

    @Upsert
    suspend fun save(row: DocumentRow)

    @Query("DELETE FROM document WHERE id = :id")
    suspend fun deleteDocument(id: String)
}

@Database(
    entities = [SessionRow::class, RulingRow::class, PlaceRow::class, CampaignRow::class, DocumentRow::class],
    version = 1,
)
abstract class UserDatabase : RoomDatabase() {
    abstract fun dao(): UserDao

    companion object {
        /** The backup rules in res/xml name this file. */
        const val FILE = "guide-user.db"
    }
}
