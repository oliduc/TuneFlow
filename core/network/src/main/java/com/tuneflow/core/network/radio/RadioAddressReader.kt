package com.tuneflow.core.network.radio

import com.tuneflow.core.network.NetworkFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import java.net.ProtocolException

/** Finds out what an address typed by the listener leads to: a stream, or a list of stations. */
class RadioAddressReader internal constructor(
    private val client: OkHttpClient,
) {
    constructor() : this(NetworkFactory.sharedHttpClient())

    /**
     * The stations at this address; a name given by the listener applies to a single one.
     * Throws [IOException] when the address does not answer or leads to nothing to listen to.
     */
    suspend fun read(
        address: String,
        name: String = "",
    ): List<RadioStation> =
        withContext(Dispatchers.IO) {
            val typed = address.trim()
            val url = if ("://" in typed) typed else "https://$typed"
            if (!isWebAddress(url)) throw IOException(NOT_A_STATION)
            val listed = fetchList(url)
            val stations = listed ?: listOf(RadioStation(radioStationId(url), nameFromAddress(url), listOf(radioStream(url))))
            if (name.isNotBlank() && stations.size == 1) listOf(stations.single().copy(name = name.trim())) else stations
        }

    /** The stations listed at the address, or null when it is itself a stream. */
    private fun fetchList(url: String): List<RadioStation>? {
        val request =
            try {
                Request.Builder().url(url).build()
            } catch (error: IllegalArgumentException) {
                throw IOException(NOT_A_STATION, error)
            }
        return try {
            client.newCall(request).execute().use(::readResponse)
        } catch (error: ProtocolException) {
            // Old SHOUTcast servers answer "ICY 200 OK", which the player understands.
            if (error.message?.contains("ICY") == true) null else throw error
        }
    }

    private fun readResponse(response: Response): List<RadioStation>? {
        if (!response.isSuccessful) throw IOException(NOT_A_STATION)
        return if (response.isStream()) null else readList(response)
    }

    private fun readList(response: Response): List<RadioStation>? {
        // Only the start is read: an unannounced stream would never end.
        val text = response.peekBody(MAX_LIST_BYTES).string()
        if ("#EXT-X-" in text) return null
        val stations = RadioListParser.parse(text)
        if (stations.isEmpty()) throw IOException(NOT_A_STATION)
        return stations
    }

    private fun Response.isStream(): Boolean {
        val type = header("Content-Type").orEmpty().lowercase()
        // Some servers send any file this way: a broadcast, unlike a small file, announces no length.
        val smallFile = type.startsWith("application/octet-stream") && (body()?.contentLength() ?: -1L) in 0L..MAX_LIST_BYTES
        val playlist = "mpegurl" in type || "scpls" in type || smallFile
        return header("icy-name") != null || (!playlist && STREAM_TYPES.any(type::startsWith))
    }

    private companion object {
        const val NOT_A_STATION = "No radio was found at this address."
        const val MAX_LIST_BYTES = 512L * 1024L
        val STREAM_TYPES = listOf("audio/", "video/", "application/ogg", "application/octet-stream")
    }
}
