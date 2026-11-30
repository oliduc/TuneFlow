package com.tuneflow.feature.browse

import com.tuneflow.core.network.AlbumDetailDto
import com.tuneflow.core.network.AlbumDto
import com.tuneflow.core.network.ArtistDetailDto
import com.tuneflow.core.network.NavidromeClient
import com.tuneflow.core.network.NavidromeClientProvider
import com.tuneflow.core.network.NetworkResult
import com.tuneflow.core.network.SearchResult3Dto
import com.tuneflow.core.network.SessionData
import com.tuneflow.core.network.SessionProvider
import com.tuneflow.core.network.SongDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ArtistDetailViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun anArtistWithoutAlbumShowsTheirOwnTracks() =
        runTest(dispatcher) {
            val songs =
                listOf(
                    SongDto("by-id", "One", artist = "Guest & Friends", artistId = "guest"),
                    SongDto("by-name", "Two", artist = "GUEST"),
                    SongDto("other", "Three", artist = "Someone", artistId = "someone"),
                )
            val viewModel = ArtistDetailViewModel(repository(songs))

            viewModel.load("guest")
            advanceUntilIdle()

            assertEquals(listOf("by-id", "by-name"), viewModel.uiState.value.tracks.map { it.id })
            assertNull(viewModel.uiState.value.error)
        }

    @Test
    fun shuffleGathersTheSongsOfEveryAlbum() =
        runTest(dispatcher) {
            val albums = (1..6).map { AlbumDto(id = "album-$it", name = "Album $it") }
            val viewModel = ArtistDetailViewModel(repository(emptyList(), albums))
            viewModel.load("guest")
            advanceUntilIdle()
            val collected = mutableListOf<String>()

            viewModel.collectAllTracks { tracks -> collected.addAll(tracks.map { it.id }) }
            advanceUntilIdle()

            assertEquals((1..6).map { "song-album-$it" }, collected)
            assertFalse(viewModel.uiState.value.isCollectingTracks)
        }

    private fun repository(
        songs: List<SongDto>,
        albums: List<AlbumDto> = emptyList(),
    ): BrowseRepository =
        BrowseRepository(
            sessionProvider = SessionProvider { SessionData("https://demo", "user", "token", "salt") },
            clientProvider =
                NavidromeClientProvider {
                    object : NavidromeClient(it) {
                        override suspend fun getArtist(artistId: String): NetworkResult<ArtistDetailDto> =
                            NetworkResult.Success(ArtistDetailDto(id = artistId, name = "Guest", album = albums))

                        override suspend fun getAlbum(albumId: String): NetworkResult<AlbumDetailDto> =
                            NetworkResult.Success(AlbumDetailDto(id = albumId, song = listOf(SongDto("song-$albumId", albumId))))

                        override suspend fun search(query: String): NetworkResult<SearchResult3Dto> =
                            NetworkResult.Success(SearchResult3Dto(song = songs))
                    }
                },
        )
}
