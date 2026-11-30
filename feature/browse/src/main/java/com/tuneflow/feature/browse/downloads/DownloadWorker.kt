package com.tuneflow.feature.browse.downloads

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.tuneflow.core.network.FileDownloader
import com.tuneflow.core.network.SessionData
import com.tuneflow.core.network.SessionStore
import com.tuneflow.core.network.trackDownloadUrl
import com.tuneflow.feature.browse.coverArtUrl
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap

private const val MAX_FAILURES = 4
private const val SIMULTANEOUS_DOWNLOADS = 2

/** Fetches one track, also when the application is in the background. */
class DownloadWorker(
    context: Context,
    parameters: WorkerParameters,
) : CoroutineWorker(context, parameters) {
    override suspend fun doWork(): Result {
        val key = inputData.getString(KEY_ENTRY) ?: return Result.failure()
        // A download started again must wait for the former attempt to leave the file.
        return locks.getOrPut(key) { Mutex() }.withLock {
            slots.withPermit { withContext(Dispatchers.IO) { fetch(key) } }
        }
    }

    @Suppress("ReturnCount")
    private suspend fun fetch(key: String): Result {
        val downloads = Downloads.get(applicationContext)
        val index = downloads.index
        val entry = index.find(key) ?: return Result.success()
        val session = SessionStore(applicationContext).sessionFlow.first()
        // Another account is signed in: the track cannot be asked for.
        if (session == null || downloadAccount(session) != entry.account) {
            index.update(key) { it.copy(state = DownloadState.Failed) }
            return Result.failure()
        }
        index.update(key) { it.copy(state = DownloadState.Downloading) }
        val target = index.audioFile(entry)
        return try {
            FileDownloader().download(
                url = trackDownloadUrl(session, entry.trackId, entry.compressed),
                target = target,
                // A converted copy is made anew each time: only an original can be completed.
                resume = !entry.compressed,
                isCancelled = { isStopped },
            )
            fetchCover(session, index, entry)
            if (index.find(key) == null) {
                // Removed while it was arriving.
                target.delete()
            } else {
                index.update(key) { it.copy(state = DownloadState.Done, sizeBytes = target.length()) }
            }
            Result.success()
        } catch (_: IOException) {
            onFailure(index, key)
        } catch (_: IllegalArgumentException) {
            onFailure(index, key)
        }
    }

    private fun onFailure(
        index: DownloadIndex,
        key: String,
    ): Result {
        // A stop asked by the system or by the person is not a fault of the download.
        if (isStopped) {
            index.update(key) { it.copy(state = DownloadState.Queued) }
            return Result.retry()
        }
        val failures = (index.find(key)?.failures ?: 0) + 1
        val givesUp = failures >= MAX_FAILURES
        val state = if (givesUp) DownloadState.Failed else DownloadState.Queued
        index.update(key) { it.copy(state = state, failures = failures) }
        return if (givesUp) Result.failure() else Result.retry()
    }

    /** The track stays usable without its picture. */
    @Suppress("ReturnCount")
    private fun fetchCover(
        session: SessionData,
        index: DownloadIndex,
        entry: DownloadEntry,
    ) {
        val target = index.coverFile(entry) ?: return
        val url = coverArtUrl(session, entry.coverArtId) ?: return
        // The tracks of an album share one file.
        synchronized(locks) {
            if (target.isFile) return
            try {
                FileDownloader().download(url = url, target = target, resume = false)
            } catch (_: IOException) {
                // Nothing to do.
            }
        }
    }

    companion object {
        const val KEY_ENTRY = "entry"
        private val slots = Semaphore(SIMULTANEOUS_DOWNLOADS)
        private val locks = ConcurrentHashMap<String, Mutex>()
    }
}
