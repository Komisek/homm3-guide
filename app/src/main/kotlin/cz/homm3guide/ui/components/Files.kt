// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.components

import android.content.ActivityNotFoundException
import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.CreateDocument
import androidx.activity.result.contract.ActivityResultContracts.OpenDocument
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import cz.homm3guide.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream

private const val JSON_TYPE = "application/json"

/** No file of this app comes near this size. It keeps a wrongly chosen video from filling the memory. */
private const val MAX_BYTES = 8 * 1024 * 1024

/**
 * Lets the user choose a file with the file picker of the system and hands its text to [onText]. The app sees only that one
 * file and needs no permission.
 */
@Composable
fun rememberFileOpener(onText: suspend (String) -> Unit): () -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbar = LocalSnackbar.current
    val failed = stringResource(R.string.file_not_read)
    val launcher = rememberLauncherForActivityResult(OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch(Dispatchers.Main.immediate) {
                val text = readText(context, uri)
                if (text == null) snackbar.tell(failed) else onText(text)
            }
        }
    }
    // File managers know the type of such files under different names, so every file can be chosen; its content is checked.
    return { if (!started { launcher.launch(arrayOf("*/*")) }) scope.launch { snackbar.tell(failed) } }
}

/** Lets the user choose where to save a file and writes what [text] gives. */
@Composable
fun rememberFileSaver(name: String, text: suspend () -> String): () -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbar = LocalSnackbar.current
    val failed = stringResource(R.string.file_not_saved)
    val saved = stringResource(R.string.file_saved)
    val launcher = rememberLauncherForActivityResult(CreateDocument(JSON_TYPE)) { uri ->
        if (uri != null) scope.launch(Dispatchers.Main.immediate) { snackbar.tell(if (writeText(context, uri, text())) saved else failed) }
    }
    return { if (!started { launcher.launch(name) }) scope.launch { snackbar.tell(failed) } }
}

/** A few devices have no file picker. */
private fun started(launch: () -> Unit): Boolean = try {
    launch()
    true
} catch (_: ActivityNotFoundException) {
    false
}

private suspend fun readText(context: Context, uri: Uri): String? = withContext(Dispatchers.IO) {
    try {
        context.contentResolver.openInputStream(uri)?.use { it.readAtMost(MAX_BYTES)?.decodeToString() }
    } catch (_: IOException) {
        null
    } catch (_: SecurityException) {
        null
    }
}

/** The whole stream, or null when it is longer than [limit]. (Java has a method for it, but Android 12 and older do not.) */
private fun InputStream.readAtMost(limit: Int): ByteArray? {
    val bytes = ByteArrayOutputStream()
    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
    while (true) {
        val count = read(buffer)
        if (count < 0) return bytes.toByteArray()
        if (bytes.size() + count > limit) return null
        bytes.write(buffer, 0, count)
    }
}

private suspend fun writeText(context: Context, uri: Uri, text: String): Boolean = withContext(Dispatchers.IO) {
    try {
        // "wt": a longer file that is overwritten must not keep its old end.
        context.contentResolver.openOutputStream(uri, "wt")?.use { it.write(text.encodeToByteArray()) } != null
    } catch (_: IOException) {
        false
    } catch (_: SecurityException) {
        false
    }
}
