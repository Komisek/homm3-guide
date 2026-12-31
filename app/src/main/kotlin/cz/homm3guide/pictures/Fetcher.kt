// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.pictures

import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlin.coroutines.coroutineContext
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Loads single files. An interrupted download goes on where it stopped, if the server still has the same file. */
class Fetcher(private val agent: String, private val isSafe: (URL) -> Boolean = { it.protocol == "https" }) {

    // The publisher's site can put visitors into a waiting room and remembers their place in it with a cookie. The cookies live as
    // long as this object and are only sent back to the host that set them.
    private val cookies = mutableMapOf<String, MutableMap<String, String>>()

    /**
     * Loads [address] into [target] and returns when the file is complete. [onProgress] gets the size of the file so far. A file that is
     * larger than [limit] bytes is not what we look for.
     *
     * @throws IOException when the connection breaks; the next call goes on from there.
     * @throws PictureTrouble when another try would not help, or when the server asks for patience.
     */
    suspend fun load(address: String, target: File, limit: Long, connector: Connector, onProgress: (Long) -> Unit) = withContext(Dispatchers.IO) {
        target.parentFile?.mkdirs()
        val mark = File(target.path + ".mark")
        var url = URL(address)
        repeat(MAX_STEPS) {
            if (!isSafe(url)) throw PictureTrouble(PictureProblem.INSECURE)
            // Only the mark of the server tells that the first part belongs to the same edition of the file.
            val start = if (mark.exists()) target.length() else 0
            val connection = connector.open(url)
            val next = connection.use(cookies[url.host]) {
                if (start > 0) {
                    connection.setRequestProperty("Range", "bytes=$start-")
                    connection.setRequestProperty("If-Range", mark.readText())
                }
                val code = connection.responseCode
                connection.remember(url.host)
                when (code) {
                    HttpURLConnection.HTTP_OK -> connection.receive(target, mark, 0, limit, onProgress)
                    HttpURLConnection.HTTP_PARTIAL -> {
                        val begins = connection.getHeaderField("Content-Range")?.substringAfter("bytes ")?.substringBefore('-')?.toLongOrNull()
                        if (begins == start) connection.receive(target, mark, start, limit, onProgress) else url.also { forget(target, mark) }
                    }
                    HTTP_RANGE -> url.also { forget(target, mark) }
                    in REDIRECTS -> URL(url, connection.getHeaderField("Location") ?: throw PictureTrouble(PictureProblem.SERVER))
                    HttpURLConnection.HTTP_NOT_FOUND, HttpURLConnection.HTTP_GONE -> throw PictureTrouble(PictureProblem.GONE)
                    else -> throw PictureTrouble(PictureProblem.SERVER, "answer $code", (connection.getHeaderField("Retry-After")?.toLongOrNull() ?: 0) * 1000)
                }
            }
            url = next ?: return@withContext
        }
        throw PictureTrouble(PictureProblem.SERVER, "too many redirects")
    }

    /** Sets up the request, and closes the connection in any case, also while it waits for data. */
    private suspend fun <T> HttpURLConnection.use(cookies: Map<String, String>?, exchange: suspend () -> T): T = coroutineScope {
        instanceFollowRedirects = false
        connectTimeout = TIMEOUT
        readTimeout = TIMEOUT
        useCaches = false
        setRequestProperty("User-Agent", agent)
        // A packed answer could not be continued in the middle.
        setRequestProperty("Accept-Encoding", "identity")
        cookies?.let { known -> setRequestProperty("Cookie", known.entries.joinToString("; ") { "${it.key}=${it.value}" }) }
        val guard = launch(start = CoroutineStart.UNDISPATCHED) {
            try {
                awaitCancellation()
            } finally {
                disconnect()
            }
        }
        try {
            exchange()
        } catch (error: IOException) {
            // Closing the connection from the outside looks like an error of the network.
            ensureActive()
            throw error
        } finally {
            guard.cancel()
        }
    }

    private fun HttpURLConnection.remember(host: String) {
        for ((name, values) in headerFields) {
            if (!"Set-Cookie".equals(name, ignoreCase = true)) continue
            for (value in values) {
                val pair = value.substringBefore(';')
                if ('=' in pair) cookies.getOrPut(host) { mutableMapOf() }[pair.substringBefore('=').trim()] = pair.substringAfter('=').trim()
            }
        }
    }

    /** Writes the answer behind the first [start] bytes. Returns null, because no other address has to be asked. */
    private suspend fun HttpURLConnection.receive(target: File, mark: File, start: Long, limit: Long, onProgress: (Long) -> Unit): URL? {
        // A waiting room or an error page, although the server says that everything is fine. What we have so far stays.
        if (contentType?.startsWith("text/") == true) throw PictureTrouble(PictureProblem.SERVER, "a web page instead of a file")
        val rest = getHeaderField("Content-Length")?.toLongOrNull()
        if (start + (rest ?: 0) > limit) throw PictureTrouble(PictureProblem.CHANGED, "too large")
        if (start == 0L) {
            forget(target, mark)
            // Marks with W/ only promise something similar, not the same bytes.
            (getHeaderField("ETag")?.takeUnless { it.startsWith("W/") } ?: getHeaderField("Last-Modified"))?.let(mark::writeText)
        }
        var size = start
        inputStream.use { input ->
            FileOutputStream(target, start > 0).use { output ->
                val buffer = ByteArray(64 * 1024)
                while (true) {
                    coroutineContext.ensureActive()
                    val count = input.read(buffer)
                    if (count < 0) break
                    size += count
                    if (size > limit) throw PictureTrouble(PictureProblem.CHANGED, "too large")
                    output.write(buffer, 0, count)
                    onProgress(size)
                }
            }
        }
        if (rest != null && size < start + rest) throw IOException("The connection broke after $size bytes")
        mark.delete()
        return null
    }

    private fun forget(target: File, mark: File) {
        target.delete()
        mark.delete()
    }

    private companion object {
        const val TIMEOUT = 20_000

        /** Redirects and fresh starts together. */
        const val MAX_STEPS = 6
        const val HTTP_RANGE = 416
        val REDIRECTS = listOf(301, 302, 303, 307, 308)
    }
}
