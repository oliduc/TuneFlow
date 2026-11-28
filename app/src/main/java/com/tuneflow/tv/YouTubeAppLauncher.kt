package com.tuneflow.tv

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.tuneflow.feature.video.ExternalVideoLauncher

private const val YOUTUBE_TV_PACKAGE = "com.google.android.youtube.tv"
private val YOUTUBE_VIDEO_ID = Regex("[A-Za-z0-9_-]{11}")

/** Opens videos in the official YouTube TV application, or in any application that handles the link. */
internal class YouTubeAppLauncher(private val context: Context) : ExternalVideoLauncher {
    override fun launch(videoId: String): Boolean {
        if (!YOUTUBE_VIDEO_ID.matches(videoId)) return false
        val intent =
            Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=$videoId"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return start(Intent(intent).setPackage(YOUTUBE_TV_PACKAGE)) || start(intent)
    }

    private fun start(intent: Intent): Boolean =
        try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
}
