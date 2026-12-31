// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.components

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import cz.homm3guide.content.ComponentCatalogue
import cz.homm3guide.ui.LocalApp
import cz.homm3guide.ui.onMain

/** Lives as long as its screen is on the way back. */
class KeptResult : ViewModel() {
    var key: Any? = null
    var value by mutableStateOf<Any?>(null)
}

/**
 * What [compute] finds for a [key]. While it works, the old result stays. Somebody who comes back to the screen sees the
 * result at once, so the list can stand where it was left. A screen with two results gives them a [name].
 */
@Composable
fun <T : Any> rememberResult(key: Any, name: String = "result", compute: suspend () -> T?): T? {
    val kept = viewModel<KeptResult>(key = name)
    LaunchedEffect(key) {
        if (kept.key != key) {
            onMain {
                kept.value = compute()
                kept.key = key
            }
        }
    }
    @Suppress("UNCHECKED_CAST")
    return kept.value as T?
}

/** A list that jumps to its beginning when the [key] changes, but not when somebody comes back to it. */
@Composable
fun rememberListFor(key: String): LazyListState {
    val list = rememberLazyListState()
    var shown by rememberSaveable { mutableStateOf(key) }
    LaunchedEffect(key) {
        if (shown != key) {
            shown = key
            list.scrollToItem(0)
        }
    }
    return list
}

/** The lists of the Content Guides, or null while they are read for the first time. */
@Composable
fun rememberCatalogue(): ComponentCatalogue? {
    val app = LocalApp.current
    val loaded = rememberResult("components", name = "components") { app.inBackground { app.content.components } }
    return app.content.componentsIfLoaded ?: loaded
}
