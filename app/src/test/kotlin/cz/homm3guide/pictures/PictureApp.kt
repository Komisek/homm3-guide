// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.pictures

import android.graphics.BitmapFactory
import cz.homm3guide.Guide
import cz.homm3guide.GuideApplication
import cz.homm3guide.content.PictureBook
import cz.homm3guide.content.PictureDocument
import java.net.URL

/**
 * The app with the real crop map, but with a publisher, a community site and a network that play along. Every picture is a grey pattern
 * with the fingerprint of the real one. Of every document only some pictures are left, so that a download takes a second.
 */
open class PictureApp : GuideApplication() {
    val publisher = FakePublisher()
    val networks = FakeNetworks(publisher.connector)

    override fun create(): Guide {
        val fetcher = { Fetcher("Test") }
        lateinit var known: PictureBook
        val tools = PictureTools(fetcher, open = { file -> FakePages(known, known.document(file.name.substringBefore('.'))!!) }, freeSpace = { Long.MAX_VALUE }, pause = {})
        return Guide(this, networks, tools) { book -> pretend(book).also { known = it } }
    }

    /** Whether the test needs the picture with this number of a document. */
    protected open fun isNeeded(number: Int): Boolean = number % 6 == 0

    /** The same book, but thinner, and its documents and web pictures have the bytes of our small files. */
    private fun pretend(book: PictureBook): PictureBook {
        val kept = book.pictures.entries.groupBy { it.value.doc }.mapValues { (_, pictures) -> pictures.filterIndexed { n, _ -> isNeeded(n) }.associate { it.key to it.value } }
        val print = Look.of(BitmapFactory.decodeByteArray(SmallBook.webFile, 0, SmallBook.webFile.size))
        for (document in book.documents) publisher.files[path(document)] = file(document)
        for (picture in book.web.values) publisher.files[URL(book.sites[picture.site].files + picture.file).path] = SmallBook.webFile
        return book.copy(
            documents = book.documents.mapIndexed { n, document -> document.copy(sha256 = sha256(file(document)), count = kept.getValue(n).size) },
            pictures = kept.values.fold(emptyMap()) { all, some -> all + some },
            web = book.web.mapValues { (_, picture) -> picture.copy(size = listOf(80, 112), print = print) },
        )
    }

    override fun onTerminate() {
        publisher.close()
        super.onTerminate()
    }

    companion object {
        fun path(document: PictureDocument): String = URL(document.url).path
        private fun file(document: PictureDocument): ByteArray = "%PDF-1.4 ${document.id} ".toByteArray() + ByteArray(20_000)
    }
}
