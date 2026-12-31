// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.nav

import androidx.annotation.StringRes
import androidx.compose.runtime.Stable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import cz.homm3guide.R
import cz.homm3guide.content.Cite
import cz.homm3guide.content.DocType
import cz.homm3guide.content.Link
import cz.homm3guide.ui.pictures.Gallery

/** The five areas of the app. Each keeps its own way back while another one is open. */
enum class Tab(val route: Route, val icon: String, @StringRes val label: Int) {
    PLAY(Route.Play, "resource-die", R.string.tab_play),
    RULES(Route.Rules, "book", R.string.tab_rules),
    SCENARIOS(Route.Scenarios, "map", R.string.tab_scenarios),
    BOXES(Route.Boxes, "box", R.string.tab_boxes),
    MORE(Route.More, "more", R.string.tab_more),
}

/** Opens screens, links of the content, page references and enlarged pictures. */
@Stable
class Navigator(private val controller: NavHostController, private val onCite: (Cite) -> Unit, private val onGallery: (Gallery) -> Unit) {

    fun open(route: Route) {
        val tab = Tab.entries.firstOrNull { it.route == route }
        // While a screen is still coming in, a second quick tap must not open it again.
        val isSettled = controller.currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED
        if (tab != null) open(tab) else if (isSettled) controller.navigate(route)
    }

    /** Shows a tab where it was left. */
    fun open(tab: Tab) {
        controller.navigate(tab.route) {
            popUpTo(controller.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    /** Goes back to the first screen of the open tab. */
    fun backToStart(tab: Tab) {
        controller.popBackStack(tab.route, inclusive = false)
    }

    /** Opens a screen in place of the current one, for example the game after its setup. */
    fun replaceBy(route: Route) {
        controller.navigate(route) {
            controller.currentDestination?.id?.let { popUpTo(it) { inclusive = true } }
            launchSingleTop = true
        }
    }

    fun back() {
        controller.popBackStack()
    }

    fun open(link: Link) {
        route(link)?.let(::open)
    }

    fun open(cite: Cite) = onCite(cite)

    fun open(gallery: Gallery) = onGallery(gallery)

    companion object {
        /** The screen for a link of the content, or null for a kind that this version does not know. */
        fun route(link: Link): Route? = when (link.kind) {
            Link.ARTICLE -> Route.Article(link.target)
            Link.RULING -> Route.Ruling(link.target)
            Link.FAQ -> Route.FaqEntry(link.target)
            Link.LOCATION -> Route.Location(link.target)
            Link.SCREEN -> screen(link.target)
            else -> null
        }

        /** Screens that texts can name, see "related:" in content/. */
        fun screen(name: String): Route? = when (name) {
            "symbols" -> Route.Symbols()
            "locations" -> Route.Locations
            "units" -> Route.Units
            "towns" -> Route.Towns
            "tiles" -> Route.Tiles()
            "campaigns" -> Route.Campaigns
            "heroes" -> Route.Heroes
            "tutorial" -> Route.Tutorial
            "glossary" -> Route.Glossary()
            "scenarios" -> Route.Scenarios
            else -> null
        }

        /** The screen behind a search result. */
        fun route(type: DocType, ref: String): Route = when (type) {
            DocType.ARTICLE -> Route.Article(ref)
            DocType.RULING -> Route.Ruling(ref)
            DocType.TERM -> Route.Glossary(ref)
            DocType.SYMBOL -> Route.Symbols(ref)
            DocType.LOCATION -> Route.Location(ref)
            DocType.FAQ -> Route.FaqEntry(ref)
            DocType.SCENARIO -> Route.Scenario(ref)
            DocType.UNIT -> Route.UnitCard(ref)
            DocType.HERO -> Route.Hero(ref)
            DocType.BUILDING -> Route.Town(ref.substringBefore('/'))
            DocType.TILE -> Route.Tiles(ref)
            DocType.STORAGE ->
                if (ref.startsWith("unit/")) Route.Place(ref.removePrefix("unit/")) else Route.Component(ref.substringAfterLast('/'))
            DocType.COMPONENT -> Route.CatalogueSection(ref)
        }
    }
}

val LocalNavigator = staticCompositionLocalOf<Navigator> { error("No navigator provided") }
