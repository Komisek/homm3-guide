// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide

import android.content.Context
import android.database.sqlite.SQLiteException
import android.net.ConnectivityManager
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.withTransaction
import cz.homm3guide.content.ContentRepository
import cz.homm3guide.content.PartFinder
import cz.homm3guide.content.PictureBook
import cz.homm3guide.data.AssetContentSource
import cz.homm3guide.data.BackupService
import cz.homm3guide.data.LegalTexts
import cz.homm3guide.data.SearchDatabase
import cz.homm3guide.data.SearchIndex
import cz.homm3guide.data.SessionController
import cz.homm3guide.data.SettingsStore
import cz.homm3guide.data.UserData
import cz.homm3guide.data.UserDatabase
import cz.homm3guide.data.UserStore
import cz.homm3guide.pictures.AndroidNetworks
import cz.homm3guide.pictures.Fetcher
import cz.homm3guide.pictures.JobKeeper
import cz.homm3guide.pictures.Networks
import cz.homm3guide.pictures.PictureTools
import cz.homm3guide.pictures.Pictures
import java.io.File
import java.io.IOException
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** The parts of the app that live as long as the process. The tests give it a network and documents of their own. */
class Guide(context: Context, networks: Networks? = null, tools: PictureTools? = null, book: ((PictureBook) -> PictureBook) = { it }) {
    private val app = context.applicationContext

    private val storageTrouble = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    /** Speaks up when something could not be saved, usually because the storage of the device is full. */
    val notSaved: SharedFlow<Unit> = storageTrouble.asSharedFlow()

    /** Reading works even when saving does not, so trouble with the storage must not end the app. Any other error is a mistake in the code. */
    private val onError = CoroutineExceptionHandler { _, error -> if (error is SQLiteException || error is IOException) storageTrouble.tryEmit(Unit) else throw error }

    /** For work that must not stop when a screen closes, such as saving. */
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate + onError)

    val content = ContentRepository(AssetContentSource(app.assets))
    val settings = SettingsStore(
        PreferenceDataStoreFactory.create(
            // Whoever loses the settings starts with the usual ones instead of a screen that never ends loading.
            corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
            scope = CoroutineScope(scope.coroutineContext + Dispatchers.IO),
        ) { app.preferencesDataStoreFile("settings") },
    )

    private val userDatabase = Room.databaseBuilder(app, UserDatabase::class.java, UserDatabase.FILE)
        // Without a second file for the latest changes, so that the backup of the device always gets everything.
        .setJournalMode(RoomDatabase.JournalMode.TRUNCATE)
        .build()
    private val searchDatabase = Room.databaseBuilder(app, SearchDatabase::class.java, SearchDatabase.FILE)
        // The index is only a copy of the content: when its form changes, it is simply made again.
        .fallbackToDestructiveMigration()
        .build()

    val user = UserStore(userDatabase.dao())
    val sessions = SessionController(user, scope, System::currentTimeMillis)
    val search = SearchIndex(content, searchDatabase.dao())
    val parts = PartFinder(content)
    val legal = LegalTexts(app.assets)

    /** The choices of the user; null until they are read for the first time. */
    val data: StateFlow<UserData?> = UserData.of(settings, user).stateIn(scope, SharingStarted.Eagerly, null)

    /** The pictures of the game. They lie in a folder that Android never puts into a backup. */
    val pictures = Pictures(
        folder = File(app.noBackupFilesDir, "pictures"),
        book = { book(content.pictures) },
        version = { content.manifest.version },
        onlyFree = settings.settings.map { it.picturesOnlyOnWifi },
        networks = networks ?: AndroidNetworks(app.getSystemService(ConnectivityManager::class.java)),
        keeper = JobKeeper(app),
        tools = tools ?: PictureTools(fetcher = { Fetcher("HoMM3Guide/${BuildConfig.VERSION_NAME} (Android)") }),
        scope = scope,
    )
    val backup = BackupService(settings, user, sessions, System::currentTimeMillis) { change -> userDatabase.withTransaction(change) }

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
                launch { pictures.prepare() }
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
                { listOf(products, sources, scenarioHeads, tiles, trays, setup, modules, phrases, tables, engine) }, { listOf(pictures, figures, maps, kits) },
            ).map { load -> async(Dispatchers.Default) { load() } }.forEach { it.await() }
        }
    }

    /** Runs a change of the user's data. */
    fun launch(block: suspend Guide.() -> Unit) {
        scope.launch { block() }
    }

    /** Like [launch], but waits for the end. False when the change could not be saved, which [notSaved] has already told. */
    suspend fun succeeds(block: suspend Guide.() -> Unit): Boolean {
        val change = scope.launch { block() }
        change.join()
        return !change.isCancelled
    }

    suspend fun <T> inBackground(block: () -> T): T = withContext(Dispatchers.Default) { block() }

    fun close() {
        scope.cancel()
        userDatabase.close()
        searchDatabase.close()
    }
}
