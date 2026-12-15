package com.dtechsaurabh.notly.notifications

import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationManagerCompat

/**
 * Something that prevents a reminder from showing (or sounding) properly.
 */
enum class ReminderIssue {
    NOTIFICATIONS_DISABLED,
    SOUND_DISABLED,
    EXACT_ALARMS_DISABLED
}

/**
 * Current state of the pieces a reminder needs: notification permission, a
 * sound on the reminder channel and exact alarm scheduling.
 */
data class ReminderSystemStatus(
    val notificationsEnabled: Boolean,
    val soundEnabled: Boolean,
    val exactAlarmsAllowed: Boolean
) {
    /** The most important issue to fix, or null when everything is fine. */
    val issue: ReminderIssue?
        get() = when {
            !notificationsEnabled -> ReminderIssue.NOTIFICATIONS_DISABLED
            !soundEnabled -> ReminderIssue.SOUND_DISABLED
            !exactAlarmsAllowed -> ReminderIssue.EXACT_ALARMS_DISABLED
            else -> null
        }
}

fun readReminderSystemStatus(context: Context): ReminderSystemStatus {
    val notificationsEnabled = NotificationManagerCompat.from(context).areNotificationsEnabled()

    val soundEnabled = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val channel = context.getSystemService(NotificationManager::class.java)
            .getNotificationChannel(NotlyNotifications.CHANNEL_ID)
        channel == null ||
            (channel.importance >= NotificationManager.IMPORTANCE_DEFAULT && channel.sound != null)
    } else {
        true
    }

    return ReminderSystemStatus(
        notificationsEnabled = notificationsEnabled,
        soundEnabled = soundEnabled,
        exactAlarmsAllowed = ExactAlarmSupport.isAllowed(context)
    )
}
