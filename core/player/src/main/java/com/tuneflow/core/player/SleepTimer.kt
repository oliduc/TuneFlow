package com.tuneflow.core.player

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private const val TICK_MS = 1_000L
private const val FADE_STEPS = 20
private const val FADE_STEP_MS = 250L

/** Stops what is playing after a while, lowering the sound first. */
class SleepTimer internal constructor(
    private val scope: CoroutineScope,
    private val nowMs: () -> Long,
    private val setVolume: (Float) -> Unit,
    private val stop: () -> Unit,
) {
    private var job: Job? = null
    private val _remainingMs = MutableStateFlow<Long?>(null)

    /** The time left before the stop; null when no stop is planned. */
    val remainingMs: StateFlow<Long?> = _remainingMs.asStateFlow()

    /** Plans a stop in [minutes], replacing the one already planned; null cancels it. */
    fun set(minutes: Int?) {
        job?.cancel()
        setVolume(1f)
        _remainingMs.value = null
        if (minutes == null) return
        val end = nowMs() + minutes * 60_000L
        _remainingMs.value = end - nowMs()
        job =
            scope.launch {
                // The clock is read again each time: a sleeping device does not count its delays.
                while (nowMs() < end) {
                    _remainingMs.value = end - nowMs()
                    delay(TICK_MS)
                }
                _remainingMs.value = 0L
                for (step in FADE_STEPS - 1 downTo 0) {
                    setVolume(step.toFloat() / FADE_STEPS)
                    delay(FADE_STEP_MS)
                }
                stop()
                setVolume(1f)
                _remainingMs.value = null
            }
    }
}
