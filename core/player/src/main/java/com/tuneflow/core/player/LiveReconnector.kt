package com.tuneflow.core.player

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** How long a broadcast may stay silent while loading before it is asked for again. */
internal const val LIVE_STALL_TIMEOUT_MS = 20_000L

private val RECONNECT_DELAYS_MS = longArrayOf(1_000L, 2_000L, 5_000L, 10_000L, 20_000L, 30_000L)

/** Waits longer after each failure, up to half a minute. */
internal fun reconnectDelayMs(attempt: Int): Long = RECONNECT_DELAYS_MS[attempt.coerceIn(0, RECONNECT_DELAYS_MS.lastIndex)]

/**
 * Asks for a radio broadcast again after a failure or a long silence, for as long as the listener
 * wants to hear it.
 */
internal class LiveReconnector(
    private val scope: CoroutineScope,
    private val shouldReconnect: () -> Boolean,
    private val reconnect: () -> Unit,
    /** The time a radio is given to load, which grows with the sound wanted in advance. */
    private val stallTimeoutMs: () -> Long = { LIVE_STALL_TIMEOUT_MS },
) {
    private var job: Job? = null
    private var attempt = 0

    fun onFailure() = schedule(reconnectDelayMs(attempt))

    fun onLoading() {
        // A retry already planned after a failure comes sooner.
        if (job?.isActive != true) schedule(stallTimeoutMs())
    }

    fun onPlaying() {
        cancel()
    }

    /** Forgets past failures: the listener paused or changed station. */
    fun cancel() {
        job?.cancel()
        job = null
        attempt = 0
    }

    private fun schedule(delayMs: Long) {
        job?.cancel()
        job =
            scope.launch {
                delay(delayMs)
                job = null
                if (shouldReconnect()) {
                    attempt++
                    reconnect()
                }
            }
    }
}
