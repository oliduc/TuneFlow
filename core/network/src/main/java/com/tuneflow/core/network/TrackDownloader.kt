package com.tuneflow.core.network

import okhttp3.MediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

/** The bit rate asked from the server for a compressed copy. */
const val COMPRESSED_DOWNLOAD_KBPS = 320

private const val HTTP_PARTIAL = 206
private const val HTTP_RANGE_NOT_SATISFIABLE = 416
private const val BUFFER_BYTES = 64 * 1024

/** The address a track is saved from: the original file, or an MP3 copy made by the server. */
fun trackDownloadUrl(
    session: SessionData,
    trackId: String,
    compressed: Boolean,
): String {
    val format = if (compressed) "mp3&maxBitRate=$COMPRESSED_DOWNLOAD_KBPS" else "raw"
    return "${session.serverUrl}/rest/stream.view" +
        "?id=$trackId&u=${session.username}&t=${session.token}&s=${session.salt}&v=1.16.1&c=TuneFlow&f=json" +
        "&format=$format"
}

/** Saves what a server sends into a file, which only appears under its name once complete. */
class FileDownloader internal constructor(private val client: OkHttpClient) {
    constructor() : this(NetworkFactory.sharedHttpClient())

    /**
     * With [resume], what an interrupted attempt left is completed rather than fetched again.
     * Throws an [IOException] when the file could not be received whole.
     */
    fun download(
        url: String,
        target: File,
        resume: Boolean,
        isCancelled: () -> Boolean = { false },
    ) {
        val part = File(target.parentFile, "${target.name}.part")
        val kept = if (resume && part.isFile) part.length() else 0L
        val request =
            Request.Builder()
                .url(url)
                .apply { if (kept > 0L) header("Range", "bytes=$kept-") }
                .build()
        client.newCall(request).execute().use { response ->
            if (response.code() == HTTP_RANGE_NOT_SATISFIABLE) {
                part.delete()
                throw IOException("The partial file no longer matches the server")
            }
            receive(response, part, response.code() == HTTP_PARTIAL, isCancelled)
        }
        target.delete()
        if (!part.renameTo(target)) throw IOException("Could not save the file")
    }

    @Suppress("ThrowsCount")
    private fun receive(
        response: Response,
        part: File,
        append: Boolean,
        isCancelled: () -> Boolean,
    ) {
        if (!response.isSuccessful) throw IOException("HTTP ${response.code()}")
        val body = response.body() ?: throw IOException("Empty answer")
        // The server reports its errors as a document, with the status of a success.
        if (isDocument(body.contentType())) throw IOException("The server sent an error instead of the file")
        val expected = body.contentLength()
        var received = 0L
        FileOutputStream(part, append).use { output ->
            val input = body.byteStream()
            val buffer = ByteArray(BUFFER_BYTES)
            while (true) {
                if (isCancelled()) throw IOException("Download stopped")
                val count = input.read(buffer)
                if (count < 0) break
                output.write(buffer, 0, count)
                received += count
            }
        }
        if (expected >= 0L && received != expected) throw IOException("Incomplete file")
        if (part.length() == 0L) {
            part.delete()
            throw IOException("The server sent an empty file")
        }
    }

    private fun isDocument(contentType: MediaType?): Boolean {
        val type = contentType?.let { "${it.type()}/${it.subtype()}" }.orEmpty()
        return type.endsWith("json") || type.endsWith("xml") || type == "text/html"
    }
}
