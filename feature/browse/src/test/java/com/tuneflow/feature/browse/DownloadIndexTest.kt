package com.tuneflow.feature.browse

import com.tuneflow.core.network.TrackSummary
import com.tuneflow.feature.browse.downloads.DownloadIndex
import com.tuneflow.feature.browse.downloads.DownloadState
import com.tuneflow.feature.browse.downloads.downloadedAlbums
import com.tuneflow.feature.browse.downloads.toDownloadEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class DownloadIndexTest {
    @get:Rule
    val folder = TemporaryFolder()

    private fun entry(
        id: String,
        order: Int,
    ) = TrackSummary(
        id = id,
        title = "Title $id",
        artist = "Artist",
        album = "Album",
        durationSec = 60,
        coverArtId = "cover",
        suffix = "flac",
        albumId = "album",
    ).toDownloadEntry(account = "account", order = order, compressed = false)

    @Test
    fun theListIsFoundAgainAfterARestart() {
        val first = DownloadIndex(folder.root)
        first.add(listOf(entry("b", 1), entry("a", 0)))
        first.update(entry("a", 0).key) { it.copy(state = DownloadState.Done) }

        val albums = downloadedAlbums(DownloadIndex(folder.root).entries.value, "account")

        assertEquals(listOf("a", "b"), albums.single().entries.map { it.trackId })
        assertEquals(DownloadState.Done, albums.single().entries.first().state)
    }

    @Test
    fun removingATrackDeletesItsFile() {
        val index = DownloadIndex(folder.root)
        val kept = entry("a", 0)
        index.add(listOf(kept))
        val audio = index.audioFile(kept).apply { writeText("music") }

        index.remove(setOf(kept.key))

        assertFalse(audio.exists())
        assertEquals(0, index.entries.value.size)
    }
}
