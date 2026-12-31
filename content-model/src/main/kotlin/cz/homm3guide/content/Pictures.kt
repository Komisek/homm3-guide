// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.content

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// The classes in this file mirror pictures.json, figures.json and maps.json (see docs/pictures.md). The app ships no picture of
// the game. It knows where the pictures lie in the official documents, and cuts them out on the device when the user wants that.

/** The outline of a cut-out part. FREE parts have a form of their own and lie on the white of the page. */
@Serializable
enum class PictureShape {
    @SerialName("rect") RECT,
    @SerialName("tile") TILE,
    @SerialName("circle") CIRCLE,
    @SerialName("hex") HEX,
    @SerialName("free") FREE,
}

/** The crop map. A new [format] makes the app cut out all pictures anew. */
@Serializable
data class PictureBook(
    val format: Int,
    val documents: List<PictureDocument>,
    val pictures: Map<String, PictureArea>,
    val sites: List<PictureSite> = emptyList(),
    val web: Map<String, WebPicture> = emptyMap(),
) {
    fun document(id: String?): PictureDocument? = documents.firstOrNull { it.id == id }

    /** The pictures of one document by the page they lie on, so that every page is drawn only once. */
    fun of(document: PictureDocument): Map<Int, List<Pair<String, PictureArea>>> {
        val index = documents.indexOf(document)
        return pictures.filterValues { it.doc == index }.toList().groupBy { it.second.page }.toSortedMap()
    }

    /** What can be chosen for a download: the base game, the booklet with the examples, the trays, then the expansions. */
    val packs: List<PicturePack> by lazy {
        val byPack = documents.groupBy { if (it.product.startsWith("box-")) PicturePack.TRAYS else it.product }
        (listOf(CORE, PicturePack.INTRO, PicturePack.TRAYS) + byPack.keys).distinct().mapNotNull { id ->
            byPack[id]?.let { PicturePack(id, it, web.filterValues { picture -> picture.product == id }) }
        }
    }

    /** Width divided by height, of an official or of a web picture. */
    fun ratio(id: String): Float? {
        pictures[id]?.let { area ->
            val (width, height) = documents[area.doc].size
            return ((area.at[2] - area.at[0]) * width / ((area.at[3] - area.at[1]) * height)).toFloat()
        }
        return web[id]?.let { it.size[0].toFloat() / it.size[1] }
    }
}

/** Pictures that are chosen together. [id] is a product, or one of the two below. [web] are the pictures of the community for it. */
data class PicturePack(val id: String, val documents: List<PictureDocument>, val web: Map<String, WebPicture>) {
    companion object {
        /** The booklet with the Introduction Scenario. Its examples explain many rules. */
        const val INTRO = "intro"

        /** The trays for the models, which are sold with the big storage boxes. */
        const val TRAYS = "trays"
    }
}

/** The base game. */
const val CORE = "core"

/**
 * An official PDF with pictures. [size] is the size of its pages in points, [bytes] the size of the download, [count] and [cached]
 * the number of pictures and about how many bytes they take on the device.
 */
@Serializable
data class PictureDocument(
    val id: String,
    val product: String,
    val url: String,
    val bytes: Long,
    val sha256: String,
    val pages: Int,
    val size: List<Double>,
    val count: Int,
    val cached: Long,
)

/**
 * A rectangle on a page. [page] counts from zero, as PdfRenderer does; the printed page number is one higher. [at] is left, top,
 * right, bottom in 1/10000 of the page, from its upper left corner. [scale] is in pixels per point. [print] is a coarse
 * fingerprint, which tells whether the page still shows the same.
 */
@Serializable
data class PictureArea(
    val doc: Int,
    val page: Int,
    val at: List<Int>,
    val shape: PictureShape = PictureShape.RECT,
    val scale: Double = PAGE_SCALE,
    val print: String,
) {
    companion object {
        /** Pictures of cards lie in the documents with at most 2.1 pixels per point, so this loses nothing. */
        const val PAGE_SCALE = 2.5
        const val WHOLE = 10_000
    }
}

/** A site of the community with pictures that the official documents lack. [note] says whose they are and on what terms. */
@Serializable
data class PictureSite(val id: String, val name: String, val home: String, val files: String, val checked: String, val note: LText)

@Serializable
data class WebPicture(val site: Int, val file: String, val product: String, val bytes: Long, val size: List<Int>, val print: String)

/** A picture of an official document that explains something. */
@Serializable
data class Figure(val pic: String, val title: LText)

// ---------------------------------------------------------------------------------------------- maps of the scenarios

/**
 * The map of a scenario for some numbers of [players], as drawn on the printed [page]. Lengths are in field radii: a field is a
 * hexagon standing on a corner, a tile is one field with its six neighbours. [pic] is the official drawing.
 */
@Serializable
data class ScenarioMap(
    val players: List<Int>,
    val page: Int,
    val width: Float,
    val height: Float,
    val tiles: List<DrawnTile>,
    val marks: List<MapMark> = emptyList(),
    val zones: List<MapZone> = emptyList(),
    val note: LText? = null,
    val pic: String,
)

/**
 * A tile of a map. [at] is its middle, [back] its kind as on the back: "I", "II-III", "IV-V", "VI-VII", with "/sea" or
 * "/subterranean" when it is one of these. [up] tiles are laid out face up, [ids] are the tiles that the book names for this place.
 * [turn] is only set when the book prints the tile turned (degrees clockwise). [pale] tiles are not there from the start.
 */
@Serializable
data class DrawnTile(
    val at: List<Float>,
    val back: String,
    val up: Boolean = false,
    val ids: List<String> = emptyList(),
    val turn: Int = 0,
    val zone: Int? = null,
    val pale: Boolean = false,
) {
    /** "I", "II-III", "IV-V" or "VI-VII". */
    val levels: String get() = back.substringBefore('/')

    /** "sea", "subterranean" or null for the usual surface tiles. */
    val layer: String? get() = back.substringAfter('/', "").ifEmpty { null }
}

/** The back of a tile as the maps write it, for example "IV-V/sea". */
val MapTile.drawnBack: String
    get() = when (kind) {
        "sea-near" -> "IV-V/sea"
        "sea-center" -> "VI-VII/sea"
        "subterranean-near" -> "IV-V/subterranean"
        "subterranean-center" -> "VI-VII/subterranean"
        else -> back
    }

@Serializable
enum class MarkKind {
    @SerialName("hero") HERO,
    @SerialName("blocked") BLOCKED,
    @SerialName("gate") GATE,
    @SerialName("whirlpool") WHIRLPOOL,
    @SerialName("monolith-one") MONOLITH_ONE,
    @SerialName("monolith-two") MONOLITH_TWO,
    @SerialName("monolith-entry") MONOLITH_ENTRY,
    @SerialName("monolith-exit") MONOLITH_EXIT,
}

/** A token on the map. [at] holds one place, or both ends of a Subterranean Gate. */
@Serializable
data class MapMark(val kind: MarkKind, val at: List<List<Float>>, val label: String? = null)

/** Tiles that belong together, for example the area of a team. [color] is the colour in the drawing of the book. */
@Serializable
data class MapZone(val color: String, val name: LText)
