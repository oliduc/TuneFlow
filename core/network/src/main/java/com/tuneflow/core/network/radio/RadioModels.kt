package com.tuneflow.core.network.radio

import java.text.Normalizer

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
    /** The web site of the station, when the directory knows it. */
    val homepage: String? = null,
    /** The [RADIO_LOGO_VERSION] the picture was chosen with; zero for one never looked at. */
    val logoVersion: Int = 0,
) {
    val stream: RadioStream
        get() = streams.getOrElse(preferredStream) { streams.first() }

    /** Two stations are the same when they share an identifier or an address. */
    fun matches(other: RadioStation): Boolean = id == other.id || streams.any { mine -> other.streams.any { it.url == mine.url } }
}

private val ACCENTS = Regex("\\p{Mn}+")
private val BRACKETS = Regex("""\([^)]*\)|\[[^\]]*\]""")
private val SEPARATORS = Regex("[^\\p{L}\\p{N}]+")
private val QUALITY_WORD = Regex("hd|hq|sd|mp3|aac|hls|flac|lofi|midfi|hifi|fm|live|direct|\\d+k(b(ps)?)?")

/** A name without accents, spacing or quality: "France Info (HD)" and "franceinfo" are the same. */
fun comparableRadioName(name: String): String =
    Normalizer.normalize(name, Normalizer.Form.NFD)
        .replace(ACCENTS, "")
        .lowercase()
        .replace(BRACKETS, " ")
        .split(SEPARATORS)
        .filterNot { QUALITY_WORD.matches(it) }
        .joinToString("")

/** The identifier of a station known only by its address. */
fun radioStationId(url: String): String = "radio:url:${url.trim()}"

fun radioStream(
    url: String,
    label: String = "",
): RadioStream = RadioStream(label = label, url = url, hls = url.substringBefore('?').endsWith(".m3u8", ignoreCase = true))
