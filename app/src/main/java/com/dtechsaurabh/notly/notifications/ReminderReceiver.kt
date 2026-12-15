package com.dtechsaurabh.notly.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.dtechsaurabh.notly.data.NotlyStorage

/**
 * Receives the reminder alarms and posts the notification. Alarms for
 * reminders that were deleted, completed or rescheduled in the meantime are
 * ignored.
 */
class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_REMINDER) return

        val reminderId = intent.getStringExtra(EXTRA_REMINDER_ID) ?: return
        val scheduledDueAt = intent.getLongExtra(EXTRA_DUE_AT, 0L)
        val isPre = intent.getBooleanExtra(EXTRA_IS_PRE, false)

        val reminder = NotlyStorage(context).loadReminders().orEmpty()
            .firstOrNull { it.id == reminderId } ?: return
        if (reminder.isDone || reminder.dueAt != scheduledDueAt) return
        if (isPre && System.currentTimeMillis() >= reminder.dueAt) return

        NotlyNotifications.showReminder(context, reminder, isPre)
    }

    companion object {
        const val ACTION_REMINDER = "com.dtechsaurabh.notly.action.REMINDER_ALARM"
        const val EXTRA_REMINDER_ID = "reminder_id"
        const val EXTRA_DUE_AT = "due_at"
        const val EXTRA_IS_PRE = "is_pre"
    }
}
