// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.content

/** A place for a model in one of the trays of the storage boxes. */
data class TraySpot(val tray: Tray, val cavity: Cavity)

/** Something that lies in a box: a line of a Content Guide, or a model with its place in a tray. */
data class Part(
    val name: LText,
    val product: String,
    /** The storage family it belongs to, see [StorageProfile.places]. */
    val family: String,
    val section: ComponentSection? = null,
    val count: Int? = null,
    val page: Int? = null,
    val spot: TraySpot? = null,
    /** How it looks. For a model without a picture of its own it is the card of the unit. */
    val pic: String? = null,
)

/** Finds parts by a name, a heading, a faction or the code of a tray, in Czech and English. */
class PartFinder(content: ContentRepository) {

    private class Entry(val part: Part, name: String, more: String) {
        val name = " $name"
        val all = " $name $more"
    }

    private val entries: List<Entry> by lazy { models(content) + lines(content) }

    /** The parts whose texts have words that begin with the words of the [query]. Parts with all of them in the name come first. */
    fun find(query: String): List<Part> {
        val words = WORD.findAll(TextNormalizer.fold(query)).map { " ${it.value}" }.toList()
        if (words.isEmpty()) return emptyList()
        return entries.filter { entry -> words.all(entry.all::contains) }.sortedByDescending { entry -> words.all(entry.name::contains) }.map { it.part }
    }

    private fun models(content: ContentRepository): List<Entry> = content.trays.flatMap { tray ->
        tray.cavities.map { cavity ->
            val group = cavity.groupName ?: cavity.group?.let(content::factionName)
            Entry(
                Part(cavity.name, cavity.product.orEmpty(), MODELS, spot = TraySpot(tray, cavity), pic = cavity.pics.firstOrNull() ?: cavity.unit?.let(content::unit)?.pics?.firstOrNull()),
                TextNormalizer.indexText(cavity.name.en, cavity.name.cs, cavity.code),
                TextNormalizer.indexText(group?.en, group?.cs, MODEL_WORDS),
            )
        }
    }

    private fun lines(content: ContentRepository): List<Entry> = content.components.products.flatMap { product ->
        val label = content.product(product.product)?.let { TextNormalizer.indexText(it.name.en, it.name.cs) }.orEmpty()
        product.sections.flatMap { section ->
            // Cards with the same name and different texts have a line each in the guides.
            section.items.groupBy { it.name.en }.values.map { same ->
                val first = same.first()
                val count = if (same.any { it.count == null }) null else same.sumOf { it.count!! }
                Entry(
                    Part(first.name, product.product, first.family ?: section.family, section, count, first.page, pic = first.pics.firstOrNull()),
                    TextNormalizer.indexText(first.name.en, first.name.cs),
                    TextNormalizer.indexText(section.title.en, section.title.cs) + " " + label,
                )
            }
        }
    }

    private companion object {
        val WORD = Regex("[\\p{L}\\p{N}]+")
        const val MODELS = "models"
        const val MODEL_WORDS = "model miniature figurka"
    }
}
