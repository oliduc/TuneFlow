package com.tuneflow.core.network.radio

/** One of the addresses a station is broadcast at. */
data class RadioStream(
    val label: String,
    val url: String,
    val hls: Boolean = false,
)

data class RadioStation(
    val id: String,
    val name: String,
    val streams: List<RadioStream>,
    val description: String = "",
    val countryCode: String = "",
    val logoUrl: String? = null,
    /** The address chosen by the listener, as a position in [streams]. */
    val preferredStream: Int = 0,
    /** The identifier of the station in the public directory, when it comes from it. */
    val directoryId: String? = null,
) {
    val stream: RadioStream
        get() = streams.getOrElse(preferredStream) { streams.first() }

    /** Two stations are the same when they share an identifier or an address. */
    fun matches(other: RadioStation): Boolean =
        id == other.id || streams.any { mine -> other.streams.any { it.url == mine.url } }
}

/** The identifier of a station known only by its address. */
fun radioStationId(url: String): String = "radio:url:${url.trim()}"

fun radioStream(
    url: String,
    label: String = "",
): RadioStream = RadioStream(label = label, url = url, hls = url.substringBefore('?').endsWith(".m3u8", ignoreCase = true))
