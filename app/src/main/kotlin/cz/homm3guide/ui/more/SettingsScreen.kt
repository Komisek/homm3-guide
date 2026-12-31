// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.more

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.homm3guide.R
import cz.homm3guide.content.Lang
import cz.homm3guide.data.AppLanguage
import cz.homm3guide.data.Backup
import cz.homm3guide.data.Settings
import cz.homm3guide.data.TextSize
import cz.homm3guide.data.ThemeMode
import cz.homm3guide.engine.Difficulty
import cz.homm3guide.ui.LocalApp
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.boxes.profileTitle
import cz.homm3guide.ui.components.AskDialog
import cz.homm3guide.ui.components.ChoiceChips
import cz.homm3guide.ui.components.LocalSnackbar
import cz.homm3guide.ui.components.NavRow
import cz.homm3guide.ui.components.Screen
import cz.homm3guide.ui.components.SectionTitle
import cz.homm3guide.ui.components.SwitchRow
import cz.homm3guide.ui.components.currentActivity
import cz.homm3guide.ui.components.rememberFileOpener
import cz.homm3guide.ui.components.rememberFileSaver
import cz.homm3guide.ui.components.tell
import cz.homm3guide.ui.follow
import cz.homm3guide.ui.nav.LocalNavigator
import cz.homm3guide.ui.nav.Route
import cz.homm3guide.ui.pictures.picturesInUse
import cz.homm3guide.ui.play.difficultyName
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen() {
    val app = LocalApp.current
    val guide = LocalGuide.current
    val navigator = LocalNavigator.current
    val activity = currentActivity()
    val settings = guide.settings
    val change = { next: (Settings) -> Settings -> app.launch { this.settings.update(next) } }
    Screen(title = stringResource(R.string.settings)) {
        item("language") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionTitle(stringResource(R.string.settings_language))
                Choice(
                    title = stringResource(R.string.app_language),
                    options = listOf(null, Lang.CS.code, Lang.EN.code),
                    selected = AppLanguage.current(LocalContext.current),
                    label = { languageName(it, R.string.language_system) },
                    onSelect = { language -> activity?.let { AppLanguage.change(it, language) } },
                )
                Choice(
                    title = stringResource(R.string.content_language),
                    options = listOf(null, Lang.CS, Lang.EN),
                    selected = settings.contentLanguage,
                    label = { languageName(it?.code, R.string.language_same) },
                    onSelect = { language -> change { it.copy(contentLanguage = language) } },
                )
                SwitchRow(stringResource(R.string.other_language), settings.showOtherLanguage, { on -> change { it.copy(showOtherLanguage = on) } }, subtitle = stringResource(R.string.other_language_note))
            }
        }
        item("game") {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                SectionTitle(stringResource(R.string.settings_game))
                Choice(
                    title = stringResource(R.string.default_difficulty),
                    options = listOf(null) + Difficulty.entries,
                    selected = settings.difficulty,
                    label = { if (it == null) stringResource(R.string.difficulty_ask) else difficultyName(it) },
                    onSelect = { difficulty -> change { it.copy(difficulty = difficulty) } },
                )
                SwitchRow(stringResource(R.string.screen_on), settings.keepScreenOn, { on -> change { it.copy(keepScreenOn = on) } }, subtitle = stringResource(R.string.screen_on_note))
                SwitchRow(stringResource(R.string.spoilers), settings.showSpoilers, { on -> change { it.copy(showSpoilers = on) } }, subtitle = stringResource(R.string.spoilers_note))
                NavRow(stringResource(R.string.products), onClick = { navigator.open(Route.Products) }, subtitle = productsInUse(), icon = "box")
                NavRow(stringResource(R.string.rulings), onClick = { navigator.open(Route.Rulings) }, subtitle = rulingsInUse(), icon = "question")
                NavRow(stringResource(R.string.profile), onClick = { navigator.open(Route.Profile) }, subtitle = profileTitle(), icon = "tray")
            }
        }
        item("pictures") {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                SectionTitle(stringResource(R.string.pictures))
                NavRow(stringResource(R.string.pictures), onClick = { navigator.open(Route.Pictures) }, subtitle = picturesInUse(), icon = "picture")
                SwitchRow(stringResource(R.string.pictures_only_wifi), settings.picturesOnlyOnWifi, { on -> change { it.copy(picturesOnlyOnWifi = on) } }, subtitle = stringResource(R.string.pictures_only_wifi_note))
            }
        }
        item("display") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionTitle(stringResource(R.string.settings_display))
                Choice(stringResource(R.string.theme), ThemeMode.entries, settings.theme, { stringResource(themeName(it)) }, { theme -> change { it.copy(theme = theme) } })
                Choice(
                    title = stringResource(R.string.text_size),
                    options = TextSize.entries,
                    selected = settings.textSize,
                    label = { stringResource(sizeName(it)) },
                    onSelect = { size -> change { it.copy(textSize = size) } },
                    note = stringResource(R.string.text_size_note),
                )
            }
        }
        item("data") { UserDataPart() }
    }
}

@Composable
private fun <T> Choice(title: String, options: List<T>, selected: T, label: @Composable (T) -> String, onSelect: (T) -> Unit, note: String? = null) {
    Column(Modifier.padding(horizontal = 4.dp)) {
        Text(title, style = MaterialTheme.typography.bodyLarge)
        @Suppress("UNCHECKED_CAST")
        ChoiceChips(options, selected, label, { onSelect(it as T) })
        if (note != null) Text(note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** A language in its own words, so that everybody finds the way back. */
@Composable
private fun languageName(code: String?, none: Int): String = stringResource(
    when (code) {
        Lang.CS.code -> R.string.language_cs
        Lang.EN.code -> R.string.language_en
        else -> none
    },
)

private fun themeName(theme: ThemeMode): Int = when (theme) {
    ThemeMode.SYSTEM -> R.string.theme_system
    ThemeMode.LIGHT -> R.string.theme_light
    ThemeMode.DARK -> R.string.theme_dark
}

private fun sizeName(size: TextSize): Int = when (size) {
    TextSize.NORMAL -> R.string.text_normal
    TextSize.LARGE -> R.string.text_large
    TextSize.LARGEST -> R.string.text_largest
}

/** Save, load and delete what the user made. All of it lives on this device only. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun UserDataPart() {
    val app = LocalApp.current
    val snackbar = LocalSnackbar.current
    val scope = rememberCoroutineScope()
    val session by app.sessions.session.follow()
    var loaded by remember { mutableStateOf<Backup?>(null) }
    var ending by rememberSaveable { mutableStateOf(false) }
    var deleting by rememberSaveable { mutableStateOf(false) }
    val done = stringResource(R.string.data_imported)
    val failed = stringResource(R.string.data_import_failed)
    val deleted = stringResource(R.string.reset_done)
    val save = rememberFileSaver("homm3-guide-data.json") { app.backup.create().toJson() }
    val load = rememberFileOpener { text ->
        val backup = app.inBackground { Backup.parse(text) }
        if (backup == null) snackbar.tell(failed) else loaded = backup
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle(stringResource(R.string.settings_data))
        Text(stringResource(R.string.data_note), style = MaterialTheme.typography.bodyMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = save) { Text(stringResource(R.string.data_export)) }
            OutlinedButton(onClick = load) { Text(stringResource(R.string.data_import)) }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (session != null) TextButton(onClick = { ending = true }) { Text(stringResource(R.string.game_end)) }
            TextButton(onClick = { deleting = true }, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) { Text(stringResource(R.string.reset)) }
        }
    }
    loaded?.let { backup ->
        AskDialog(
            title = stringResource(R.string.data_import_ask),
            text = stringResource(R.string.data_import_text),
            confirm = stringResource(R.string.data_import_confirm),
            onConfirm = { scope.launch { if (app.succeeds { this.backup.restore(backup) }) snackbar.tell(done) } },
            onClose = { loaded = null },
        )
    }
    if (ending) AskDialog(stringResource(R.string.game_end_title), stringResource(R.string.game_end_text), stringResource(R.string.game_end), { app.sessions.end() }, { ending = false })
    if (deleting) {
        AskDialog(
            title = stringResource(R.string.reset_ask),
            text = stringResource(R.string.reset_text),
            confirm = stringResource(R.string.delete),
            onConfirm = { scope.launch { if (app.succeeds { backup.reset() }) snackbar.tell(deleted) } },
            onClose = { deleting = false },
        )
    }
}
