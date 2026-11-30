package com.tuneflow.feature.browse.downloads

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.tuneflow.core.network.SessionData
import com.tuneflow.core.network.TrackSummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.util.concurrent.TimeUnit

private const val BACKOFF_SECONDS = 30L

/** A downloaded copy that can be played. */
data class LocalCopy(
    val audio: File,
    val cover: File?,
    val compressed: Boolean,
)

/** The downloads of the application: what is kept, the settings, and the queue that fetches it. */
class Downloads private constructor(private val context: Context) {
    private val preferences = context.getSharedPreferences("tuneflow_downloads", Context.MODE_PRIVATE)
    val index = DownloadIndex(File(context.filesDir, "downloads"))
    private val _wifiOnly = MutableStateFlow(preferences.getBoolean(KEY_WIFI_ONLY, true))
    val wifiOnly: StateFlow<Boolean> = _wifiOnly.asStateFlow()
    private val _compressed = MutableStateFlow(preferences.getBoolean(KEY_COMPRESSED, false))

    /** Whether new downloads are asked as MP3 rather than as the original file. */
    val compressed: StateFlow<Boolean> = _compressed.asStateFlow()

    init {
        // A download left unfinished by a stop of the application goes back to the queue.
        index.entries.value
            .filter { it.state == DownloadState.Downloading }
            .forEach { entry -> index.update(entry.key) { it.copy(state = DownloadState.Queued) } }
        index.entries.value
            .filter { it.state == DownloadState.Queued }
            .forEach { enqueue(it.key, ExistingWorkPolicy.KEEP) }
    }

    /** Adds the tracks not kept yet, and tries again those that failed. */
    fun download(
        session: SessionData,
        tracks: List<TrackSummary>,
        firstOrder: Int = 0,
    ) {
        val account = downloadAccount(session)
        val wanted =
            tracks.mapIndexed { position, track ->
                track.toDownloadEntry(account, firstOrder + position, _compressed.value)
            }
        wanted.forEach { entry ->
            val known = index.find(entry.key)
            if (known == null) {
                index.add(listOf(entry))
                enqueue(entry.key, ExistingWorkPolicy.REPLACE)
            } else if (known.state == DownloadState.Failed) {
                retry(known.key)
            }
        }
    }

    fun retry(key: String) {
        index.update(key) { it.copy(state = DownloadState.Queued, failures = 0) }
        enqueue(key, ExistingWorkPolicy.REPLACE)
    }

    fun remove(keys: Set<String>) {
        val work = WorkManager.getInstance(context)
        keys.forEach { work.cancelUniqueWork(workName(it)) }
        index.remove(keys)
    }

    fun localCopy(
        session: SessionData,
        trackId: String,
    ): LocalCopy? {
        val entry = index.find(downloadKey(downloadAccount(session), trackId))
        if (entry?.state != DownloadState.Done) return null
        return index.audioFile(entry)
            .takeIf(File::isFile)
            ?.let { LocalCopy(it, index.coverFile(entry)?.takeIf(File::isFile), entry.compressed) }
    }

    fun setWifiOnly(value: Boolean) {
        preferences.edit().putBoolean(KEY_WIFI_ONLY, value).apply()
        _wifiOnly.value = value
        // Those still waiting follow the new rule.
        index.entries.value
            .filter { it.state == DownloadState.Queued || it.state == DownloadState.Downloading }
            .forEach { enqueue(it.key, ExistingWorkPolicy.REPLACE) }
    }

    fun setCompressed(value: Boolean) {
        preferences.edit().putBoolean(KEY_COMPRESSED, value).apply()
        _compressed.value = value
    }

    private fun enqueue(
        key: String,
        policy: ExistingWorkPolicy,
    ) {
        val constraints =
            Constraints.Builder()
                .setRequiredNetworkType(if (_wifiOnly.value) NetworkType.UNMETERED else NetworkType.CONNECTED)
                .setRequiresStorageNotLow(true)
                .build()
        val request =
            OneTimeWorkRequestBuilder<DownloadWorker>()
                .setConstraints(constraints)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, BACKOFF_SECONDS, TimeUnit.SECONDS)
                .setInputData(Data.Builder().putString(DownloadWorker.KEY_ENTRY, key).build())
                .build()
        WorkManager.getInstance(context).enqueueUniqueWork(workName(key), policy, request)
    }

    private fun workName(key: String): String = "download-$key"

    companion object {
        private const val KEY_WIFI_ONLY = "wifi_only"
        private const val KEY_COMPRESSED = "compressed"

        @Volatile
        private var instance: Downloads? = null

        /** The screens and the background work share one list. */
        fun get(context: Context): Downloads =
            instance ?: synchronized(this) {
                instance ?: Downloads(context.applicationContext).also { instance = it }
            }
    }
}
