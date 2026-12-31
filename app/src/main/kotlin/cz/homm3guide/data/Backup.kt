// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.data

import cz.homm3guide.content.StorageProfile
import cz.homm3guide.content.UserPlace
import cz.homm3guide.engine.CampaignProgress
import cz.homm3guide.engine.CardValues
import cz.homm3guide.engine.GameSession
import cz.homm3guide.engine.RulingChoice
import kotlinx.coroutines.flow.first
import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Everything a user made, as one readable file. The user saves and opens it with the file picker of the system. */
@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class Backup(
    // Always written: without them the file could not be recognised later.
    @EncodeDefault val format: String = FORMAT,
    @EncodeDefault val version: Int = VERSION,
    val settings: Settings? = null,
    val session: GameSession? = null,
    val rulings: Map<String, RulingChoice> = emptyMap(),
    val places: List<UserPlace> = emptyList(),
    val campaigns: List<CampaignProgress> = emptyList(),
    val profile: StorageProfile? = null,
    val packValues: Map<String, CardValues> = emptyMap(),
) {
    fun toJson(): String = PRETTY.encodeToString(serializer(), this)

    companion object {
        const val FORMAT = "homm3-guide-backup"
        const val VERSION = 1

        private val PRETTY = Json {
            prettyPrint = true
            ignoreUnknownKeys = true
            encodeDefaults = false
        }

        /** Null when the text is not a backup of this app, or one from a newer format. */
        fun parse(text: String): Backup? {
            // Every field has a default, so any JSON object could be read. The marker tells our files from others.
            if (!text.contains("\"$FORMAT\"")) return null
            val backup = runCatching { PRETTY.decodeFromString(serializer(), text) }.getOrNull() ?: return null
            return backup.takeIf { it.format == FORMAT && it.version <= VERSION }
        }
    }
}

/** Storage profiles can be exchanged on their own, for example between two owners with the same boxes. */
@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class ProfileFile(@EncodeDefault val format: String = FORMAT, @EncodeDefault val version: Int = VERSION, val profile: StorageProfile) {
    fun toJson(): String = PRETTY.encodeToString(serializer(), this)

    companion object {
        const val FORMAT = "homm3-guide-storage-profile"
        const val VERSION = 1

        private val PRETTY = Json {
            prettyPrint = true
            ignoreUnknownKeys = true
        }

        /** Null when the text is no storage profile, or when a unit or family in it points to nothing. */
        fun parse(text: String): StorageProfile? {
            val file = runCatching { PRETTY.decodeFromString(serializer(), text) }.getOrNull() ?: return null
            return file.profile.takeIf { file.format == FORMAT && file.version <= VERSION && isSound(it) }
        }

        private fun isUnique(ids: List<Any>): Boolean = ids.toSet().size == ids.size

        // Gaps are not checked: one can stand for a product that is in no box at all.
        private fun isSound(profile: StorageProfile): Boolean {
            val boxes = profile.boxes.map { it.id }
            val units = profile.boxes.flatMap { box -> box.units.map { it.id } }
            return profile.boxes.isNotEmpty() && isUnique(boxes) && isUnique(units) && isUnique(profile.kinds.map { it.id }) &&
                isUnique(profile.families.map { it.family to it.box }) && isUnique(profile.packing.map { it.box }) &&
                profile.families.all { family -> profile.kind(family.family) != null && (family.box == null || family.box in boxes) && family.units.all { it in units } } &&
                profile.packing.all { order -> order.box in boxes && order.steps.all { step -> step.units.all { it in units } } }
        }
    }
}

/** Reads and writes complete backups. [allOrNothing] runs changes of the database that must not stop half-way. */
class BackupService(
    private val settings: SettingsStore,
    private val user: UserStore,
    private val sessions: SessionController,
    private val now: () -> Long,
    private val allOrNothing: suspend (suspend () -> Unit) -> Unit,
) {

    suspend fun create(): Backup = Backup(
        settings = settings.settings.first(),
        session = sessions.session.value,
        rulings = user.rulings.first(),
        places = user.places.first(),
        campaigns = user.campaigns.first().values.toList(),
        profile = user.ownProfile.first(),
        packValues = user.packValues.first(),
    )

    /** Replaces all user data with the ones of the backup. When that fails, the old data are still there. */
    suspend fun restore(backup: Backup) {
        allOrNothing {
            user.deleteEverything()
            backup.rulings.forEach { (id, choice) -> user.save(id, choice) }
            backup.places.forEach { user.save(it) }
            backup.campaigns.forEach { user.save(it) }
            backup.profile?.let { user.save(it) }
            user.savePacks(backup.packValues)
            backup.session?.let { user.save(it, now()) }
        }
        backup.settings?.let { restored -> settings.update { restored } }
        sessions.load()
    }

    suspend fun reset() {
        allOrNothing(user::deleteEverything)
        settings.update { Settings() }
        sessions.load()
    }
}
