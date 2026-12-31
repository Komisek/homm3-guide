// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.pictures

import android.text.format.Formatter
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import cz.homm3guide.R
import cz.homm3guide.content.CORE
import cz.homm3guide.content.PictureBook
import cz.homm3guide.content.PicturePack
import cz.homm3guide.pictures.PictureLoader
import cz.homm3guide.pictures.PictureOrder
import cz.homm3guide.pictures.PictureProblem
import cz.homm3guide.pictures.PictureStatus
import cz.homm3guide.pictures.PictureStep
import cz.homm3guide.ui.LocalApp
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.components.Banner
import cz.homm3guide.ui.components.BannerKind
import cz.homm3guide.ui.components.Panel
import cz.homm3guide.ui.follow
import cz.homm3guide.ui.nav.LocalNavigator
import cz.homm3guide.ui.nav.Route
import cz.homm3guide.ui.text

/** What a first download brings unless the user chooses: the base game and the other products in the collection, and the two small extras. */
fun PictureBook.usualPacks(owned: Set<String>): Set<String> = packs.map { it.id }.filter { it == CORE || it == PicturePack.INTRO || it == PicturePack.TRAYS || it in owned }.toSet()

/** A number of bytes for people, for example "42 MB". */
@Composable
fun fileSize(bytes: Long): String = Formatter.formatShortFileSize(LocalContext.current, bytes)

@Composable
fun percent(status: PictureStatus): String = stringResource(R.string.pictures_percent, (status.fraction * 100).toInt())

@Composable
fun packName(id: String): String = when (id) {
    PicturePack.INTRO -> stringResource(R.string.tutorial)
    PicturePack.TRAYS -> stringResource(R.string.trays)
    else -> LocalGuide.current.content.product(id)?.let { text(it.name) } ?: id
}

/** The name of a part of the download: a document, or the pictures of the community for a product. */
@Composable
private fun itemName(id: String?): String {
    val guide = LocalGuide.current
    return when {
        id == null -> stringResource(R.string.pictures)
        id.startsWith(PictureLoader.WEB) -> stringResource(R.string.pictures_step_wiki, guide.product(id.removePrefix(PictureLoader.WEB)))
        else -> guide.content.document(id)?.let { text(it.title) } ?: id
    }
}

@Composable
private fun stepText(step: PictureStep?): String = when (step) {
    is PictureStep.Loading -> stringResource(R.string.pictures_step_loading, itemName(step.item), fileSize(step.loaded), fileSize(step.total))
    is PictureStep.Cutting -> stringResource(R.string.pictures_step_cutting, itemName(step.item))
    is PictureStep.Resting -> stringResource(R.string.pictures_step_rest)
    // Without a name it only looks whether there is a network at all.
    is PictureStep.Waiting ->
        if (step.item == null) stringResource(R.string.pictures_step_start) else stringResource(if (LocalGuide.current.settings.picturesOnlyOnWifi) R.string.pictures_step_wifi else R.string.pictures_step_network)
    null -> stringResource(R.string.pictures_step_start)
}

/** How far the download is, what it does now, and what can be done about it. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PictureProgress(status: PictureStatus, modifier: Modifier = Modifier, onOpen: (() -> Unit)? = null, extra: @Composable ColumnScope.() -> Unit = {}) {
    val app = LocalApp.current
    Panel(modifier, onClick = onOpen) {
        val isWaiting = (status.step as? PictureStep.Waiting)?.item != null
        Text(stringResource(if (isWaiting) R.string.pictures_paused else R.string.pictures_running), style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
        LinearProgressIndicator(progress = { status.fraction }, modifier = Modifier.fillMaxWidth(), trackColor = MaterialTheme.colorScheme.surfaceVariant, drawStopIndicator = {})
        Text(percent(status), style = MaterialTheme.typography.labelLarge)
        Text(stepText(status.step), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        extra()
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = { app.pictures.stop() }) { Text(stringResource(R.string.pictures_stop)) }
            if (isWaiting && LocalGuide.current.settings.picturesOnlyOnWifi) {
                TextButton(onClick = { app.launch { settings.update { it.copy(picturesOnlyOnWifi = false) } } }) { Text(stringResource(R.string.pictures_any_network)) }
            }
        }
    }
}

@Composable
private fun reason(problem: PictureProblem): String = stringResource(
    when (problem) {
        PictureProblem.CONNECTION -> R.string.pictures_trouble_connection
        PictureProblem.SERVER -> R.string.pictures_trouble_server
        PictureProblem.GONE -> R.string.pictures_trouble_gone
        PictureProblem.CHANGED -> R.string.pictures_trouble_changed
        PictureProblem.BROKEN -> R.string.pictures_trouble_broken
        PictureProblem.NO_SPACE -> R.string.pictures_trouble_space
        PictureProblem.INSECURE -> R.string.pictures_trouble_insecure
        PictureProblem.UNEXPECTED -> R.string.pictures_trouble_unexpected
    },
)

/** What went wrong in the last download. Another try only loads what is missing. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PictureTroubles(order: PictureOrder, modifier: Modifier = Modifier) {
    val app = LocalApp.current
    val book = app.pictures.book
    // Only the packs that have a problem.
    val packs = remember(order) { book.packs.filter { pack -> order.problems.keys.any { it == PictureLoader.WEB + pack.id || it in pack.documents.map { document -> document.id } } }.map { it.id }.toSet() }
    Banner("", modifier, BannerKind.CAUTION, stringResource(R.string.pictures_trouble)) {
        for ((item, problem) in order.problems) Text(stringResource(R.string.pictures_trouble_line, itemName(item), reason(problem)), style = MaterialTheme.typography.bodyMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { app.pictures.download(packs, order.withWeb) }) { Text(stringResource(R.string.pictures_retry)) }
            TextButton(onClick = { app.pictures.dismiss() }) { Text(stringResource(R.string.picture_close)) }
        }
    }
}

/** The card on the first screen: asks once whether the pictures are wanted, then shows how the download goes. */
@Composable
fun PictureCard() {
    val pictures = LocalApp.current.pictures
    val navigator = LocalNavigator.current
    val status by pictures.status.follow()
    when {
        status.order.isActive -> PictureProgress(status, onOpen = { navigator.open(Route.Pictures) })
        !status.order.wasAsked -> PictureQuestion()
        status.order.problems.isNotEmpty() -> PictureTroubles(status.order)
    }
}

/** True while [PictureCard] has something to show. */
val PictureStatus.isNoteworthy: Boolean get() = order.isActive || !order.wasAsked || order.problems.isNotEmpty()

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PictureQuestion() {
    val pictures = LocalApp.current.pictures
    val guide = LocalGuide.current
    val navigator = LocalNavigator.current
    val available by LocalPictureIds.current
    val status by pictures.status.follow()
    val withWeb = guide.settings.picturesFromWeb
    val packs = pictures.book.usualPacks(guide.owned)
    val bytes = remember(packs, withWeb, available) { pictures.book.packs.filter { it.id in packs }.sumOf { pictures.missing(it, withWeb, available, status.order).bytes } }
    Panel(color = MaterialTheme.colorScheme.primaryContainer) {
        Text(stringResource(R.string.pictures_card_title), style = MaterialTheme.typography.titleMedium)
        Text(stringResource(R.string.pictures_card_text), style = MaterialTheme.typography.bodyMedium)
        if (guide.settings.picturesOnlyOnWifi) Text(stringResource(R.string.pictures_card_wifi), style = MaterialTheme.typography.bodyMedium)
        Column {
            Button(onClick = { pictures.download(packs, withWeb) }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.pictures_download, fileSize(bytes))) }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { navigator.open(Route.Pictures) }) { Text(stringResource(R.string.pictures_card_choose)) }
                TextButton(onClick = { pictures.dismiss() }) { Text(stringResource(R.string.pictures_card_not_now)) }
            }
        }
    }
}
