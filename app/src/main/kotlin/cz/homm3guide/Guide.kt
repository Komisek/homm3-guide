// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room.Room
import cz.homm3guide.content.ContentRepository
import cz.homm3guide.content.PartFinder
import cz.homm3guide.data.AssetContentSource
import cz.homm3guide.data.BackupService
import cz.homm3guide.data.SearchDatabase
import cz.homm3guide.data.SearchIndex
import cz.homm3guide.data.SessionController
import cz.homm3guide.data.SettingsStore
import cz.homm3guide.data.UserData
import cz.homm3guide.data.UserDatabase
import cz.homm3guide.data.UserStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** The parts of the app that live as long as the process. */
class Guide(context: Context) {
    private val app = context.applicationContext

    /** For work that must not stop when a screen closes, such as saving. */
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    val content = ContentRepository(AssetContentSource(app.assets))
    val settings = SettingsStore(PreferenceDataStoreFactory.create { app.preferencesDataStoreFile("settings") })

    private val userDatabase = Room.databaseBuilder(app, UserDatabase::class.java, UserDatabase.FILE).build()
    private val searchDatabase = Room.databaseBuilder(app, SearchDatabase::class.java, SearchDatabase.FILE)
        // The index is only a copy of the content: when its form changes, it is simply made again.
        .fallbackToDestructiveMigration()
        .build()

    val user = UserStore(userDatabase.dao())
    val sessions = SessionController(user, scope, System::currentTimeMillis)
    val search = SearchIndex(content, searchDatabase.dao())
    val parts = PartFinder(content)

    /** The choices of the user; null until they are read for the first time. */
    val data: StateFlow<UserData?> = UserData.of(settings, user).stateIn(scope, SharingStarted.Eagerly, null)
    val backup = BackupService(settings, user, sessions, System::currentTimeMillis)

    private val loaded = MutableStateFlow(false)
    private var starting: Job? = null

    /** True when the screens can be shown. */
    val isReady: StateFlow<Boolean> = loaded.asStateFlow()

    /** Loads what the first screens need. The search index is built after that, without anybody waiting for it. */
    fun start() {
        if (starting != null) return
        starting = scope.launch {
            coroutineScope {
                launch(Dispatchers.Default) { preload() }
                sessions.load()
            }
            loaded.value = true
            search.prepare()
        }
    }

    /** Parses the content files away from the main thread, so that no screen has to wait for them. */
    private suspend fun preload() = coroutineScope {
        with(content) {
            listOf<() -> Any?>(
                { articles }, { rulings }, { faq }, { glossary }, { units }, { heroes }, { towns }, { locations }, { symbols }, { storage },
                { listOf(products, sources, scenarioHeads, tiles, trays, setup, modules, phrases, tables, engine) },
            ).map { load -> async(Dispatchers.Default) { load() } }.forEach { it.await() }
        }
    }

    /** Runs a change of the user's data. */
    fun launch(block: suspend Guide.() -> Unit) {
        scope.launch { block() }
    }

    suspend fun <T> inBackground(block: () -> T): T = withContext(Dispatchers.Default) { block() }

    fun close() {
        userDatabase.close()
        searchDatabase.close()
    }
}
