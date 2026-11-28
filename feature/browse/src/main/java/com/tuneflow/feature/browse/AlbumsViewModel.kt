package com.tuneflow.feature.browse

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuneflow.core.network.AlbumSummary
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AlbumsUiState(
    val items: List<AlbumSummary> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val hasMore: Boolean = true,
    val error: String? = null,
    val sort: AlbumSort = AlbumSort.DEFAULT,
)

class AlbumsViewModel(
    private val repository: BrowseRepository,
    private val sortStore: AlbumSortStore = InMemoryAlbumSortStore(),
) : ViewModel() {
    private val pageSize = 30
    private var offset = 0
    private var loadJob: Job? = null

    private val _uiState = MutableStateFlow(AlbumsUiState(sort = sortStore.load()))
    val uiState: StateFlow<AlbumsUiState> = _uiState.asStateFlow()

    init {
        loadInitial()
    }

    fun selectSort(sort: AlbumSort) {
        if (sort == _uiState.value.sort) return
        sortStore.save(sort)
        _uiState.update { it.copy(sort = sort) }
        loadInitial()
    }

    fun loadInitial() {
        // A page still loading for the previous order must not reach the new list.
        loadJob?.cancel()
        offset = 0
        val sort = _uiState.value.sort
        _uiState.value = AlbumsUiState(isLoading = true, sort = sort)
        loadJob =
            viewModelScope.launch {
                val result = repository.getSortedAlbums(sort, pageSize, offset)
                ensureActive()
                val albums = result.getOrNull().orEmpty()
                offset = albums.size
                _uiState.update {
                    if (result.isSuccess) {
                        it.copy(
                            items = albums.distinctBy { album -> album.id },
                            isLoading = false,
                            hasMore = albums.size == pageSize,
                            error = null,
                        )
                    } else {
                        it.copy(isLoading = false, error = result.exceptionOrNull()?.message)
                    }
                }
            }
    }

    fun loadMore() {
        val current = _uiState.value
        if (current.isLoading || current.isLoadingMore || !current.hasMore) return

        _uiState.update { it.copy(isLoadingMore = true) }
        loadJob =
            viewModelScope.launch {
                val result = repository.getSortedAlbums(current.sort, pageSize, offset)
                ensureActive()
                val next = result.getOrNull().orEmpty()
                offset += next.size
                _uiState.update {
                    if (result.isSuccess) {
                        // Albums sharing a year can move between two pages; list each one once.
                        val items = (it.items + next).distinctBy { album -> album.id }
                        it.copy(
                            items = items,
                            isLoadingMore = false,
                            hasMore = next.size == pageSize && items.size > it.items.size,
                            error = null,
                        )
                    } else {
                        it.copy(isLoadingMore = false, error = result.exceptionOrNull()?.message)
                    }
                }
            }
    }
}
