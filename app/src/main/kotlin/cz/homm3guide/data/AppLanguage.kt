// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.data

import android.app.Activity
import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import androidx.core.content.edit
import java.util.Locale

/**
 * The language of the app itself. Android 13 and newer keep it in the system settings ("App languages"), so the app and the
 * system always agree. Older versions know no language per app; there the app remembers the choice and applies it to the
 * activity before any screen is drawn. That has to happen without waiting, hence no DataStore.
 */
object AppLanguage {
    private const val FILE = "language"
    private const val KEY = "app"

    /** The chosen language, or null to follow the system. */
    fun current(context: Context): String? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return stored(context)
        val locales = context.getSystemService(LocaleManager::class.java).applicationLocales
        return if (locales.isEmpty) null else locales[0].language
    }

    /** Changes the language. The activity is made again and shows the same screen in the new language. */
    fun change(activity: Activity, language: String?) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            activity.getSystemService(LocaleManager::class.java).applicationLocales =
                if (language == null) LocaleList.getEmptyLocaleList() else LocaleList.forLanguageTags(language)
        } else {
            // Written at once: the activity reads it again while it is made anew.
            activity.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit(commit = true) { putString(KEY, language) }
            activity.recreate()
        }
    }

    /** For Activity.attachBaseContext: the context with the chosen language, on Android 12 and older. */
    fun applyTo(base: Context): Context {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) return base
        val language = stored(base) ?: return base
        val change = Configuration().apply {
            fontScale = 0f // 0 means "not set", so the text size of the system stays
            setLocale(Locale.forLanguageTag(language))
        }
        return base.createConfigurationContext(change)
    }

    private fun stored(context: Context): String? = context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getString(KEY, null)
}
