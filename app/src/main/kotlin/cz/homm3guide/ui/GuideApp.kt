// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui

import android.graphics.Color
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import cz.homm3guide.Guide
import cz.homm3guide.R
import cz.homm3guide.content.Cite
import cz.homm3guide.content.Lang
import cz.homm3guide.data.TextSize
import cz.homm3guide.data.ThemeMode
import cz.homm3guide.data.UserData
import cz.homm3guide.ui.components.CiteSheet
import cz.homm3guide.ui.components.GuideIcon
import cz.homm3guide.ui.components.LocalSnackbar
import cz.homm3guide.ui.components.currentActivity
import cz.homm3guide.ui.components.tell
import cz.homm3guide.ui.nav.LocalNavigator
import cz.homm3guide.ui.nav.Navigator
import cz.homm3guide.ui.nav.Route
import cz.homm3guide.ui.nav.Tab
import cz.homm3guide.ui.pictures.Gallery
import cz.homm3guide.ui.pictures.LocalPictureIds
import cz.homm3guide.ui.pictures.PictureViewer
import cz.homm3guide.ui.theme.GuideTheme
import cz.homm3guide.ui.theme.isDark
import kotlin.math.min

/** From this width on the tabs stand at the side instead of the bottom. */
private val WIDE = 640.dp

/** The whole user interface: waits for the content, then shows the tabs. */
@Composable
fun GuideApp(guide: Guide, controller: NavHostController = rememberNavController()) {
    LaunchedEffect(guide) { guide.start() }
    val isReady by guide.isReady.follow()
    val data by guide.data.follow()
    val dark = isDark(data?.settings?.theme ?: ThemeMode.SYSTEM)
    SystemBars(dark)
    GuideTheme(dark) {
        Surface(Modifier.fillMaxSize()) {
            val known = data
            if (isReady && known != null) Main(guide, known, controller) else Loading()
        }
    }
}

@Composable
private fun Main(guide: Guide, data: UserData, controller: NavHostController) {
    val lang = data.settings.contentLanguage ?: Lang.of(stringResource(R.string.language_code))
    val state = remember(data, lang) { GuideState(guide.content, data, lang) }
    var cite by remember { mutableStateOf<Cite?>(null) }
    var gallery by rememberSaveable(stateSaver = Gallery.SAVER) { mutableStateOf<Gallery?>(null) }
    val navigator = remember(controller) { Navigator(controller, onCite = { cite = it }, onGallery = { gallery = it }) }
    CompositionLocalProvider(
        LocalApp provides guide,
        LocalGuide provides state,
        LocalNavigator provides navigator,
        LocalSnackbar provides remember { SnackbarHostState() },
        LocalPictureIds provides guide.pictures.available.follow(),
    ) {
        TellTrouble(guide)
        WithTextSize(data.settings.textSize) { Frame(controller, navigator) }
        gallery?.let { PictureViewer(it) { gallery = null } }
        // Last, because a picture names its source too.
        cite?.let { CiteSheet(it) { cite = null } }
    }
}

/** A short message when something could not be saved. */
@Composable
private fun TellTrouble(guide: Guide) {
    val context = LocalContext.current
    val message = stringResource(R.string.not_saved)
    LaunchedEffect(guide, message) {
        var last: Toast? = null
        guide.notSaved.collect {
            // Every tap can fail. The messages must not line up behind each other.
            last?.cancel()
            last = tell(context, message)
        }
    }
}

/** Applies the text size of the app on top of the one of the system. Sheets and dialogs start from the system's one again. */
@Composable
fun WithTextSize(size: TextSize = LocalGuide.current.settings.textSize, content: @Composable () -> Unit) {
    val density = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(density.density, density.fontScale * size.factor), content)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Frame(controller: NavHostController, navigator: Navigator) {
    val entry by controller.currentBackStackEntryAsState()
    var tab by rememberSaveable { mutableStateOf(Tab.PLAY) }
    // "Back" can lead to the first screen of another tab.
    val shown = Tab.entries.firstOrNull { entry?.destination?.hasRoute(it.route::class) == true }
    LaunchedEffect(shown) { if (shown != null) tab = shown }
    val select = { chosen: Tab ->
        if (chosen == tab) navigator.backToStart(chosen) else navigator.open(chosen)
        tab = chosen
    }
    // In landscape a camera or the buttons of the system may be at the sides. The bars of the app take care of the top and the bottom.
    BoxWithConstraints(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))) {
        if (maxWidth >= WIDE) {
            val bars = WindowInsets.systemBars.asPaddingValues()
            val scale = sideLabelScale(maxHeight - bars.calculateTopPadding() - bars.calculateBottomPadding())
            Row {
                NavigationRail {
                    Column(
                        Modifier.weight(1f).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
                    ) {
                        for (item in Tab.entries) {
                            NavigationRailItem(
                                selected = item == tab,
                                onClick = { select(item) },
                                icon = { GuideIcon(item.icon) },
                                label = { TabLabel(stringResource(item.label), scale) },
                                modifier = Modifier.testTag("tab-${item.name}"),
                            )
                        }
                    }
                }
                // No bar of the app stands below the page here.
                Screens(controller, Modifier.weight(1f).windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom)))
            }
        } else {
            Column {
                Screens(controller, Modifier.weight(1f).then(if (WindowInsets.isImeVisible) Modifier.imePadding() else Modifier))
                // The keyboard needs the room more than the tabs do.
                if (!WindowInsets.isImeVisible) {
                    NavigationBar {
                        for (item in Tab.entries) {
                            NavigationBarItem(
                                selected = item == tab,
                                onClick = { select(item) },
                                icon = { GuideIcon(item.icon) },
                                label = { TabLabel(stringResource(item.label), LocalConfiguration.current.screenWidthDp / 360f) },
                                modifier = Modifier.testTag("tab-${item.name}"),
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * How far the names of the tabs can grow at the side, where all five stand below each other in [height]. A tab takes 40 dp and a line
 * of 16 sp; gaps and edges take 24 dp. More than 1.3 would not fit into the width.
 */
private fun sideLabelScale(height: Dp): Float = (((height - 24.dp) / Tab.entries.size - 40.dp) / 16.dp).coerceIn(1f, 1.3f)

/** The names of the five tabs share little room, so on a small screen they cannot grow as far as the other texts. */
@Composable
private fun TabLabel(text: String, maxScale: Float) {
    val density = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(density.density, min(density.fontScale, maxScale))) {
        Text(text, maxLines = 1, overflow = TextOverflow.Ellipsis, letterSpacing = 0.sp)
    }
}

@Composable
private fun Screens(controller: NavHostController, modifier: Modifier) {
    NavHost(
        navController = controller,
        startDestination = Route.Play,
        modifier = modifier,
        enterTransition = { fadeIn(tween(160)) },
        exitTransition = { fadeOut(tween(90)) },
    ) {
        playScreens()
        rulesScreens()
        scenarioScreens()
        boxScreens()
        moreScreens()
    }
}

/** Shown for a moment after the start, while the content files are read. */
@Composable
private fun Loading() {
    Column(
        Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator()
        Text(stringResource(R.string.loading), style = MaterialTheme.typography.bodyLarge)
    }
}

/** Draws behind the bars of the system, with icons that fit the theme of the app. */
@Composable
private fun SystemBars(dark: Boolean) {
    val activity = currentActivity() ?: return
    LaunchedEffect(dark) {
        val style = if (dark) SystemBarStyle.dark(Color.TRANSPARENT) else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        activity.enableEdgeToEdge(style, style)
    }
}
