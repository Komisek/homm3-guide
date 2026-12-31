// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import cz.homm3guide.content.Lang
import cz.homm3guide.engine.Difficulty
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable

@Serializable
enum class ThemeMode { SYSTEM, LIGHT, DARK }

@Serializable
enum class TextSize(val factor: Float) { NORMAL(1f), LARGE(1.15f), LARGEST(1.3f) }

/** Which storage profile the guide uses: no places, the bundled example, or an imported file. */
@Serializable
enum class ProfileChoice { NONE, EXAMPLE, OWN }

/** The choices of the user. The language of the app is not among them, see [AppLanguage]. */
@Serializable
data class Settings(
    /** Language of the rules and other content. Null follows the language of the app. */
    val contentLanguage: Lang? = null,
    val showOtherLanguage: Boolean = true,
    /** Owned products. Empty means that nothing was chosen, so nothing is filtered. */
    val owned: Set<String> = emptySet(),
    /** Products that may be there but were never seen, see gap G-11 of the analysis. */
    val unconfirmed: Set<String> = emptySet(),
    val profile: ProfileChoice = ProfileChoice.EXAMPLE,
    /** Preselected difficulty. Null means: ask every time. */
    val difficulty: Difficulty? = null,
    val showSpoilers: Boolean = false,
    val theme: ThemeMode = ThemeMode.SYSTEM,
    val textSize: TextSize = TextSize.NORMAL,
    val keepScreenOn: Boolean = true,
    /** The card "Which boxes do you own?" was used or closed. */
    val welcomeDone: Boolean = false,
    /** Pictures are only loaded over Wi-Fi without a data limit. */
    val picturesOnlyOnWifi: Boolean = true,
    /** The download also brings the pictures of the community that the official documents lack. */
    val picturesFromWeb: Boolean = true,
)

class SettingsStore(private val store: DataStore<Preferences>) {

    val settings: Flow<Settings> = store.data.map(::read)

    suspend fun update(change: (Settings) -> Settings) {
        store.edit { write(it, change(read(it))) }
    }

    private fun read(values: Preferences): Settings {
        val defaults = Settings()
        return Settings(
            contentLanguage = values[CONTENT_LANGUAGE]?.let(Lang::of),
            showOtherLanguage = values[OTHER_LANGUAGE] ?: defaults.showOtherLanguage,
            owned = values[OWNED].orEmpty(),
            unconfirmed = values[UNCONFIRMED].orEmpty(),
            profile = values[PROFILE].entry<ProfileChoice>() ?: defaults.profile,
            difficulty = Difficulty.entries.firstOrNull { it.id == values[DIFFICULTY] },
            showSpoilers = values[SPOILERS] ?: defaults.showSpoilers,
            theme = values[THEME].entry<ThemeMode>() ?: defaults.theme,
            textSize = values[TEXT_SIZE].entry<TextSize>() ?: defaults.textSize,
            keepScreenOn = values[SCREEN_ON] ?: defaults.keepScreenOn,
            welcomeDone = values[WELCOME] ?: defaults.welcomeDone,
            picturesOnlyOnWifi = values[PICTURES_WIFI] ?: defaults.picturesOnlyOnWifi,
            picturesFromWeb = values[PICTURES_WEB] ?: defaults.picturesFromWeb,
        )
    }

    private fun write(values: MutablePreferences, settings: Settings) {
        values.put(CONTENT_LANGUAGE, settings.contentLanguage?.code)
        values[OTHER_LANGUAGE] = settings.showOtherLanguage
        values[OWNED] = settings.owned
        values[UNCONFIRMED] = settings.unconfirmed
        values[PROFILE] = settings.profile.name
        values.put(DIFFICULTY, settings.difficulty?.id)
        values[SPOILERS] = settings.showSpoilers
        values[THEME] = settings.theme.name
        values[TEXT_SIZE] = settings.textSize.name
        values[SCREEN_ON] = settings.keepScreenOn
        values[WELCOME] = settings.welcomeDone
        values[PICTURES_WIFI] = settings.picturesOnlyOnWifi
        values[PICTURES_WEB] = settings.picturesFromWeb
    }

    private fun MutablePreferences.put(key: Preferences.Key<String>, value: String?) {
        if (value == null) remove(key) else this[key] = value
    }

    /** An unknown value (from a newer version of the app) counts as "not set". */
    private inline fun <reified T : Enum<T>> String?.entry(): T? = enumValues<T>().firstOrNull { it.name == this }

    private companion object {
        val CONTENT_LANGUAGE = stringPreferencesKey("content_language")
        val OTHER_LANGUAGE = booleanPreferencesKey("show_other_language")
        val OWNED = stringSetPreferencesKey("owned_products")
        val UNCONFIRMED = stringSetPreferencesKey("unconfirmed_products")
        val PROFILE = stringPreferencesKey("storage_profile")
        val DIFFICULTY = stringPreferencesKey("default_difficulty")
        val SPOILERS = booleanPreferencesKey("show_spoilers")
        val THEME = stringPreferencesKey("theme")
        val TEXT_SIZE = stringPreferencesKey("text_size")
        val SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val WELCOME = booleanPreferencesKey("welcome_done")
        val PICTURES_WIFI = booleanPreferencesKey("pictures_only_on_wifi")
        val PICTURES_WEB = booleanPreferencesKey("pictures_from_web")
    }
}
