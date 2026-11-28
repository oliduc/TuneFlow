package com.tuneflow.core.player

import android.app.PendingIntent
import android.content.Intent
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class TuneFlowPlaybackService : MediaSessionService() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private lateinit var session: MediaSession
    private lateinit var manager: TvPlayerManager
    private var isClosedByUser = false

    override fun onCreate() {
        super.onCreate()
        manager = PlayerGraph.get(applicationContext)
        val builder = MediaSession.Builder(this, manager.player)
        openApplicationIntent()?.let(builder::setSessionActivity)
        session = builder.build()
        serviceScope.launch {
            manager.restore()
        }
        serviceScope.launch {
            manager.keepsPlayingInBackground.collect(::showPlaybackNotification)
        }
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession = session

    /** Swiping the application away from the recent ones stops the music. */
    override fun onTaskRemoved(rootIntent: Intent?) {
        isClosedByUser = true
        manager.setKeepsPlayingInBackground(false)
        manager.pause()
        stopSelf()
    }

    /*
     * Android stops an idle service on its own, for instance some time after the screen went off,
     * while the application and its screens live on. The player is only released when the user leaves.
     */
    override fun onDestroy() {
        serviceScope.cancel()
        showPlaybackNotification(false)
        session.release()
        if (isClosedByUser) PlayerGraph.release()
        super.onDestroy()
    }

    /** A session added to the service gets a notification, which keeps the service alive while playing. */
    private fun showPlaybackNotification(shown: Boolean) {
        if (shown) {
            addSession(session)
        } else if (isSessionAdded(session)) {
            removeSession(session)
        }
    }

    private fun openApplicationIntent(): PendingIntent? =
        packageManager.getLaunchIntentForPackage(packageName)?.let { intent ->
            PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        }
}
