package com.tuneflow.tv

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat

/** The time of the alarm has come. */
class RadioAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(
        context: Context,
        intent: Intent,
    ) {
        val scheduler = RadioAlarmScheduler(context)
        val alarm = scheduler.load() ?: return
        ContextCompat.startForegroundService(context, RadioAlarmService.ringIntent(context, alarm))
        if (alarm.daily) scheduler.schedule(alarm) else scheduler.cancel()
    }
}

/** Plans the alarm again after a restart, an update or a change of the clock. */
class RadioAlarmRestorer : BroadcastReceiver() {
    override fun onReceive(
        context: Context,
        intent: Intent,
    ) {
        if (intent.action in ACTIONS) RadioAlarmScheduler(context).restore()
    }

    private companion object {
        val ACTIONS =
            setOf(
                Intent.ACTION_BOOT_COMPLETED,
                Intent.ACTION_MY_PACKAGE_REPLACED,
                Intent.ACTION_TIMEZONE_CHANGED,
                Intent.ACTION_TIME_CHANGED,
                "android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED",
            )
    }
}
