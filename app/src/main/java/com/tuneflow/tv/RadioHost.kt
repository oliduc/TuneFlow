package com.tuneflow.tv

import androidx.compose.runtime.staticCompositionLocalOf
import com.tuneflow.core.network.radio.RadioStation
import com.tuneflow.core.player.QueueItem

private const val HLS_MIME_TYPE = "application/x-mpegURL"

/** What the radio screens need from the application: their data, and a way to play. */
internal class RadioHost(
    val viewModel: RadioViewModel,
    val comfort: RadioComfort? = null,
    val play: (List<QueueItem>, Int) -> Unit,
) {
    /** Plays a station; the previous and next buttons then go through the list it was chosen from. */
    fun listen(
        stations: List<RadioStation>,
        index: Int,
        liveLabel: String,
    ) {
        val station = stations.getOrNull(index) ?: return
        play(stations.map { it.toQueueItem(liveLabel) }, index)
        viewModel.reportListen(station)
    }
}

internal val LocalRadio = staticCompositionLocalOf<RadioHost?> { null }

internal fun RadioStation.toQueueItem(liveLabel: String): QueueItem =
    QueueItem(
        id = id,
        title = name,
        artist = description.ifBlank { liveLabel },
        album = "",
        artUrl = logoUrl,
        streamUrl = stream.url,
        streamFormatLabel = "",
        streamBitrateLabel = stream.label,
        streamMimeType = HLS_MIME_TYPE.takeIf { stream.hls },
        directStreamFormatLabel = "",
        isLive = true,
    )
