// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.pictures

import android.util.AtomicFile
import java.io.File
import java.io.IOException
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

/** Why a document or a group of pictures could not be loaded. After a [isPassing] problem another try can help. */
@Serializable
enum class PictureProblem(val isPassing: Boolean = false) {
    /** The connection broke again and again. */
    CONNECTION(true),

    /** The server is busy or does not work. */
    SERVER(true),

    /** There is nothing at this address any more. */
    GONE,

    /** The publisher offers another edition, in which other things lie at the known places. */
    CHANGED,

    /** The file is damaged, or this device cannot draw it. */
    BROKEN,
    NO_SPACE,

    /** The server wanted to send us to an address without encryption. */
    INSECURE,

    /** An error that nobody has thought of. */
    UNEXPECTED,
}

class PictureTrouble(val problem: PictureProblem, detail: String = "", /** Milliseconds that the server asks to wait. */ val wait: Long = 0) : Exception("$problem $detail")

/**
 * What the user wants to have. It lies in a file next to the pictures, so that a download goes on after a restart. Like the
 * pictures it is not part of any backup: on a new device the user is asked again.
 */
@Serializable
data class PictureOrder(
    /** All packs that were ever asked for and not deleted since, see [cz.homm3guide.content.PictureBook.packs]. */
    val packs: Set<String> = emptySet(),
    /** The ones that are loaded now. Empty when the download is finished, stopped, or ended with a problem. */
    val running: Set<String> = emptySet(),
    /** With the pictures of the community. */
    val withWeb: Boolean = true,
    /** The card about the pictures was used or closed. */
    val wasAsked: Boolean = false,
    /** What went wrong the last time, by document or group of pictures. */
    val problems: Map<String, PictureProblem> = emptyMap(),
    /** Pictures that a new edition of a document does not show at the known place. They are left out. */
    val refused: Set<String> = emptySet(),
    /** The version of the content that [refused] belongs to. */
    val version: String = "",
) {
    /** True while the download runs or waits. */
    val isActive: Boolean get() = running.isNotEmpty()
}

/** Keeps the [PictureOrder] in a file. */
class PictureOrderFile(file: File) {
    private val file = AtomicFile(file)

    fun read(): PictureOrder = try {
        JSON.decodeFromString(PictureOrder.serializer(), file.readFully().decodeToString())
    } catch (_: IOException) {
        PictureOrder()
    } catch (_: SerializationException) {
        PictureOrder()
    } catch (_: IllegalArgumentException) {
        PictureOrder()
    }

    /** A full storage only costs the memory of the order, so it is no reason to complain. */
    fun write(order: PictureOrder) {
        file.baseFile.parentFile?.mkdirs()
        val output = try {
            file.startWrite()
        } catch (_: IOException) {
            return
        }
        try {
            output.write(JSON.encodeToString(PictureOrder.serializer(), order).encodeToByteArray())
            file.finishWrite(output)
        } catch (_: IOException) {
            file.failWrite(output)
        }
    }

    private companion object {
        val JSON = Json { ignoreUnknownKeys = true }
    }
}

/** What the download does at the moment. */
sealed interface PictureStep {
    /** The document (its id), or the product whose pictures come from the community. Null while there is nothing to name. */
    val item: String?

    /** For a network that may be used. */
    data class Waiting(override val item: String? = null) : PictureStep

    /** The server needs a rest before the next try. */
    data class Resting(override val item: String?) : PictureStep
    data class Loading(override val item: String?, val loaded: Long, val total: Long) : PictureStep

    /** Cutting the pictures out of a document. */
    data class Cutting(override val item: String?, val done: Int, val total: Int) : PictureStep
}

data class PictureStatus(
    val order: PictureOrder = PictureOrder(),
    /** Null when nothing is going on. */
    val step: PictureStep? = null,
    /** How much of the whole order is done, from 0 to 1. */
    val fraction: Float = 0f,
)
