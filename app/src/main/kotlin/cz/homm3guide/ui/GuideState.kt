// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.State
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cz.homm3guide.Guide
import cz.homm3guide.content.ContentRepository
import cz.homm3guide.content.LText
import cz.homm3guide.content.Lang
import cz.homm3guide.content.ProductFilter
import cz.homm3guide.content.StorageProfile
import cz.homm3guide.data.ProfileChoice
import cz.homm3guide.data.Settings
import cz.homm3guide.data.UserData
import cz.homm3guide.engine.CampaignProgress
import cz.homm3guide.engine.RulingBook
import cz.homm3guide.engine.UnitBook
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext

/** The content together with everything the user has chosen. A new value is made when a choice changes. */
@Immutable
class GuideState(
    val content: ContentRepository,
    val data: UserData,
    /** Language of the content. */
    val lang: Lang,
) {
    val settings: Settings get() = data.settings
    val rulings = RulingBook(content, data.rulings)

    /** The values of the unit cards, with the Pack sides that the user typed in. */
    val units = UnitBook(content, data.packValues)

    /** Owned products, including the ones that are only probably there. Empty when nothing was chosen. */
    val owned: Set<String> = if (settings.owned.isEmpty()) emptySet() else settings.owned + settings.unconfirmed
    val filter = ProductFilter(owned)

    /** The storage profile in use, with the places that the user recorded on top. */
    val profile: StorageProfile = when (settings.profile) {
        ProfileChoice.EXAMPLE -> content.storage
        ProfileChoice.OWN -> data.ownProfile?.withKinds(content.storage.kinds) ?: empty()
        ProfileChoice.NONE -> empty()
    }.with(data.places)

    private fun empty() = content.storage.withoutPlaces(content.phrase("storage.unknown"))

    fun campaign(id: String): CampaignProgress = data.campaigns[id] ?: CampaignProgress(id)

    /** The short name of a product, for example "Rampart". */
    fun product(id: String): String = content.product(id)?.short?.get(lang) ?: id

    fun products(ids: List<String>): String = ids.joinToString(", ") { product(it) }

    fun faction(name: String?): String? = name?.let { content.factionName(it)[lang] }
}

val LocalGuide = staticCompositionLocalOf<GuideState> { error("No content provided") }

/** The long-living parts, for actions. Screens read their data from [LocalGuide]. */
val LocalApp = staticCompositionLocalOf<Guide> { error("No app provided") }

/** The text in the language of the content. */
@Composable
@ReadOnlyComposable
fun text(value: LText): String = value[LocalGuide.current.lang]

/**
 * The newest value of a flow, for drawing. Flows change on the threads that load and save, and the screen is only drawn on the main
 * thread. Compose sees to that on a device; in a test it would draw on the thread of the change.
 */
@Composable
fun <T> StateFlow<T>.follow(): State<T> = collectAsStateWithLifecycle(context = Dispatchers.Main.immediate)

/** The same for an effect that waits for the work of another thread and then changes what is shown: it goes on on the main thread, also in a test. */
suspend fun <T> onMain(block: suspend CoroutineScope.() -> T): T = withContext(Dispatchers.Main.immediate, block)
