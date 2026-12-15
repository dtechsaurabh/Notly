package com.dtechsaurabh.notly.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Alarms are dropped when the device reboots or the clock changes, so the
 * stored reminders are rescheduled on those events.
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED ->
                ReminderScheduler.resyncFromStorage(context.applicationContext)
        }
    }
}
