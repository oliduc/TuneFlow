package com.tuneflow.core.design

import coil.ImageLoader
import coil.decode.Decoder
import coil.fetch.SourceResult
import coil.request.Options
import okio.BufferedSource
import java.io.IOException

/**
 * The pictures Navidrome sends in place of a missing cover or artist photo, known by their size and
 * their SHA-256.
 */
private val SERVER_PLACEHOLDERS =
    mapOf(
        // Album, Navidrome 0.55 and later.
        69228L to "273a4dbd61dfbb0a12d5d8ffe780eb7a3d4d000bc9771c5411cc70ae4dfa8a1f",
        // Album, Navidrome 0.54.
        17464L to "b502979c464ab7a61f79bfd820e23b8dc3eeb36034b0722f7588972fd9fa7392",
        // Artist.
        546L to "521259c652af6d43cb124876106258d93b6b6f7fbe7ad2c73e8345875afe4dcf",
    )

/** Whether [source] holds one of those pictures. Reads ahead without consuming anything. */
internal fun isServerPlaceholder(source: BufferedSource): Boolean =
    SERVER_PLACEHOLDERS.any { (size, sha256) ->
        val ahead = source.peek()
        ahead.request(size) && !ahead.request(size + 1) && ahead.buffer.sha256().hex() == sha256
    }

/** Refuses to show the placeholder of the server, so that the one of the application takes its place. */
internal object ServerPlaceholderRefusal : Decoder.Factory {
    override fun create(
        result: SourceResult,
        options: Options,
        imageLoader: ImageLoader,
    ): Decoder? =
        if (isServerPlaceholder(result.source.source())) {
            Decoder { throw IOException("The server has no picture") }
        } else {
            null
        }
}
