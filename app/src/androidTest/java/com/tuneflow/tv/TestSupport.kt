package com.tuneflow.tv

import androidx.test.platform.app.InstrumentationRegistry
import com.tuneflow.core.network.AlbumDto
import com.tuneflow.core.network.NavidromeClient
import com.tuneflow.core.network.NavidromeClientProvider
import com.tuneflow.core.network.NetworkResult
import com.tuneflow.core.network.SessionData
import com.tuneflow.core.network.SessionProvider
import com.tuneflow.feature.browse.AlbumSortStore
import com.tuneflow.feature.browse.AlbumsViewModel
import com.tuneflow.feature.browse.BrowseRepository
import com.tuneflow.feature.browse.InMemoryAlbumSortStore
import java.io.FileInputStream

private const val SCREENSHOT_DIR = "/data/local/tmp/tuneflow-shots"

/** Saves what the screen shows; scripts/run-ui-tests.sh collects the files. */
internal fun saveScreenshot(name: String) {
    shell("mkdir -p $SCREENSHOT_DIR")
    shell("screencap -p $SCREENSHOT_DIR/$name.png")
}

private fun shell(command: String) {
    val automation = InstrumentationRegistry.getInstrumentation().uiAutomation
    // Reading the output to its end waits for the command to finish.
    automation.executeShellCommand(command).use { descriptor ->
        FileInputStream(descriptor.fileDescriptor).use { it.readBytes() }
    }
}

/** An Albums view model fed with made-up albums. */
internal fun albumsViewModel(
    store: AlbumSortStore = InMemoryAlbumSortStore(),
    serverError: String? = null,
) = AlbumsViewModel(
    BrowseRepository(
        sessionProvider = SessionProvider { SessionData("https://demo.invalid", "demo", "token", "salt") },
        clientProvider = NavidromeClientProvider { FakeAlbumsClient(it, serverError) },
    ),
    store,
)

/** Answers like a server holding six albums, listed here from the latest added to the earliest. */
private class FakeAlbumsClient(
    session: SessionData,
    private val serverError: String?,
) : NavidromeClient(session) {
    private val albums =
        listOf(
            AlbumDto(id = "Echo", name = "Echo", artist = "Chloé", year = 2011),
            AlbumDto(id = "Bravo", name = "Bravo", artist = "Emma", year = 1975),
            AlbumDto(id = "Delta", name = "Delta", artist = "Bruno", year = 2024),
            AlbumDto(id = "Alpha", name = "Alpha", artist = "Diane", year = 2018),
            AlbumDto(id = "Foxtrot", name = "Foxtrot", artist = "Alice", year = 1989),
            AlbumDto(id = "Charlie", name = "Charlie", artist = "Alice", year = 2003),
        )

    override suspend fun getAlbums(
        type: String,
        size: Int,
        offset: Int,
    ): NetworkResult<List<AlbumDto>> =
        page(
            when (type) {
                "alphabeticalByName" -> albums.sortedBy { it.name }
                "alphabeticalByArtist" -> albums.sortedWith(compareBy({ it.artist }, { it.name }))
                else -> albums
            },
            size,
            offset,
        )

    override suspend fun getAlbums(
        size: Int,
        offset: Int,
    ): NetworkResult<List<AlbumDto>> = page(albums, size, offset)

    override suspend fun getAlbumsByYear(
        fromYear: Int,
        toYear: Int,
        size: Int,
        offset: Int,
    ): NetworkResult<List<AlbumDto>> {
        val ascending = albums.sortedBy { it.year }
        return page(if (fromYear > toYear) ascending.reversed() else ascending, size, offset)
    }

    private fun page(
        sorted: List<AlbumDto>,
        size: Int,
        offset: Int,
    ): NetworkResult<List<AlbumDto>> =
        if (serverError != null) {
            NetworkResult.Error(serverError)
        } else {
            NetworkResult.Success(sorted.drop(offset).take(size))
        }
}
