@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)

package com.tuneflow.feature.browse

import com.tuneflow.core.network.AlbumDto
import com.tuneflow.core.network.NavidromeClient
import com.tuneflow.core.network.NavidromeClientProvider
import com.tuneflow.core.network.NetworkResult
import com.tuneflow.core.network.SessionData
import com.tuneflow.core.network.SessionProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class AlbumsViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val requests = mutableListOf<String>()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun firstLoad_listsNewestYearFirst() =
        runTest(dispatcher) {
            val viewModel = AlbumsViewModel(repository())
            advanceUntilIdle()

            assertEquals(listOf("byYear:9999-0:0"), requests)
            assertEquals(AlbumSort.YEAR_NEWEST, viewModel.uiState.value.sort)
            assertEquals(1999, viewModel.uiState.value.items.single().year)
        }

    @Test
    fun selectSort_reloadsAndRemembersChoice() =
        runTest(dispatcher) {
            val store = InMemoryAlbumSortStore()
            val viewModel = AlbumsViewModel(repository(), store)
            advanceUntilIdle()
            requests.clear()

            viewModel.selectSort(AlbumSort.ARTIST)
            advanceUntilIdle()

            assertEquals(listOf("alphabeticalByArtist:0"), requests)
            assertEquals(AlbumSort.ARTIST, viewModel.uiState.value.sort)
            assertEquals(AlbumSort.ARTIST, store.load())
        }

    @Test
    fun savedSort_isUsedOnFirstLoad() =
        runTest(dispatcher) {
            AlbumsViewModel(repository(), InMemoryAlbumSortStore(AlbumSort.YEAR_OLDEST))
            advanceUntilIdle()

            assertEquals(listOf("byYear:0-9999:0"), requests)
        }

    @Test
    fun eachSort_asksServerForMatchingList() =
        runTest(dispatcher) {
            val repository = repository()

            AlbumSort.entries.forEach { repository.getSortedAlbums(it, size = 30, offset = 0) }

            assertEquals(
                listOf(
                    "newest:0",
                    "alphabeticalByName:0",
                    "alphabeticalByArtist:0",
                    "byYear:9999-0:0",
                    "byYear:0-9999:0",
                    "frequent:0",
                    "recent:0",
                ),
                requests,
            )
        }

    private fun repository() =
        BrowseRepository(
            sessionProvider = SessionProvider { SessionData("https://demo", "u", "t", "s") },
            clientProvider =
                NavidromeClientProvider {
                    object : NavidromeClient(it) {
                        override suspend fun getAlbums(
                            type: String,
                            size: Int,
                            offset: Int,
                        ): NetworkResult<List<AlbumDto>> {
                            requests += "$type:$offset"
                            return albums()
                        }

                        override suspend fun getAlbums(
                            size: Int,
                            offset: Int,
                        ): NetworkResult<List<AlbumDto>> = getAlbums("newest", size, offset)

                        override suspend fun getAlbumsByYear(
                            fromYear: Int,
                            toYear: Int,
                            size: Int,
                            offset: Int,
                        ): NetworkResult<List<AlbumDto>> {
                            requests += "byYear:$fromYear-$toYear:$offset"
                            return albums()
                        }
                    }
                },
        )

    private fun albums(): NetworkResult<List<AlbumDto>> =
        NetworkResult.Success(listOf(AlbumDto(id = "a1", name = "Album", artist = "Artist", year = 1999)))
}
