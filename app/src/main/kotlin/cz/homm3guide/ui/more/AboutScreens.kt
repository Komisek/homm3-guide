// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.more

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.homm3guide.BuildConfig
import cz.homm3guide.R
import cz.homm3guide.content.Lang
import cz.homm3guide.data.LegalText
import cz.homm3guide.ui.LocalApp
import cz.homm3guide.ui.components.Fact
import cz.homm3guide.ui.components.Missing
import cz.homm3guide.ui.components.NavRow
import cz.homm3guide.ui.components.OpenLinkButtons
import cz.homm3guide.ui.components.Panel
import cz.homm3guide.ui.components.Screen
import cz.homm3guide.ui.components.SectionTitle
import cz.homm3guide.ui.nav.LocalNavigator
import cz.homm3guide.ui.nav.Route
import cz.homm3guide.ui.pictures.picturesInUse
import cz.homm3guide.ui.text

private const val ISSUES = "https://github.com/Komisek/homm3-guide/issues"

/** The page of the publisher with all official PDFs. */
private const val DOWNLOADS = "archon-downloads"

/** What this app is, whose the game is, and which licence covers what. */
@Composable
fun AboutScreen() {
    val content = LocalApp.current.content
    val navigator = LocalNavigator.current
    Screen(title = stringResource(R.string.about)) {
        item("version") {
            Panel {
                Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleLarge)
                Fact(stringResource(R.string.about_version), BuildConfig.VERSION_NAME)
                Fact(stringResource(R.string.about_content), stringResource(R.string.about_content_value, content.manifest.version, longDate(content.sources.checked)))
            }
        }
        item("attribution") {
            val original = stringResource(R.string.attribution)
            val translated = stringResource(R.string.attribution_translated)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (translated != original) Text(translated, style = MaterialTheme.typography.bodyLarge)
                Text(original, style = MaterialTheme.typography.bodyLarge)
            }
        }
        item("licences") { SectionTitle(stringResource(R.string.about_licences)) }
        item("code") { LicencePanel(stringResource(R.string.about_code), stringResource(R.string.about_code_button)) { navigator.open(Route.Licence(LegalText.MIT.name)) } }
        item("game") { LicencePanel(stringResource(R.string.about_game), stringResource(R.string.about_game_button)) { navigator.open(Route.Licence(LegalText.NOTICE.name)) } }
        item("pictures") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionTitle(stringResource(R.string.about_pictures))
                Text(stringResource(R.string.about_pictures_game), style = MaterialTheme.typography.bodyLarge)
                for (site in content.pictures.sites) Text(stringResource(R.string.about_pictures_site, site.name, text(site.note)), style = MaterialTheme.typography.bodyLarge)
                Text(stringResource(R.string.about_pictures_own), style = MaterialTheme.typography.bodyLarge)
                NavRow(stringResource(R.string.pictures), onClick = { navigator.open(Route.Pictures) }, subtitle = picturesInUse(), icon = "picture")
            }
        }
        item("sources") {
            Column {
                SectionTitle(stringResource(R.string.sources))
                NavRow(stringResource(R.string.sources), onClick = { navigator.open(Route.Sources) }, subtitle = stringResource(R.string.sources_subtitle), icon = "book")
                content.sources.links.firstOrNull { it.id == DOWNLOADS }?.let { WebRow(stringResource(R.string.about_downloads), it.url) }
            }
        }
        item("mistake") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionTitle(stringResource(R.string.about_mistake))
                Text(stringResource(R.string.about_mistake_text), style = MaterialTheme.typography.bodyLarge)
                OpenLinkButtons(ISSUES, stringResource(R.string.open_page))
            }
        }
        item("libraries") {
            Column {
                SectionTitle(stringResource(R.string.libraries))
                NavRow(stringResource(R.string.libraries), onClick = { navigator.open(Route.Libraries) }, subtitle = stringResource(R.string.libraries_about), icon = "table")
            }
        }
    }
}

@Composable
private fun LicencePanel(text: String, button: String, onOpen: () -> Unit) {
    Panel {
        Text(text, style = MaterialTheme.typography.bodyLarge)
        OutlinedButton(onClick = onOpen) { Text(button) }
    }
}

/** The libraries of this very build. */
@Composable
fun LibrariesScreen() {
    val legal = LocalApp.current.legal
    val navigator = LocalNavigator.current
    val libraries = remember { legal.libraries() }
    val groups = remember { libraries.groupBy { it.group }.toList() }
    Screen(title = stringResource(R.string.libraries)) {
        item("about") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(pluralStringResource(R.plurals.libraries_count, libraries.size, libraries.size), style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.libraries_about), style = MaterialTheme.typography.bodyLarge)
                OutlinedButton(onClick = { navigator.open(Route.Licence(LegalText.APACHE.name)) }) { Text(stringResource(R.string.libraries_licence)) }
            }
        }
        items(groups, key = { it.first }) { (group, modules) ->
            Column {
                Text(group, style = MaterialTheme.typography.titleSmall)
                Text(modules.joinToString(", ") { "${it.module} ${it.version}" }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

/** A licence, word for word. Only the English text counts, so there is no translation. */
@Composable
fun LicenceScreen(name: String) {
    val legal = LocalApp.current.legal
    val licence = LegalText.entries.firstOrNull { it.name == name } ?: return Missing()
    val paragraphs = remember(licence) { legal.paragraphs(licence) }
    val title = stringResource(
        when (licence) {
            LegalText.MIT -> R.string.legal_mit
            LegalText.NOTICE -> R.string.legal_notice
            LegalText.APACHE -> R.string.legal_apache
        },
    )
    val isEnglish = stringResource(R.string.language_code) == Lang.EN.code
    Screen(title = title, showSearch = false) {
        if (!isEnglish) item("language") { Text(stringResource(R.string.only_english), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        items(paragraphs.size, key = { it }) { SelectionContainer { Text(paragraphs[it], style = MaterialTheme.typography.bodyMedium) } }
    }
}
