// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.content

import java.io.File

/** The content that is shipped in the app, read strictly: an unknown field fails the test. */
object TestContent {
    val folder = File(System.getProperty("content.dir") ?: error("The system property content.dir is not set"))
    val repository = ContentRepository(FolderContentSource(folder), ContentRepository.STRICT)
}
