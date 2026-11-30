package com.tuneflow.tv

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuneflow.core.network.radio.RADIO_LOGO_VERSION
import com.tuneflow.core.network.radio.RadioAddressReader
import com.tuneflow.core.network.radio.RadioDirectory
import com.tuneflow.core.network.radio.RadioFilter
import com.tuneflow.core.network.radio.RadioFilterValue
import com.tuneflow.core.network.radio.RadioListParser
import com.tuneflow.core.network.radio.RadioSearch
import com.tuneflow.core.network.radio.RadioStation
import com.tuneflow.core.network.radio.RadioStationList
import com.tuneflow.core.network.radio.RadioStations
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

internal enum class RadioTab { Mine, Explore }

/** The choice among the countries, languages or genres of the directory. */
internal data class RadioFilterPicker(
    val filter: RadioFilter,
    val values: List<RadioFilterValue> = emptyList(),
    val loading: Boolean = true,
    val failed: Boolean = false,
)

internal data class RadioAddition(
    val busy: Boolean = false,
    val error: String? = null,
)

internal data class RadioUiState(
    val tab: RadioTab = RadioTab.Mine,
    val organising: Boolean = false,
    val loaded: Boolean = false,
    val stations: List<RadioStation> = emptyList(),
    val search: RadioSearch = RadioSearch(),
    val results: List<RadioStation> = emptyList(),
    val searching: Boolean = false,
    val searchFailed: Boolean = false,
    val picker: RadioFilterPicker? = null,
    /** The window where an address is typed; null while closed. */
    val addition: RadioAddition? = null,
    /** How many stations the last addition or import brought. */
    val addedCount: Int? = null,
    val importFailed: Boolean = false,
    /** Why the last import from the server brought nothing. */
    val serverNotice: String? = null,
)

internal class RadioViewModel(
    private val store: RadioStations,
    private val directory: RadioDirectory,
    private val readAddress: suspend (String, String) -> List<RadioStation> = RadioAddressReader()::read,
    countryCode: String = "",
    private val scopeOverride: CoroutineScope? = null,
    /** The stations listed on the music server; throws [IOException] when it does not answer. */
    private val serverStations: (suspend () -> List<RadioStation>)? = null,
) : ViewModel() {
    val hasServer: Boolean get() = serverStations != null
    private val _uiState = MutableStateFlow(RadioUiState(search = RadioSearch(countryCode = countryCode)))
    val uiState: StateFlow<RadioUiState> = _uiState.asStateFlow()
    private val scope get() = scopeOverride ?: viewModelScope
    private var searchJob: Job? = null
    private var pickerJob: Job? = null
    private var additionJob: Job? = null
    private var searched = false
    private val logosAsked = mutableSetOf<String>()

    init {
        scope.launch {
            store.stations.collect { stations ->
                // With nothing left to organise, the page goes back to its welcome.
                _uiState.update {
                    it.copy(loaded = true, stations = stations, organising = it.organising && stations.isNotEmpty())
                }
                findMissingLogos(stations)
            }
        }
    }

    fun selectTab(tab: RadioTab) {
        _uiState.update {
            it.copy(tab = tab, organising = false, addedCount = null, importFailed = false, serverNotice = null)
        }
        if (tab == RadioTab.Explore && !searched) search(_uiState.value.search)
    }

    fun setOrganising(organising: Boolean) {
        _uiState.update {
            it.copy(organising = organising, addedCount = null, importFailed = false, serverNotice = null)
        }
    }

    fun search(search: RadioSearch) {
        searched = true
        searchJob?.cancel()
        _uiState.update { it.copy(search = search, results = emptyList(), searching = true, searchFailed = false) }
        searchJob =
            scope.launch {
                try {
                    val results = directory.search(search)
                    _uiState.update { it.copy(results = results, searching = false) }
                } catch (_: IOException) {
                    _uiState.update { it.copy(searching = false, searchFailed = true) }
                }
            }
    }

    fun openPicker(filter: RadioFilter) {
        pickerJob?.cancel()
        _uiState.update { it.copy(picker = RadioFilterPicker(filter)) }
        pickerJob =
            scope.launch {
                val picker =
                    try {
                        RadioFilterPicker(filter, directory.values(filter), loading = false)
                    } catch (_: IOException) {
                        RadioFilterPicker(filter, loading = false, failed = true)
                    }
                _uiState.update { it.copy(picker = picker) }
            }
    }

    fun closePicker() {
        pickerJob?.cancel()
        _uiState.update { it.copy(picker = null) }
    }

    fun choose(
        filter: RadioFilter,
        value: String,
    ) {
        closePicker()
        val current = _uiState.value.search
        search(
            when (filter) {
                RadioFilter.Country -> current.copy(countryCode = value)
                RadioFilter.Language -> current.copy(language = value)
                RadioFilter.Genre -> current.copy(genre = value)
            },
        )
    }

    /** Adds a station to the listener's own, or takes it out. */
    fun toggle(station: RadioStation) {
        change { list ->
            if (list.any { it.matches(station) }) {
                RadioStationList.remove(list, station)
            } else {
                RadioStationList.add(list, listOf(station))
            }
        }
    }

    fun remove(station: RadioStation) = change { RadioStationList.remove(it, station) }

    fun move(
        id: String,
        step: Int,
    ) = change { RadioStationList.move(it, id, step) }

    fun chooseQuality(
        id: String,
        index: Int,
    ) = change { list -> RadioStationList.update(list, id) { it.copy(preferredStream = index) } }

    fun openAddition() {
        _uiState.update { it.copy(addition = RadioAddition(), addedCount = null, importFailed = false) }
    }

    fun closeAddition() {
        additionJob?.cancel()
        _uiState.update { it.copy(addition = null) }
    }

    fun addAddress(
        address: String,
        name: String,
    ) {
        if (address.isBlank() || _uiState.value.addition?.busy == true) return
        _uiState.update { it.copy(addition = RadioAddition(busy = true)) }
        additionJob =
            scope.launch {
                try {
                    val added = addAll(readAddress(address, name))
                    _uiState.update { it.copy(addition = null, addedCount = added) }
                } catch (_: IOException) {
                    _uiState.update { it.copy(addition = RadioAddition(error = "No radio was found at this address.")) }
                }
            }
    }

    /** Adds the stations of a list read from a file. */
    fun importList(text: String) {
        val stations = RadioListParser.parse(text)
        if (stations.isEmpty()) {
            reportImportFailure()
            return
        }
        scope.launch {
            val added = addAll(stations)
            _uiState.update { it.copy(addedCount = added, importFailed = false) }
        }
    }

    fun importFromServer() {
        val read = serverStations ?: return
        _uiState.update { it.copy(addedCount = null, importFailed = false, serverNotice = null) }
        scope.launch {
            try {
                val stations = read()
                if (stations.isEmpty()) {
                    _uiState.update { it.copy(serverNotice = "The server lists no radio.") }
                } else {
                    val added = addAll(stations)
                    _uiState.update { it.copy(addedCount = added) }
                }
            } catch (_: IOException) {
                _uiState.update { it.copy(serverNotice = "The server did not answer.") }
            }
        }
    }

    fun reportImportFailure() {
        _uiState.update { it.copy(importFailed = true, addedCount = null) }
    }

    fun reportListen(station: RadioStation) {
        val id = station.directoryId ?: return
        scope.launch { directory.reportListen(id) }
    }

    private suspend fun addAll(stations: List<RadioStation>): Int {
        var added = 0
        store.change { list ->
            RadioStationList.add(list, stations).also { added = it.size - list.size }
        }
        return added
    }

    private fun change(transform: (List<RadioStation>) -> List<RadioStation>) {
        scope.launch { store.change(transform) }
    }

    /** Looks for a good picture for the stations not looked at yet, one at a time. */
    private fun findMissingLogos(stations: List<RadioStation>) {
        val missing = stations.filter { it.logoVersion < RADIO_LOGO_VERSION && logosAsked.add(it.id) }
        if (missing.isEmpty()) return
        scope.launch {
            for (station in missing) {
                val logo =
                    try {
                        directory.findLogo(station)
                    } catch (_: IOException) {
                        // Without a network, the other stations would fail the same way.
                        logosAsked.removeAll(missing.map { it.id }.toSet())
                        return@launch
                    }
                if (logo != null) {
                    store.change { list ->
                        RadioStationList.update(list, station.id) {
                            it.copy(logoUrl = logo, logoVersion = RADIO_LOGO_VERSION)
                        }
                    }
                }
            }
        }
    }
}
