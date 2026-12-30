// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.content

import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.descriptors.buildClassSerialDescriptor
import kotlinx.serialization.descriptors.element
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonEncoder
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

/** The two languages of the guide. */
enum class Lang(val code: String) {
    EN("en"),
    CS("cs");

    val other: Lang get() = if (this == EN) CS else EN

    companion object {
        fun of(code: String?): Lang = if (code != null && code.lowercase().startsWith("cs")) CS else EN
    }
}

/** A text in English and, where it exists, in Czech. In the files it is a plain string while only English exists. */
@Serializable(with = LTextSerializer::class)
data class LText(val en: String, val cs: String? = null) {
    operator fun get(lang: Lang): String = if (lang == Lang.CS) cs ?: en else en

    /** True when the wanted language is missing and [get] falls back to English. */
    fun isFallback(lang: Lang): Boolean = lang == Lang.CS && cs == null

    companion object {
        /** A text that is the same in both languages, for example a name. */
        fun same(text: String) = LText(text, text)
    }
}

object LTextSerializer : KSerializer<LText> {
    override val descriptor: SerialDescriptor = buildClassSerialDescriptor("cz.homm3guide.content.LText") {
        element<String>("en")
        element<String>("cs", isOptional = true)
    }

    override fun deserialize(decoder: Decoder): LText {
        val input = decoder as? JsonDecoder ?: throw SerializationException("LText can only be read from JSON")
        return when (val element = input.decodeJsonElement()) {
            is JsonPrimitive -> LText(element.content)
            is JsonObject -> LText(
                en = element.getValue("en").jsonPrimitive.content,
                cs = element["cs"]?.jsonPrimitive?.content,
            )
            else -> throw SerializationException("Expected a text or {en, cs}")
        }
    }

    override fun serialize(encoder: Encoder, value: LText) {
        val output = encoder as? JsonEncoder ?: throw SerializationException("LText can only be written as JSON")
        val czech = value.cs
        output.encodeJsonElement(
            if (czech == null) JsonPrimitive(value.en) else buildJsonObject {
                put("en", value.en)
                put("cs", czech)
            },
        )
    }
}

/** A page reference, written as "document:page" or "document:first-last" in the files. */
@Serializable(with = CiteSerializer::class)
data class Cite(val document: String, val first: Int, val last: Int = first) {
    val pages: String get() = if (first == last) "$first" else "$first-$last"

    override fun toString(): String = "$document:$pages"

    companion object {
        fun parse(text: String): Cite {
            val document = text.substringBeforeLast(':', "")
            val pages = text.substringAfterLast(':')
            val first = pages.substringBefore('-').toIntOrNull()
            val last = pages.substringAfter('-').toIntOrNull()
            require(document.isNotEmpty() && first != null && last != null && first in 1..last) { "Bad page reference '$text'" }
            return Cite(document, first, last)
        }
    }
}

object CiteSerializer : KSerializer<Cite> {
    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor("cz.homm3guide.content.Cite", PrimitiveKind.STRING)

    override fun deserialize(decoder: Decoder): Cite = Cite.parse(decoder.decodeString())

    override fun serialize(encoder: Encoder, value: Cite) = encoder.encodeString(value.toString())
}

/** A typed link such as `article:rules/combat/attack`, `ruling:R-05`, `faq:AA-p06-02`, `location:...` or `screen:units`. */
@Serializable(with = LinkSerializer::class)
data class Link(val kind: String, val target: String) {
    override fun toString(): String = "$kind:$target"

    companion object {
        const val ARTICLE = "article"
        const val RULING = "ruling"
        const val FAQ = "faq"
        const val LOCATION = "location"
        const val SCREEN = "screen"

        fun parse(text: String): Link {
            val kind = text.substringBefore(':', "")
            require(kind.isNotEmpty() && text.length > kind.length + 1) { "Bad link '$text'" }
            return Link(kind, text.substring(kind.length + 1))
        }
    }
}

object LinkSerializer : KSerializer<Link> {
    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor("cz.homm3guide.content.Link", PrimitiveKind.STRING)

    override fun deserialize(decoder: Decoder): Link = Link.parse(decoder.decodeString())

    override fun serialize(encoder: Encoder, value: Link) = encoder.encodeString(value.toString())
}
