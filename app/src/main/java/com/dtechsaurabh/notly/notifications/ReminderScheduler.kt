package com.dtechsaurabh.notly.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import com.dtechsaurabh.notly.data.NotlyStorage
import com.dtechsaurabh.notly.data.Reminder

/**
 * Keeps the system alarms in sync with the app's reminders.
 *
 * Every pending reminder gets two alarms: two minutes before and at the due
 * time. The scheduled keys are remembered so old alarms are cancelled when a
 * reminder is edited or deleted.
 */
object ReminderScheduler {
    private const val PREFS_NAME = "notly_alarm_scheduler"
    private const val KEY_SCHEDULED = "scheduled_keys"

    fun sync(context: Context, reminders: List<Reminder>) {
        val appContext = context.applicationContext
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        prefs.getStringSet(KEY_SCHEDULED, emptySet()).orEmpty().toList().forEach { key ->
            cancel(appContext, alarmManager, key)
        }

        val plans = planReminderAlarms(reminders, System.currentTimeMillis())
        plans.forEach { plan -> schedule(appContext, alarmManager, plan) }
        prefs.edit().putStringSet(KEY_SCHEDULED, plans.map { it.key }.toSet()).apply()
    }

    /** Re-reads stored reminders – used after a reboot or a time change. */
    fun resyncFromStorage(context: Context) {
        sync(context, NotlyStorage(context).loadReminders().orEmpty())
    }

    private fun schedule(context: Context, alarmManager: AlarmManager, plan: ReminderAlarmPlan) {
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            0,
            alarmIntent(context, plan.key).apply {
                putExtra(ReminderReceiver.EXTRA_REMINDER_ID, plan.reminderId)
                putExtra(ReminderReceiver.EXTRA_DUE_AT, plan.dueAt)
                putExtra(ReminderReceiver.EXTRA_IS_PRE, plan.isPre)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        try {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    plan.triggerAt,
                    pendingIntent
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    plan.triggerAt,
                    pendingIntent
                )
            }
        } catch (_: SecurityException) {
            // Exact alarms can be revoked at any moment – fall back to inexact.
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                plan.triggerAt,
                pendingIntent
            )
        }
    }

    private fun cancel(context: Context, alarmManager: AlarmManager, key: String) {
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            0,
            alarmIntent(context, key),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        ) ?: return
        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()
    }

    private fun alarmIntent(context: Context, key: String): Intent =
        Intent(context, ReminderReceiver::class.java)
            .setAction(ReminderReceiver.ACTION_REMINDER)
            .setData(Uri.parse("notly://reminder/$key"))
}
