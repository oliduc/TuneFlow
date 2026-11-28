package com.tuneflow.feature.browse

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

    private fun repository(songs: List<SongDto>): BrowseRepository =
        BrowseRepository(
            sessionProvider = SessionProvider { SessionData("https://demo", "user", "token", "salt") },
            clientProvider =
                NavidromeClientProvider {
                    object : NavidromeClient(it) {
                        override suspend fun getArtist(artistId: String): NetworkResult<ArtistDetailDto> =
                            NetworkResult.Success(ArtistDetailDto(id = artistId, name = "Guest"))

                        override suspend fun search(query: String): NetworkResult<SearchResult3Dto> =
                            NetworkResult.Success(SearchResult3Dto(song = songs))
                    }
                },
        )
}
