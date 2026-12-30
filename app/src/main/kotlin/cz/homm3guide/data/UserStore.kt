// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.data

import cz.homm3guide.content.StorageProfile
import cz.homm3guide.content.UserPlace
import cz.homm3guide.engine.CampaignEntry
import cz.homm3guide.engine.CampaignProgress
import cz.homm3guide.engine.CardValues
import cz.homm3guide.engine.GameSession
import cz.homm3guide.engine.RulingChoice
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.SerializationException
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json

/** Typed access to the user's own data. */
class UserStore(private val dao: UserDao) {

    /** The running game, or null. A game that can no longer be read counts as none. */
    val session: Flow<GameSession?> = dao.session().map { row -> row?.json?.let { decode<GameSession>(it) } }

    val rulings: Flow<Map<String, RulingChoice>> = dao.rulings().map { rows -> rows.associate { it.id to RulingChoice(it.option, it.text) } }

    val places: Flow<List<UserPlace>> = dao.places().map { rows -> rows.map { UserPlace(it.family, it.box, it.place) } }

    val campaigns: Flow<Map<String, CampaignProgress>> = dao.campaigns().map { rows ->
        rows.mapNotNull { decode<CampaignProgress>(it.json) }.associateBy { it.campaignId }
    }

    /** The storage profile that the user imported. */
    val ownProfile: Flow<StorageProfile?> = dao.document(OWN_PROFILE).map { row -> row?.json?.let { decode<StorageProfile>(it) } }

    /** Pack sides that the user copied from their own cards, by unit. */
    val packValues: Flow<Map<String, CardValues>> = dao.document(PACK_VALUES).map { row -> row?.json?.let { decode<Map<String, CardValues>>(it) }.orEmpty() }

    private val packLock = Mutex()

    suspend fun save(session: GameSession, now: Long) =
        dao.replaceSession(SessionRow(session.id, now, JSON.encodeToString(GameSession.serializer(), session)))

    suspend fun deleteSession() = dao.deleteSessions()

    suspend fun save(ruling: String, choice: RulingChoice) =
        if (choice.isEmpty) dao.deleteRuling(ruling) else dao.save(RulingRow(ruling, choice.option, choice.text?.trim()?.ifEmpty { null }))

    suspend fun resetRulings() = dao.deleteRulings()

    suspend fun save(place: UserPlace) = dao.save(PlaceRow(place.family, place.box.trim(), place.place.trim()))

    suspend fun deletePlace(family: String) = dao.deletePlace(family)

    /** Null removes the result of the scenario. */
    suspend fun save(campaign: String, scenario: String, entry: CampaignEntry?) {
        save((campaigns.first()[campaign] ?: CampaignProgress(campaign)).with(scenario, entry))
    }

    suspend fun save(progress: CampaignProgress) = dao.save(CampaignRow(progress.campaignId, JSON.encodeToString(CampaignProgress.serializer(), progress)))

    suspend fun save(profile: StorageProfile?) =
        if (profile == null) dao.deleteDocument(OWN_PROFILE) else dao.save(DocumentRow(OWN_PROFILE, JSON.encodeToString(StorageProfile.serializer(), profile)))

    /** Values without a single number forget the unit again. */
    suspend fun savePack(unit: String, values: CardValues) = packLock.withLock {
        val before = packValues.first()
        savePacks(if (values == CardValues()) before - unit else before + (unit to values))
    }

    suspend fun savePacks(values: Map<String, CardValues>) =
        if (values.isEmpty()) dao.deleteDocument(PACK_VALUES) else dao.save(DocumentRow(PACK_VALUES, JSON.encodeToString(PACK_SERIALIZER, values)))

    suspend fun deleteEverything() {
        dao.deleteSessions()
        dao.deleteRulings()
        dao.deletePlaces()
        dao.deleteCampaigns()
        dao.deleteDocument(OWN_PROFILE)
        dao.deleteDocument(PACK_VALUES)
    }

    private inline fun <reified T> decode(json: String): T? = try {
        JSON.decodeFromString<T>(json)
    } catch (_: SerializationException) {
        null
    } catch (_: IllegalArgumentException) {
        null
    }

    companion object {
        private const val OWN_PROFILE = "storage-profile"
        private const val PACK_VALUES = "pack-values"

        private val PACK_SERIALIZER = MapSerializer(String.serializer(), CardValues.serializer())

        val JSON = Json {
            ignoreUnknownKeys = true
            encodeDefaults = false
        }
    }
}
