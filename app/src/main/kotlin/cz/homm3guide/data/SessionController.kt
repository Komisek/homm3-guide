// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.data

import cz.homm3guide.engine.GameSession
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * The running game. There is at most one. Every change is saved at once, and earlier states are kept in memory for "undo".
 * All functions are called from the main thread.
 */
class SessionController(private val store: UserStore, private val scope: CoroutineScope, private val now: () -> Long) {

    private val current = MutableStateFlow<GameSession?>(null)
    private val undoable = MutableStateFlow(false)
    private val earlier = ArrayDeque<GameSession>()

    // Only the newest state has to be written; states that were passed over in between do not matter.
    private val writes = Channel<GameSession?>(Channel.CONFLATED)

    val session: StateFlow<GameSession?> = current.asStateFlow()
    val canUndo: StateFlow<Boolean> = undoable.asStateFlow()

    init {
        scope.launch {
            for (session in writes) {
                // One by one, but on their own: when one state cannot be saved, the next one is still tried.
                scope.launch { if (session == null) store.deleteSession() else store.save(session, now()) }.join()
            }
        }
    }

    /** Reads the saved game when the app starts, and again after an import. */
    suspend fun load() {
        earlier.clear()
        undoable.value = false
        current.value = store.session.first()
    }

    fun start(session: GameSession) {
        earlier.clear()
        store(session)
    }

    fun change(transform: (GameSession) -> GameSession) {
        val before = current.value ?: return
        val after = transform(before)
        if (after == before) return
        earlier.addLast(before)
        if (earlier.size > UNDO_STEPS) earlier.removeFirst()
        store(after)
    }

    fun undo() {
        store(earlier.removeLastOrNull() ?: return)
    }

    fun end() {
        earlier.clear()
        store(null)
    }

    private fun store(session: GameSession?) {
        current.value = session
        undoable.value = earlier.isNotEmpty()
        writes.trySend(session)
    }

    private companion object {
        const val UNDO_STEPS = 50
    }
}
