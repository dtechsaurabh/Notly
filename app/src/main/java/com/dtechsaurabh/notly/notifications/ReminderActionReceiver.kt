package com.dtechsaurabh.notly.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Handles the notification actions. "Dismiss" removes the notification.
 */
class ReminderActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == NotlyNotifications.ACTION_DISMISS) {
            val notificationId = intent.getIntExtra(NotlyNotifications.EXTRA_NOTIFICATION_ID, 0)
            NotlyNotifications.cancel(context, notificationId)
        }
    }
}
