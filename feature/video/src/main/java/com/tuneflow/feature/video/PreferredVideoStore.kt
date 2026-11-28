package com.tuneflow.feature.video

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class VideoHistoryEntry(
    val trackId: String,
    val provider: String,
    val videoId: String,
    val title: String,
    val publisher: String,
    val thumbnailUrl: String?,
    val durationMs: Long,
    val viewCount: Long,
    val mappingUpdatedAt: String,
    val lastPlayedAt: String,
)

sealed interface PreferredVideoLookupResult {
    data class Found(val video: VideoHistoryEntry) : PreferredVideoLookupResult

    data object Missing : PreferredVideoLookupResult

    data object BackendUnavailable : PreferredVideoLookupResult
}

data class PreferredVideoTrack(
    val trackId: String,
    val title: String,
    val artist: String,
    val durationMs: Long,
)

interface PreferredVideoStore {
    val history: StateFlow<List<VideoHistoryEntry>>

    suspend fun lookup(track: PreferredVideoTrack): PreferredVideoLookupResult

    suspend fun savePreferredVideo(
        track: PreferredVideoTrack,
        candidate: VideoCandidate,
    ): Boolean

    suspend fun markPlayed(trackId: String): Boolean

    suspend fun deletePreferredVideo(trackId: String): Boolean

    suspend fun refreshHistory(limit: Int = 0): Boolean
}

object UnavailablePreferredVideoStore : PreferredVideoStore {
    override val history: StateFlow<List<VideoHistoryEntry>> = MutableStateFlow(emptyList())

    override suspend fun lookup(track: PreferredVideoTrack) = PreferredVideoLookupResult.BackendUnavailable

    override suspend fun savePreferredVideo(
        track: PreferredVideoTrack,
        candidate: VideoCandidate,
    ) = false

    override suspend fun markPlayed(trackId: String) = false

    override suspend fun deletePreferredVideo(trackId: String) = false

    override suspend fun refreshHistory(limit: Int) = false
}

fun VideoHistoryEntry.toVideoCandidate(): VideoCandidate =
    VideoCandidate(
        videoId = videoId,
        title = title,
        publisher = publisher,
        thumbnailUrl = thumbnailUrl,
        durationMs = durationMs,
        musicCategory = true,
        viewCount = viewCount,
    )

internal const val YOUTUBE_PROVIDER = "youtube"
