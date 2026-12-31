// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.pictures

import androidx.compose.runtime.saveable.Saver
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** A picture and what it shows, for example "Griffins, Pack". [id] is one of the crop map. */
@Serializable
data class Shown(val id: String, val title: String)

/** Pictures that belong together, for example both sides of a card. The enlarged view opens with the one at [start]. */
@Serializable
data class Gallery(val pictures: List<Shown>, val start: Int = 0) {
    companion object {
        /** Keeps the enlarged view open when the device is turned. */
        val SAVER: Saver<Gallery?, String> = Saver(save = { gallery -> gallery?.let { Json.encodeToString(serializer(), it) } }, restore = { Json.decodeFromString(serializer(), it) })
    }
}
