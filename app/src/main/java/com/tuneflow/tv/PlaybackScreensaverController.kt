package com.tuneflow.tv

import android.os.SystemClock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

internal const val PLAYBACK_SCREENSAVER_TIMEOUT_MS = 60_000L

internal fun interface MonotonicClock {
    fun nowMs(): Long
}

internal object SystemMonotonicClock : MonotonicClock {
    override fun nowMs(): Long = SystemClock.elapsedRealtime()
}

internal data class PlaybackScreensaverState(
    val lastUserActivityMs: Long,
    val playbackEligible: Boolean = false,
    val active: Boolean = false,
    val selectedControl: FullScreenControl = FullScreenControl.PlayPause,
)

internal sealed interface PlaybackScreensaverEvent {
    data class UserActivity(val category: UserInputCategory) : PlaybackScreensaverEvent

    data class PlaybackEligibilityChanged(val eligible: Boolean) : PlaybackScreensaverEvent

    data object DeadlineReached : PlaybackScreensaverEvent

    /** The full screen button. */
    data object ShowRequested : PlaybackScreensaverEvent

    /** Left or right on the remote control while the view is shown. */
    data class SelectionMoved(val step: Int) : PlaybackScreensaverEvent
}

internal fun reducePlaybackScreensaverState(
    state: PlaybackScreensaverState,
    event: PlaybackScreensaverEvent,
    nowMs: Long,
    timeoutMs: Long? = PLAYBACK_SCREENSAVER_TIMEOUT_MS,
): PlaybackScreensaverState =
    when (event) {
        is PlaybackScreensaverEvent.UserActivity ->
            // Using the buttons keeps the view open; Back and other keys close it.
            state.copy(lastUserActivityMs = nowMs, active = state.active && event.category.usesFullScreenControls)
        is PlaybackScreensaverEvent.PlaybackEligibilityChanged -> {
            when {
                !event.eligible ->
                    state.copy(
                        lastUserActivityMs = nowMs,
                        playbackEligible = false,
                        active = false,
                    )
                !state.playbackEligible ->
                    state.copy(
                        lastUserActivityMs = nowMs,
                        playbackEligible = true,
                    )
                else -> state
            }
        }
        PlaybackScreensaverEvent.DeadlineReached -> {
            val idleLongEnough = timeoutMs != null && nowMs - state.lastUserActivityMs >= timeoutMs
            val appears = !state.active && state.playbackEligible && idleLongEnough
            if (appears) state.copy(active = true, selectedControl = FullScreenControl.PlayPause) else state
        }
        PlaybackScreensaverEvent.ShowRequested ->
            state.copy(lastUserActivityMs = nowMs, active = true, selectedControl = FullScreenControl.PlayPause)
        is PlaybackScreensaverEvent.SelectionMoved ->
            state.copy(selectedControl = state.selectedControl.moved(event.step))
    }

private val UserInputCategory.usesFullScreenControls: Boolean
    get() = this != UserInputCategory.Back && this != UserInputCategory.Keyboard

internal class PlaybackScreensaverController(
    private val clock: MonotonicClock = SystemMonotonicClock,
    /** Null never shows the view by itself. */
    var timeoutMs: Long? = PLAYBACK_SCREENSAVER_TIMEOUT_MS,
) {
    private val _state = MutableStateFlow(PlaybackScreensaverState(lastUserActivityMs = clock.nowMs()))
    val state: StateFlow<PlaybackScreensaverState> = _state.asStateFlow()

    fun onUserActivity(category: UserInputCategory) {
        update(PlaybackScreensaverEvent.UserActivity(category))
    }

    fun onPlaybackEligibilityChanged(eligible: Boolean) {
        update(PlaybackScreensaverEvent.PlaybackEligibilityChanged(eligible))
    }

    fun onDeadlineReached() {
        update(PlaybackScreensaverEvent.DeadlineReached)
    }

    fun show() {
        update(PlaybackScreensaverEvent.ShowRequested)
    }

    fun moveSelection(step: Int) {
        update(PlaybackScreensaverEvent.SelectionMoved(step))
    }

    fun dismiss() {
        onUserActivity(UserInputCategory.Back)
    }

    fun remainingDelayMs(): Long? = timeoutMs?.let { (it - (clock.nowMs() - state.value.lastUserActivityMs)).coerceAtLeast(0L) }

    private fun update(event: PlaybackScreensaverEvent) {
        _state.value = reducePlaybackScreensaverState(_state.value, event, clock.nowMs(), timeoutMs)
    }
}
