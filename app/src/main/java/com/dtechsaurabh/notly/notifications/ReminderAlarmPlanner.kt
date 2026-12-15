package com.dtechsaurabh.notly.notifications

import com.dtechsaurabh.notly.data.Reminder

/** How long before the due time the early notification is shown. */
const val PRE_REMINDER_OFFSET_MS = 2 * 60 * 1000L

/**
 * One AlarmManager entry to schedule.
 *
 * The [key] is unique per reminder, alarm type and due time, so it can be used
 * to cancel exactly the alarm that was scheduled earlier.
 */
data class ReminderAlarmPlan(
    val key: String,
    val reminderId: String,
    val dueAt: Long,
    val triggerAt: Long,
    val isPre: Boolean
)

/**
 * Plans the alarms for the given reminders: one at the due time and one two
 * minutes before it. Past reminders, completed reminders and alarms whose time
 * already passed are skipped.
 */
fun planReminderAlarms(reminders: List<Reminder>, now: Long): List<ReminderAlarmPlan> = buildList {
    reminders.filter { !it.isDone }.forEach { reminder ->
        if (reminder.dueAt <= now) return@forEach

        add(
            ReminderAlarmPlan(
                key = "${reminder.id}:due:${reminder.dueAt}",
                reminderId = reminder.id,
                dueAt = reminder.dueAt,
                triggerAt = reminder.dueAt,
                isPre = false
            )
        )

        val preAt = reminder.dueAt - PRE_REMINDER_OFFSET_MS
        if (preAt > now) {
            add(
                ReminderAlarmPlan(
                    key = "${reminder.id}:pre:${reminder.dueAt}",
                    reminderId = reminder.id,
                    dueAt = reminder.dueAt,
                    triggerAt = preAt,
                    isPre = true
                )
            )
        }
    }
}
