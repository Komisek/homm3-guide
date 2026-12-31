// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.components

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import cz.homm3guide.R
import cz.homm3guide.content.Cite
import cz.homm3guide.content.Lang
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.WithTextSize
import cz.homm3guide.ui.nav.LocalNavigator
import cz.homm3guide.ui.text
import kotlinx.coroutines.launch

/** The short name of a page reference, for example "Rulebook p. 30". */
@Composable
fun citeName(cite: Cite): String {
    val document = LocalGuide.current.content.document(cite.document)
    return stringResource(R.string.cite, document?.let { text(it.chip) } ?: cite.document, cite.pages)
}

/** Page references as chips. Each opens a sheet with the full title and the link to the official PDF. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CiteChips(cites: List<Cite>, modifier: Modifier = Modifier) {
    if (cites.isEmpty()) return
    val navigator = LocalNavigator.current
    FlowRow(modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        for (cite in cites) {
            AssistChip(
                onClick = { navigator.open(cite) },
                label = { Text(citeName(cite), style = MaterialTheme.typography.labelMedium) },
                leadingIcon = { GuideIcon("book", size = AssistChipDefaults.IconSize) },
            )
        }
    }
}

/** Where a statement comes from. The PDF is not part of the app; it opens in the browser of the user. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CiteSheet(cite: Cite, onClose: () -> Unit) {
    val guide = LocalGuide.current
    val document = guide.content.document(cite.document) ?: return onClose()
    var pdf by remember(cite) { mutableStateOf(if (guide.lang == Lang.CS && document.urlCs != null) Lang.CS else Lang.EN) }
    ModalBottomSheet(onDismissRequest = onClose, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        WithTextSize {
            Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(start = 24.dp, end = 24.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(text(document.title), style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
                Text(stringResource(R.string.cite_page, cite.pages), style = MaterialTheme.typography.titleMedium)
                document.version?.let { Text(stringResource(R.string.cite_version, it), style = MaterialTheme.typography.bodyMedium) }
                Text(stringResource(R.string.cite_note), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (document.urlCs != null) {
                    ChoiceChips(
                        options = listOf(Lang.CS, Lang.EN),
                        selected = pdf,
                        label = { stringResource(if (it == Lang.CS) R.string.czech else R.string.english) },
                        onSelect = { choice -> choice?.let { pdf = it } },
                    )
                    if (pdf == Lang.CS) Text(stringResource(R.string.cite_czech_pages), style = MaterialTheme.typography.bodyMedium)
                }
                val url = (document.urlCs.takeIf { pdf == Lang.CS } ?: document.url) + "#page=${cite.first}"
                OpenLinkButtons(url, stringResource(R.string.open_pdf))
            }
        }
    }
}

/** Opens a web address in another app, or offers to copy it when nothing can open it. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OpenLinkButtons(url: String, label: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val snackbar = LocalSnackbar.current
    val scope = rememberCoroutineScope()
    val open = rememberLinkOpener()
    val copied = stringResource(R.string.copied)
    FlowRow(modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = { open(url) }) {
            GuideIcon("link", Modifier.padding(end = 8.dp).size(18.dp), size = 18.dp)
            Text(label)
        }
        TextButton(onClick = {
            copyText(context, url)
            scope.launch { snackbar.tell(copied) }
        }) { Text(stringResource(R.string.copy_link)) }
    }
}

/** Opens an address in the browser, or says that no app can do it. */
@Composable
fun rememberLinkOpener(): (String) -> Unit {
    val context = LocalContext.current
    val snackbar = LocalSnackbar.current
    val scope = rememberCoroutineScope()
    val noApp = stringResource(R.string.no_browser)
    return { url -> if (!openUrl(context, url)) scope.launch { snackbar.tell(noApp) } }
}

/** The app itself has no access to the internet; the browser of the user does the work. */
fun openUrl(context: Context, url: String): Boolean = try {
    context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    true
} catch (_: ActivityNotFoundException) {
    false
}

fun copyText(context: Context, value: String) {
    context.getSystemService(ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText(value.take(30), value))
}

fun shareText(context: Context, value: String) {
    val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, value)
    context.startActivity(Intent.createChooser(send, null).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
}
