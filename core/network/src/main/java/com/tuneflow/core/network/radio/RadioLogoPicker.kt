package com.tuneflow.core.network.radio

import android.graphics.BitmapFactory
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * The way pictures are chosen. A station whose picture was chosen an older way is looked at again, so
 * raise it when the way gets better.
 */
const val RADIO_LOGO_VERSION = 2

/** The side from which a picture stays sharp when a station is shown large on a phone. */
private const val SHARP_SIDE = 256
private const val MAX_RATIO = 4
private const val DIRECTORY_TRIED = 8
private const val SITES_TRIED = 2
private const val ICONS_PER_SITE = 4
private const val MAX_PICTURE_BYTES = 1_500_000L
private const val MAX_PAGE_BYTES = 400_000L
private const val TIMEOUT_SECONDS = 10L

internal data class PictureSize(
    val width: Int,
    val height: Int,
) {
    private val short: Int
        get() = minOf(width, height)

    private val long: Int
        get() = maxOf(width, height)

    /** Large enough to stay sharp, and not a banner. */
    val isGood: Boolean
        get() = short >= SHARP_SIDE && long <= short * MAX_RATIO

    val score: Int
        get() = if (long <= short * MAX_RATIO) short else short / MAX_RATIO
}

/** The size of a picture this device can show, without decoding it whole. */
private fun devicePictureSize(bytes: ByteArray): PictureSize? {
    val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
    return if (options.outWidth > 0 && options.outHeight > 0) PictureSize(options.outWidth, options.outHeight) else null
}

/** Chooses among the pictures proposed for a station one that loads and is sharp. */
internal class RadioLogoPicker(
    client: OkHttpClient,
    private val userAgent: String,
    private val measure: (ByteArray) -> PictureSize? = ::devicePictureSize,
) {
    private val client = client.newBuilder().callTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS).build()

    /**
     * The [current] picture when it is good; else the first good one among [proposed], then among the
     * icons of the [sites] of the station; else the largest that loads. Blocks the thread.
     */
    @Suppress("ReturnCount")
    fun pick(
        current: String?,
        proposed: List<String>,
        sites: List<String>,
    ): String? {
        val seen = LinkedHashMap<String, PictureSize>()

        fun firstGood(addresses: Sequence<String>): String? =
            addresses.firstOrNull { address ->
                val size = seen[address] ?: sizeOf(address)?.also { seen[address] = it }
                size?.isGood == true
            }

        firstGood(listOfNotNull(current).asSequence())?.let { return it }
        firstGood(proposed.distinct().take(DIRECTORY_TRIED).asSequence())?.let { return it }
        // A page is only read when the directory had nothing good.
        val icons = sites.distinct().take(SITES_TRIED).asSequence().flatMap { siteIcons(it).asSequence() }
        firstGood(icons)?.let { return it }
        return seen.entries.maxByOrNull { it.value.score }?.key
    }

    private fun sizeOf(address: String): PictureSize? {
        val url = HttpUrl.parse(address) ?: return null
        return read(url, MAX_PICTURE_BYTES) { bytes, _ -> measure(bytes) }
    }

    /** The icons a web page declares for itself, the best ones first. */
    private fun siteIcons(site: String): List<String> {
        val url = HttpUrl.parse(site) ?: return emptyList()
        return read(url, MAX_PAGE_BYTES) { bytes, address ->
            iconLinks(String(bytes)).mapNotNull { address.resolve(it)?.toString() }
                .plus(listOfNotNull(address.resolve("/apple-touch-icon.png")?.toString()))
                .distinct()
                .take(ICONS_PER_SITE)
        }.orEmpty()
    }

    private fun <T> read(
        url: HttpUrl,
        limit: Long,
        use: (ByteArray, HttpUrl) -> T,
    ): T? =
        try {
            val request = Request.Builder().url(url).header("User-Agent", userAgent).build()
            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) use(response.peekBody(limit).bytes(), response.request().url()) else null
            }
        } catch (_: IOException) {
            null
        }

    internal companion object {
        private val LINK = Regex("""<link\b[^>]*>""", RegexOption.IGNORE_CASE)
        private val ATTRIBUTE = Regex("""([a-zA-Z-]+)\s*=\s*["']([^"']*)["']""")

        /** The addresses of the icons of a page: those made for home screens first, then the largest. */
        fun iconLinks(page: String): List<String> =
            LINK.findAll(page)
                .map { link -> ATTRIBUTE.findAll(link.value).associate { it.groupValues[1].lowercase() to it.groupValues[2] } }
                .filter { it["rel"]?.contains("icon", ignoreCase = true) == true }
                .sortedWith(
                    compareByDescending<Map<String, String>> { it["rel"]?.startsWith("apple-touch-icon") == true }
                        .thenByDescending { it["sizes"]?.substringBefore('x')?.toIntOrNull() ?: 0 },
                )
                .mapNotNull { it["href"]?.replace("&amp;", "&")?.takeIf(String::isNotBlank) }
                .toList()
    }
}
