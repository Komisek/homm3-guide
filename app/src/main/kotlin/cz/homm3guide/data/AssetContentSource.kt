// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.data

import android.content.res.AssetManager
import cz.homm3guide.content.ContentSource

/** Reads the generated content files that are bundled with the app. */
class AssetContentSource(private val assets: AssetManager) : ContentSource {
    override fun read(name: String): String = assets.open("content/$name").bufferedReader().use { it.readText() }
}
