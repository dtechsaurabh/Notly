package com.dtechsaurabh.notly.ui.components

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Human friendly date helpers shared by note cards, reminder cards and the
 * home screen.
 */
object NotlyDateFormat {

    fun noteTimestamp(millis: Long): String {
        val now = Calendar.getInstance()
        val then = Calendar.getInstance().apply { timeInMillis = millis }
        val time = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(millis))
        return when {
            isSameDay(now, then) -> "Today · $time"
            isYesterday(now, then) -> "Yesterday · $time"
            now.get(Calendar.YEAR) == then.get(Calendar.YEAR) ->
                "${SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(millis))} · $time"
            else -> SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(millis))
        }
    }

    fun reminderTimestamp(millis: Long): String {
        val now = Calendar.getInstance()
        val then = Calendar.getInstance().apply { timeInMillis = millis }
        val time = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(millis))
        return when {
            isSameDay(now, then) -> "Today · $time"
            isTomorrow(now, then) -> "Tomorrow · $time"
            else -> SimpleDateFormat("EEE, MMM d · h:mm a", Locale.getDefault()).format(Date(millis))
        }
    }

    /** Compact date + time used by chips and small indicators. */
    fun compactDateTime(millis: Long): String =
        SimpleDateFormat("d MMM · h:mm a", Locale.getDefault()).format(Date(millis))

    /** Short gold badge such as "Today", "Tomorrow" or "Overdue". */
    fun reminderBadge(millis: Long, isDone: Boolean): String? {
        if (isDone) return null
        val now = Calendar.getInstance()
        val then = Calendar.getInstance().apply { timeInMillis = millis }
        return when {
            millis < System.currentTimeMillis() -> "Overdue"
            isSameDay(now, then) -> "Today"
            isTomorrow(now, then) -> "Tomorrow"
            else -> null
        }
    }

    fun greeting(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 5..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            in 17..21 -> "Good evening"
            else -> "Good night"
        }
    }

    private fun isSameDay(a: Calendar, b: Calendar): Boolean =
        a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
            a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)

    private fun isYesterday(now: Calendar, then: Calendar): Boolean {
        val yesterday = (now.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -1) }
        return isSameDay(yesterday, then)
    }

    private fun isTomorrow(now: Calendar, then: Calendar): Boolean {
        val tomorrow = (now.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
        return isSameDay(tomorrow, then)
    }
}
