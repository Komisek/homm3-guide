// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.data

import android.content.res.AssetManager

/** The licence texts in the app. The build copies the first two from the root of the repository. */
enum class LegalText(val file: String) { MIT("LICENSE.txt"), NOTICE("NOTICE.txt"), APACHE("Apache-2.0.txt") }

/** A library that is part of the app. */
data class Library(val group: String, val module: String, val version: String)

class LegalTexts(private val assets: AssetManager) {

    /** The text in paragraphs. The files break their lines for a wide screen; a phone does that itself. */
    fun paragraphs(text: LegalText): List<String> =
        read(text.file).trim().split(EMPTY_LINE).map { paragraph -> paragraph.lines().joinToString(" ") { it.trim() } }

    /** The list that the build has written, see "LegalAssets" in app/build.gradle.kts. */
    fun libraries(): List<Library> = read("libraries.txt").lines().map { it.split(':') }.filter { it.size == 3 }.map { (group, module, version) -> Library(group, module, version) }

    private fun read(name: String): String = assets.open("legal/$name").bufferedReader().use { it.readText() }

    private companion object {
        val EMPTY_LINE = Regex("\\n[ \\t]*\\n\\s*")
    }
}
