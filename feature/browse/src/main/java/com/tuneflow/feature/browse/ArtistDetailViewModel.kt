package com.tuneflow.feature.browse

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuneflow.core.network.ArtistDetail
import com.tuneflow.core.network.TrackSummary
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ArtistDetailUiState(
    val isLoading: Boolean = false,
    val artist: ArtistDetail? = null,
    val error: String? = null,
    /** Only filled for an artist without any album of their own. */
    val tracks: List<TrackSummary> = emptyList(),
)

class ArtistDetailViewModel(private val repository: BrowseRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(ArtistDetailUiState())
    val uiState: StateFlow<ArtistDetailUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    fun load(artistId: String) {
        loadJob?.cancel()
        _uiState.value = ArtistDetailUiState(isLoading = true)
        loadJob =
            viewModelScope.launch {
                val result = repository.getArtistDetail(artistId)
                val artist = result.getOrNull()
                if (artist == null) {
                    _uiState.update { it.copy(isLoading = false, error = result.exceptionOrNull()?.message) }
                    return@launch
                }
                val tracks = if (artist.albums.isEmpty()) findTracks(artist) else Result.success(emptyList())
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        artist = artist,
                        tracks = tracks.getOrDefault(emptyList()),
                        error = tracks.exceptionOrNull()?.message,
                    )
                }
            }
    }

    /** The server has no list of an artist's tracks: they are searched by name. */
    private suspend fun findTracks(artist: ArtistDetail): Result<List<TrackSummary>> =
        repository.search(artist.name).map { found ->
            found.tracks.filter { it.artistId == artist.id || it.artist.equals(artist.name, ignoreCase = true) }
        }
}
