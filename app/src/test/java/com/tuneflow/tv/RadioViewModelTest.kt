package com.tuneflow.tv

import com.tuneflow.core.network.radio.RadioDirectory
import com.tuneflow.core.network.radio.RadioFilter
import com.tuneflow.core.network.radio.RadioFilterValue
import com.tuneflow.core.network.radio.RadioSearch
import com.tuneflow.core.network.radio.RadioStation
import com.tuneflow.core.network.radio.RadioStations
import com.tuneflow.core.network.radio.radioStream
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class RadioViewModelTest {
    private class MemoryStations : RadioStations {
        override val stations = MutableStateFlow(emptyList<RadioStation>())

        override suspend fun change(transform: (List<RadioStation>) -> List<RadioStation>) {
            stations.value = transform(stations.value)
        }
    }

    private object OfflineDirectory : RadioDirectory {
        override suspend fun search(search: RadioSearch): List<RadioStation> = throw IOException("offline")

        override suspend fun values(filter: RadioFilter): List<RadioFilterValue> = throw IOException("offline")

        override suspend fun findLogo(station: RadioStation): String = "https://a/logo.png"

        override suspend fun reportListen(directoryId: String) = Unit
    }

    @Test
    fun `an added radio is listed once and receives its picture`() =
        runTest(UnconfinedTestDispatcher()) {
            val station = RadioStation("a", "A", listOf(radioStream("https://a/stream")))
            val viewModel =
                RadioViewModel(
                    store = MemoryStations(),
                    directory = OfflineDirectory,
                    readAddress = { _, _ -> listOf(station) },
                    scopeOverride = backgroundScope,
                )

            viewModel.openAddition()
            viewModel.addAddress("https://a/stream", "")
            viewModel.openAddition()
            viewModel.addAddress("https://a/stream", "")

            val state = viewModel.uiState.value
            assertEquals(listOf("https://a/logo.png"), state.stations.map { it.logoUrl })
            assertEquals(0, state.addedCount)
        }

    @Test
    fun `an unreachable directory is reported`() =
        runTest(UnconfinedTestDispatcher()) {
            val viewModel = RadioViewModel(MemoryStations(), OfflineDirectory, scopeOverride = backgroundScope)

            viewModel.selectTab(RadioTab.Explore)

            assertTrue(viewModel.uiState.value.searchFailed)
        }
}
