package com.tuneflow.feature.playback

import com.tuneflow.core.player.QueueItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TrackLinksTest {
    private val song = QueueItem("1", "Sun King", "The Beatles", "Abbey Road", streamUrl = "stream")

    @Test
    fun `buttons lead to the album and the artist of the song`() {
        val opened = mutableListOf<String>()
        val links = trackLinks(song.copy(albumId = "album-1", artistId = "artist-1"), opened::add, opened::add)

        links.openAlbum?.invoke()
        links.openArtist?.invoke()

        assertEquals(listOf("album-1", "artist-1"), opened)
    }

    @Test
    fun `a song saved without identifiers has no button`() {
        val links = trackLinks(song, {}, {})

        assertNull(links.openAlbum)
        assertNull(links.openArtist)
    }

    @Test
    fun `a song without an album has no album button`() {
        assertNull(linkedAlbumId(song.copy(album = "[Unknown Album]", albumId = "album-0")))
        assertNull(linkedAlbumId(song.copy(album = "Unknown Album", albumId = "album-0")))
        assertNull(linkedAlbumId(null))
    }
}
