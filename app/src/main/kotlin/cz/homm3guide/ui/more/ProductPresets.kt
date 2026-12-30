// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.more

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import cz.homm3guide.R
import cz.homm3guide.content.Product
import cz.homm3guide.data.Settings
import cz.homm3guide.ui.components.ChoiceChips

/** Ready-made answers to "Which boxes do you own?". */
enum class ProductPreset(val label: Int) {
    CORE(R.string.preset_core),
    FIRST(R.string.preset_first),
    BOTH(R.string.preset_both),
}

/**
 * The settings with the products of the preset. "Naval Battles" was sold on its own and belongs to no storage box, so after
 * both campaigns it counts as "not confirmed".
 */
fun Settings.with(preset: ProductPreset, products: List<Product>): Settings {
    val owned = products.filter { product ->
        when (preset) {
            ProductPreset.CORE -> product.id == "core"
            ProductPreset.FIRST -> product.wave == 1
            ProductPreset.BOTH -> product.exampleBox != null
        }
    }.map { it.id }.toSet()
    val unclear = if (preset == ProductPreset.BOTH) products.map { it.id }.toSet() - owned else emptySet()
    return copy(owned = owned, unconfirmed = unclear, welcomeDone = true)
}

/** The preset that describes the settings, if one does. */
fun Settings.preset(products: List<Product>): ProductPreset? =
    ProductPreset.entries.firstOrNull { preset -> with(preset, products).let { it.owned == owned && it.unconfirmed == unconfirmed } }

@Composable
fun PresetChips(settings: Settings, products: List<Product>, onSelect: (ProductPreset) -> Unit) {
    ChoiceChips(ProductPreset.entries, settings.preset(products), { stringResource(it.label) }, { choice -> choice?.let(onSelect) })
}
