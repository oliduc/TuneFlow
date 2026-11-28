package com.tuneflow.feature.video

/** Opens a video in an application outside TuneFlow. */
fun interface ExternalVideoLauncher {
    /** Returns false when no application could open the video. */
    fun launch(videoId: String): Boolean
}
