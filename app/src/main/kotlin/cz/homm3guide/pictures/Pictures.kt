// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.pictures

import android.util.Log
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import cz.homm3guide.content.PictureBook
import cz.homm3guide.content.PicturePack
import java.io.File
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.plus
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Keeps the process of the app alive while a download runs, and starts it again when the system has ended it. */
interface Keeper {
    /** With [onlyFree] the system waits for a network without a data limit. */
    fun keep(onlyFree: Boolean)
    fun release()
}

/**
 * The pictures of the game: which ones are on this device, and the download that brings the others. It works without the pictures
 * too; every screen has something of our own to show in their place.
 *
 * Nothing goes over the network unless the user has asked for it with [download].
 */
class Pictures(
    private val folder: File,
    book: () -> PictureBook,
    /** The content that the crop map belongs to. */
    private val version: () -> String,
    /** Whether only a network without a data limit may be used. */
    private val onlyFree: Flow<Boolean>,
    private val networks: Networks,
    private val keeper: Keeper,
    private val tools: PictureTools,
    private val scope: CoroutineScope,
) {
    val book: PictureBook by lazy(book)
    private val store by lazy { PictureStore(File(folder, "shown"), this.book) }
    private val orderFile = PictureOrderFile(File(folder, "order.json"))
    private val loading = File(folder, "loading")

    private val shown = MutableStateFlow(emptySet<String>())
    private val state = MutableStateFlow(PictureStatus())

    /** The ids of all pictures that can be shown now. */
    val available: StateFlow<Set<String>> = shown.asStateFlow()
    val status: StateFlow<PictureStatus> = state.asStateFlow()

    /** One change of the order after the other. */
    private val lock = Mutex()
    private var prepared = false
    private var work: Job? = null

    /** Looks what is on the device and goes on with a download that was interrupted. */
    suspend fun prepare() = lock.withLock {
        if (prepared) return
        withContext(Dispatchers.IO) {
            store.refresh()
            val saved = orderFile.read()
            // Another crop map may find again what the old one had to leave out.
            val order = if (saved.version == version()) saved else saved.copy(version = version(), refused = emptySet(), problems = emptyMap())
            state.value = PictureStatus(order)
            shown.value = store.available.value
        }
        prepared = true
        scope.launch { store.available.collect { shown.value = it } }
        if (state.value.order.isActive) begin()
    }

    // ------------------------------------------------------------------------------------------ what is there

    /** Pictures of a pack that are not on the device, without the ones that cannot be had any more. */
    fun missing(pack: PicturePack, withWeb: Boolean, available: Set<String>, order: PictureOrder): Missing {
        var count = 0
        var bytes = 0L
        for (document in pack.documents) {
            val missing = idsByDocument.getValue(document.id).count { isMissing(it, available, order) }
            if (missing > 0) bytes += document.bytes
            count += missing
        }
        if (withWeb) {
            for ((id, picture) in pack.web) {
                if (!isMissing(id, available, order)) continue
                count++
                bytes += picture.bytes
            }
        }
        return Missing(count, bytes)
    }

    private fun isMissing(id: String, available: Set<String>, order: PictureOrder) = id !in available && id !in order.refused

    /** [bytes] is what has to be loaded, not what stays on the device. */
    data class Missing(val count: Int, val bytes: Long)

    private val idsByDocument: Map<String, List<String>> by lazy {
        this.book.documents.associate { document -> document.id to this.book.of(document).values.flatten().map { it.first } }
    }

    private fun ids(pack: PicturePack): List<String> = pack.documents.flatMap { idsByDocument.getValue(it.id) } + pack.web.keys

    private fun ids(packs: Set<String>): Set<String> = book.packs.filter { it.id in packs }.flatMap(::ids).toSet()

    /** How many pictures a pack has. */
    fun count(pack: PicturePack, withWeb: Boolean): Int = pack.documents.sumOf { idsByDocument.getValue(it.id).size } + if (withWeb) pack.web.size else 0

    /** How many pictures of a pack are on the device. */
    fun present(pack: PicturePack, available: Set<String>): Int = ids(pack).count { it in available }

    /** What the pictures and unfinished downloads take on the device, in bytes. */
    suspend fun size(): Long = withContext(Dispatchers.IO) { store.size() + loading.walkTopDown().filter { it.isFile }.sumOf { it.length() } }

    // ------------------------------------------------------------------------------------------ orders

    /** Loads everything that is missing of these packs. [again] loads what is there as well. */
    fun download(packs: Set<String>, withWeb: Boolean, again: Boolean = false) = change {
        stopWork()
        val old = if (again) ids(packs) else emptySet()
        save { it.copy(packs = it.packs + packs, running = it.running + packs, withWeb = withWeb, wasAsked = true, problems = emptyMap(), refused = it.refused - old) }
        if (again) remove(old)
        begin()
    }

    /** Stops the download. What is already there stays, and also the part of a document that is loaded so far. */
    fun stop() = change {
        stopWork()
        save { it.copy(running = emptySet()) }
    }

    /** Removes the pictures of these packs from the device. */
    fun delete(packs: Set<String>) = change {
        stopWork()
        val old = ids(packs)
        save { it.copy(packs = it.packs - packs, running = emptySet(), problems = emptyMap(), refused = it.refused - old) }
        remove(old)
    }

    /** The user has read the card about the pictures. It does not come again, and neither do the problems of the last download. */
    fun dismiss() = change { save { it.copy(wasAsked = true, problems = emptyMap()) } }

    /** The returned job ends when the order is taken, not when it is done. */
    private fun change(block: suspend () -> Unit): Job = scope.launch {
        prepare()
        lock.withLock { block() }
    }

    private suspend fun save(next: (PictureOrder) -> PictureOrder) = withContext(Dispatchers.IO) {
        state.update { it.copy(order = next(it.order)) }
        orderFile.write(state.value.order)
    }

    private suspend fun remove(ids: Set<String>) {
        withContext(Dispatchers.IO) {
            store.delete(ids)
            loading.deleteRecursively()
        }
        memory.evictAll()
    }

    private suspend fun stopWork() {
        work?.cancelAndJoin()
        work = null
        keeper.release()
        state.update { it.copy(step = null) }
    }

    /** Loads the packs of the running order. */
    private fun begin() {
        state.update { it.copy(step = PictureStep.Waiting(), fraction = 0f) }
        work = scope.launch(Dispatchers.IO) {
            val order = state.value.order
            val outcome = try {
                bring(order)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                // For example some devices refuse to tell about their network. This must not end the app: the order would do the same at every start.
                Log.w(PictureLoader.TAG, "The download failed", error)
                PictureLoader.Outcome(unfinished(order).associateWith { PictureProblem.UNEXPECTED }, order.refused)
            }
            save { it.copy(running = emptySet(), problems = outcome.problems, refused = outcome.refused) }
            state.update { it.copy(step = null) }
            keeper.release()
        }
    }

    private suspend fun bring(order: PictureOrder): PictureLoader.Outcome = coroutineScope {
        // Watches the settings and the network, and ends together with the loading.
        val watching = Job(coroutineContext[Job])
        try {
            launch(watching) { onlyFree.distinctUntilChanged().collect(keeper::keep) }
            val ways = combine(networks.way, onlyFree) { way, free -> way?.takeIf { it.isFree || !free } }.stateIn(this + watching)
            val loader = PictureLoader(book, store, loading, ways, tools) { step, fraction -> state.update { it.copy(step = step, fraction = fraction) } }
            loader.run(book.packs.filter { it.id in order.running }, order.withWeb, order.refused)
        } finally {
            watching.cancel()
        }
    }

    /** What stands for every pack of an order that is not complete: its first document with missing pictures, or its pictures of the community. */
    private fun unfinished(order: PictureOrder): List<String> = book.packs.filter { it.id in order.running }.mapNotNull { pack ->
        val isMissing = { id: String -> isMissing(id, store.available.value, order) }
        pack.documents.firstOrNull { idsByDocument.getValue(it.id).any(isMissing) }?.id ?: (PictureLoader.WEB + pack.id).takeIf { order.withWeb && pack.web.keys.any(isMissing) }
    }

    // ------------------------------------------------------------------------------------------ showing

    private val memory = object : LruCache<String, ImageBitmap>((Runtime.getRuntime().maxMemory() / 8).coerceAtMost(MOST_MEMORY).toInt()) {
        override fun sizeOf(key: String, value: ImageBitmap): Int = value.width * value.height * 4
    }

    /** A picture that was shown a moment ago, without waiting. */
    fun recent(id: String, width: Int, height: Int): ImageBitmap? = memory.get(key(id, width, height))

    /** One picture after the other: a page with many of them must not fill the memory with half-read ones. */
    private val reading = Dispatchers.IO.limitedParallelism(1)

    /** Reads a picture for a place of this size in pixels. Null when it is not on the device. */
    suspend fun load(id: String, width: Int, height: Int): ImageBitmap? = recent(id, width, height) ?: withContext(reading) {
        store.read(id, step(width), step(height))?.asImageBitmap()?.also { memory.put(key(id, width, height), it) }
    }

    private fun key(id: String, width: Int, height: Int) = "$id ${step(width)} ${step(height)}"

    /** The next power of two, so that places of nearly the same size share a picture. */
    private fun step(pixels: Int): Int {
        var size = 64
        while (size < pixels && size < LARGEST) size *= 2
        return size
    }

    private companion object {
        const val MOST_MEMORY = 48L * 1024 * 1024
        const val LARGEST = 4096
    }
}
