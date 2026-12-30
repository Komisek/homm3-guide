// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.engine

import cz.homm3guide.content.ContentRepository
import cz.homm3guide.content.FolderContentSource
import java.io.File

/** The content that is shipped in the app. */
object TestContent {
    val repository = ContentRepository(FolderContentSource(File(System.getProperty("content.dir")!!)), ContentRepository.STRICT)
}
