// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.components

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import cz.homm3guide.R
import cz.homm3guide.ui.nav.LocalNavigator
import cz.homm3guide.ui.nav.Route

/** Short messages of a page, for example "Profile loaded". One host for the whole app. A sheet hides it: what can happen while one is open needs [tell]. */
val LocalSnackbar = staticCompositionLocalOf { SnackbarHostState() }

/** A short message above everything, also above a sheet. */
fun tell(context: Context, message: String): Toast = Toast.makeText(context, message, Toast.LENGTH_LONG).also(Toast::show)

/** Shows a short message at once, in place of an older one. */
suspend fun SnackbarHostState.tell(message: String) {
    currentSnackbarData?.dismiss()
    showSnackbar(message)
}

/** Lines longer than this are hard to read; on a tablet the text stays in the middle. */
private val MAX_WIDTH = 760.dp

/**
 * The frame of every screen: title, back arrow (except on the tabs), search. The [content] is a lazy column.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Screen(
    title: String,
    isTab: Boolean = false,
    showSearch: Boolean = true,
    state: LazyListState = rememberLazyListState(),
    spacing: Int = 12,
    actions: @Composable RowScope.() -> Unit = {},
    header: (@Composable () -> Unit)? = null,
    bottomBar: @Composable () -> Unit = {},
    content: LazyListScope.() -> Unit,
) {
    val navigator = LocalNavigator.current
    val scroll = TopAppBarDefaults.pinnedScrollBehavior()
    Scaffold(
        modifier = Modifier.nestedScroll(scroll.nestedScrollConnection),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(LocalSnackbar.current) },
        topBar = {
            TopAppBar(
                title = { ScreenTitle(title.asTitle()) },
                expandedHeight = max(TopAppBarDefaults.TopAppBarExpandedHeight, titleHeight() + 6.dp),
                navigationIcon = {
                    if (!isTab) {
                        IconButton(onClick = navigator::back) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                        }
                    }
                },
                actions = {
                    actions()
                    if (showSearch) {
                        IconButton(onClick = { navigator.open(Route.Search()) }, modifier = Modifier.testTag("search")) {
                            Icon(Icons.Filled.Search, contentDescription = stringResource(R.string.search))
                        }
                    }
                },
                scrollBehavior = scroll,
            )
        },
        bottomBar = bottomBar,
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            androidx.compose.foundation.layout.Column(Modifier.widthIn(max = MAX_WIDTH).fillMaxSize()) {
                header?.invoke()
                LazyColumn(
                    state = state,
                    modifier = Modifier.fillMaxSize().testTag("list"),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(spacing.dp),
                    content = content,
                )
            }
        }
    }
}

/** A phone in landscape, for example. Whatever stands still there takes the room from the page. */
@Composable
@ReadOnlyComposable
fun isLowWindow(): Boolean = LocalConfiguration.current.screenHeightDp < 480

@Composable
@ReadOnlyComposable
private fun titleLines(): Int = if (isLowWindow()) 1 else 2

/** The sizes of a title, from the largest on. */
@Composable
@ReadOnlyComposable
private fun titleSizes(): List<TextStyle> = with(MaterialTheme.typography) { listOf(titleLarge, titleMedium, titleSmall) }

/** The room for the lines of the largest title. Compose keeps the ratio of line and letter when the system makes the letters larger. */
@Composable
@ReadOnlyComposable
private fun titleHeight(): Dp {
    val style = titleSizes().first()
    return with(LocalDensity.current) { style.fontSize.toDp() } * (style.lineHeight.value / style.fontSize.value) * titleLines()
}

/** The title in the largest letters that let it be read to the end. */
@Composable
private fun ScreenTitle(title: String) = BoxWithConstraints {
    val measurer = rememberTextMeasurer()
    val sizes = titleSizes()
    val lines = titleLines()
    val style = remember(title, lines, constraints.maxWidth, LocalDensity.current) {
        val width = Constraints(maxWidth = constraints.maxWidth)
        sizes.firstOrNull { !measurer.measure(title, it, maxLines = lines, constraints = width).didOverflowHeight } ?: sizes.last()
    }
    Text(title, maxLines = lines, overflow = TextOverflow.Ellipsis, style = style, modifier = Modifier.semantics { heading() })
}
