package com.tuneflow.feature.playback

import com.tuneflow.core.player.QueueItem

/** The pages the player can lead to for the current song. A missing action hides its button. */
internal data class TrackLinks(
    val openAlbum: (() -> Unit)? = null,
    val openArtist: (() -> Unit)? = null,
)

internal fun trackLinks(
    item: QueueItem?,
    onOpenAlbum: (String) -> Unit,
    onOpenArtist: (String) -> Unit,
): TrackLinks {
    val albumId = linkedAlbumId(item)
    val artistId = item?.artistId?.takeIf(String::isNotBlank)
    return TrackLinks(
        openAlbum = albumId?.let { { onOpenAlbum(it) } },
        openArtist = artistId?.let { { onOpenArtist(it) } },
    )
}

/** The album of a song, unless the server only filed it under its placeholder for songs without one. */
internal fun linkedAlbumId(item: QueueItem?): String? =
    item
        ?.takeUnless { it.album.trim().trim('[', ']').equals("Unknown Album", ignoreCase = true) }
        ?.albumId
        ?.takeIf(String::isNotBlank)
