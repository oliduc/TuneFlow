package com.tuneflow.feature.browse

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuneflow.core.network.ArtistDetail
import com.tuneflow.core.network.TrackSummary
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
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
    val isCollectingTracks: Boolean = false,
    val shuffleFailed: Boolean = false,
)

private const val ALBUMS_READ_AT_ONCE = 4

class ArtistDetailViewModel(private val repository: BrowseRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(ArtistDetailUiState())
    val uiState: StateFlow<ArtistDetailUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    private var shuffleJob: Job? = null

    fun load(artistId: String) {
        loadJob?.cancel()
        shuffleJob?.cancel()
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

    /** Gathers the songs of every album of the artist, then hands them over once. */
    fun collectAllTracks(onCollected: (List<TrackSummary>) -> Unit) {
        val artist = _uiState.value.artist ?: return
        if (_uiState.value.isCollectingTracks) return
        _uiState.update { it.copy(isCollectingTracks = true, shuffleFailed = false) }
        shuffleJob =
            viewModelScope.launch {
                val results =
                    artist.albums.chunked(ALBUMS_READ_AT_ONCE).flatMap { batch ->
                        batch.map { album -> async { repository.getAlbumDetail(album.id) } }.awaitAll()
                    }
                val tracks = results.flatMap { it.getOrNull()?.tracks.orEmpty() }.distinctBy { it.id }
                // Playing only a part of the artist would pass for all of it.
                val failed = results.any { it.isFailure } || tracks.isEmpty()
                _uiState.update { it.copy(isCollectingTracks = false, shuffleFailed = failed) }
                if (!failed) onCollected(tracks)
            }
    }

    /** Music must not start after the page of the artist has been left. */
    fun cancelCollecting() {
        shuffleJob?.cancel()
        _uiState.update { it.copy(isCollectingTracks = false) }
    }

    /** The server has no list of an artist's tracks: they are searched by name. */
    private suspend fun findTracks(artist: ArtistDetail): Result<List<TrackSummary>> =
        repository.search(artist.name).map { found ->
            found.tracks.filter { it.artistId == artist.id || it.artist.equals(artist.name, ignoreCase = true) }
        }
}
