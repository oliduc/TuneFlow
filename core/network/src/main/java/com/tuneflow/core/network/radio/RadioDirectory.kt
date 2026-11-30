package com.tuneflow.core.network.radio

import com.google.gson.Gson
import com.google.gson.JsonParseException
import com.google.gson.annotations.SerializedName
import com.google.gson.reflect.TypeToken
import com.tuneflow.core.network.NetworkFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.net.InetAddress
import java.net.UnknownHostException

data class RadioSearch(
    val name: String = "",
    val countryCode: String = "",
    val language: String = "",
    val genre: String = "",
)

/** A country, language or genre that the directory can be narrowed to. */
data class RadioFilterValue(
    val value: String,
    val stationCount: Int,
)

enum class RadioFilter { Country, Language, Genre }

interface RadioDirectory {
    /** The most listened stations answering the search. */
    suspend fun search(search: RadioSearch): List<RadioStation>

    suspend fun values(filter: RadioFilter): List<RadioFilterValue>

    /** The best picture for the station: its own when it is good, else one found for it, if any. */
    suspend fun findLogo(station: RadioStation): String?

    /** Tells the directory that a station is listened to, which ranks it. Failures are ignored. */
    suspend fun reportListen(directoryId: String)
}

/**
 * The public directory of radio-browser.info, run by volunteers on several servers: they are found
 * by their common name, and the next one is tried when one does not answer.
 */
class RadioBrowserDirectory internal constructor(
    private val userAgent: String,
    private val client: OkHttpClient,
    private val findServers: () -> List<HttpUrl>,
    private val logos: RadioLogoPicker = RadioLogoPicker(client, userAgent),
) : RadioDirectory {
    constructor(userAgent: String) : this(userAgent, NetworkFactory.sharedHttpClient(), { publicServers() })

    private var servers: List<HttpUrl> = emptyList()

    override suspend fun search(search: RadioSearch): List<RadioStation> =
        parseStations(
            get("json/stations/search") {
                addQueryParameter("order", "clickcount")
                addQueryParameter("reverse", "true")
                addQueryParameter("hidebroken", "true")
                addQueryParameter("limit", SEARCH_LIMIT.toString())
                if (search.name.isNotBlank()) addQueryParameter("name", search.name.trim())
                if (search.countryCode.isNotBlank()) addQueryParameter("countrycode", search.countryCode)
                if (search.language.isNotBlank()) {
                    addQueryParameter("language", search.language)
                    addQueryParameter("languageExact", "true")
                }
                if (search.genre.isNotBlank()) {
                    addQueryParameter("tag", search.genre)
                    addQueryParameter("tagExact", "true")
                }
            },
        )

    override suspend fun values(filter: RadioFilter): List<RadioFilterValue> {
        val path =
            when (filter) {
                RadioFilter.Country -> "json/countries"
                RadioFilter.Language -> "json/languages"
                RadioFilter.Genre -> "json/tags"
            }
        val body =
            get(path) {
                addQueryParameter("hidebroken", "true")
                addQueryParameter("order", "stationcount")
                addQueryParameter("reverse", "true")
                if (filter != RadioFilter.Country) addQueryParameter("limit", FILTER_LIMIT.toString())
            }
        return parseValues(body, filter)
    }

    override suspend fun findLogo(station: RadioStation): String? {
        val byAddress = parseStations(get("json/stations/byurl") { addQueryParameter("url", station.stream.url) })
        // The same name in another country would be another station.
        val byName = if (station.countryCode.isBlank()) emptyList() else findByName(station)
        val found = byAddress + byName
        return withContext(Dispatchers.IO) {
            logos.pick(
                current = station.logoUrl,
                proposed = found.mapNotNull { it.logoUrl },
                sites = listOfNotNull(station.homepage) + found.mapNotNull { it.homepage },
            )
        }
    }

    /** The entries of the directory under the same name, the most listened first. */
    private suspend fun findByName(station: RadioStation): List<RadioStation> {
        val name = comparableRadioName(station.name)
        return search(RadioSearch(name = station.name, countryCode = station.countryCode))
            .filter { comparableRadioName(it.name) == name }
    }

    override suspend fun reportListen(directoryId: String) {
        try {
            get("json/url/$directoryId") {}
        } catch (_: IOException) {
            // Only a counter: listening does not depend on it.
        }
    }

    private suspend fun get(
        path: String,
        parameters: HttpUrl.Builder.() -> Unit,
    ): String =
        withContext(Dispatchers.IO) {
            if (servers.isEmpty()) servers = findServers()
            var failure = IOException("The radio directory cannot be reached.")
            for (server in servers.take(SERVERS_TRIED)) {
                val url = server.newBuilder().addPathSegments(path).apply(parameters).build()
                val request = Request.Builder().url(url).header("User-Agent", userAgent).build()
                try {
                    client.newCall(request).execute().use { response ->
                        if (!response.isSuccessful) throw IOException("The radio directory answered ${response.code()}.")
                        return@withContext response.body()?.string().orEmpty()
                    }
                } catch (error: IOException) {
                    failure = error
                    // The next request starts with another server.
                    servers = servers.drop(1) + servers.take(1)
                }
            }
            throw failure
        }

    internal companion object {
        private const val SEARCH_LIMIT = 100
        private const val FILTER_LIMIT = 150
        private const val SERVERS_TRIED = 3
        private const val COMMON_NAME = "all.api.radio-browser.info"
        private val KNOWN_SERVERS = listOf("de1.api.radio-browser.info", "de2.api.radio-browser.info", COMMON_NAME)

        private fun publicServers(): List<HttpUrl> {
            val found =
                try {
                    InetAddress.getAllByName(COMMON_NAME)
                        .map { it.canonicalHostName }
                        .filter { it.endsWith(".api.radio-browser.info") }
                } catch (_: UnknownHostException) {
                    emptyList()
                }
            return (found.shuffled() + KNOWN_SERVERS).distinct().map { host ->
                HttpUrl.Builder().scheme("https").host(host).build()
            }
        }

        fun parseStations(body: String): List<RadioStation> =
            parseList<DirectoryStation>(body, object : TypeToken<List<DirectoryStation?>>() {})
                .mapNotNull(DirectoryStation::toStation)
                .distinctBy { it.stream.url }

        fun parseValues(
            body: String,
            filter: RadioFilter,
        ): List<RadioFilterValue> =
            parseList<DirectoryValue>(body, object : TypeToken<List<DirectoryValue?>>() {})
                .mapNotNull { entry ->
                    // A country is searched by its two letter code, the rest by name.
                    val value = if (filter == RadioFilter.Country) entry.code else entry.name
                    value?.trim()?.takeIf(String::isNotEmpty)?.let { RadioFilterValue(it, entry.stationcount ?: 0) }
                }
                .distinctBy { it.value }

        private fun <T> parseList(
            body: String,
            type: TypeToken<List<T?>>,
        ): List<T> =
            try {
                Gson().fromJson<List<T?>>(body, type.type)?.filterNotNull().orEmpty()
            } catch (error: JsonParseException) {
                throw IOException("The radio directory sent an unreadable answer.", error)
            }
    }

    private data class DirectoryStation(
        val stationuuid: String? = null,
        val name: String? = null,
        val url: String? = null,
        @SerializedName("url_resolved") val resolvedUrl: String? = null,
        val favicon: String? = null,
        val homepage: String? = null,
        val tags: String? = null,
        val countrycode: String? = null,
        val codec: String? = null,
        val bitrate: Int? = null,
        val hls: Int? = null,
    ) {
        @Suppress("CyclomaticComplexMethod")
        fun toStation(): RadioStation? {
            val address = listOfNotNull(resolvedUrl, url).firstOrNull(::isWebAddress) ?: return null
            val uuid = stationuuid?.takeIf(String::isNotBlank)
            val quality =
                listOfNotNull(
                    bitrate?.takeIf { it > 0 }?.let { "${it}k" },
                    codec?.takeIf { it.isNotBlank() && !it.equals("UNKNOWN", ignoreCase = true) },
                ).joinToString(" ")
            return RadioStation(
                id = uuid?.let { "radio:$it" } ?: radioStationId(address),
                name = name?.trim()?.takeIf(String::isNotEmpty) ?: nameFromAddress(address),
                streams = listOf(radioStream(address, quality).let { it.copy(hls = it.hls || hls == 1) }),
                description = tags.orEmpty().split(',').map(String::trim).filter(String::isNotEmpty).take(2).joinToString(", "),
                countryCode = countrycode.orEmpty().uppercase(),
                logoUrl = favicon?.trim()?.takeIf(::isWebAddress),
                directoryId = uuid,
                homepage = homepage?.trim()?.takeIf(::isWebAddress),
            )
        }
    }

    private data class DirectoryValue(
        val name: String? = null,
        @SerializedName("iso_3166_1") val isoCode: String? = null,
        val stationcount: Int? = null,
    ) {
        val code: String?
            get() = isoCode?.uppercase()
    }
}
