package com.tuneflow.core.player

import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.LoadControl

/** Waits for the sound a listener wants held in advance before a radio starts, or starts again. */
@androidx.annotation.OptIn(markerClass = [UnstableApi::class])
internal class LiveStartLoadControl(
    /** Zero for anything but a radio. Asked from the playback thread. */
    private val neededUs: () -> Long,
) : DefaultLoadControl() {
    override fun shouldStartPlayback(parameters: LoadControl.Parameters): Boolean =
        super.shouldStartPlayback(parameters) && parameters.bufferedDurationUs >= neededUs()
}
