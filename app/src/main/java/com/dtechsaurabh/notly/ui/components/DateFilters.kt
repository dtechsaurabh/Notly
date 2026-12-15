package com.dtechsaurabh.notly.ui.components

import com.dtechsaurabh.notly.data.Note
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Date filter applied on top of the existing category/favorite/pinned filter.
 * Both filters are independent state, so changing one never resets the other.
 */
enum class DateFilter(val label: String) {
    ALL("All Dates"),
    TODAY("Today"),
    YESTERDAY("Yesterday"),
    LAST_7_DAYS("Last 7 Days"),
    LAST_30_DAYS("Last 30 Days"),
    THIS_MONTH("This Month"),
    CUSTOM("Custom Date")
}

/**
 * Local-day helpers used by the date filters and the date-wise grouping.
 * Everything is Calendar based so it works on the app's minSdk (24) without
 * desugaring.
 */
object DateRanges {

    fun calendar(millis: Long): Calendar = Calendar.getInstance().apply { timeInMillis = millis }

    fun startOfDay(millis: Long): Long = calendar(millis).apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    fun endOfDay(millis: Long): Long = calendar(millis).apply {
        set(Calendar.HOUR_OF_DAY, 23)
        set(Calendar.MINUTE, 59)
        set(Calendar.SECOND, 59)
        set(Calendar.MILLISECOND, 999)
    }.timeInMillis

    fun startOfMonth(millis: Long): Long = calendar(millis).apply {
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    fun daysAgoStart(days: Int, now: Long): Long =
        startOfDay(calendar(now).apply { add(Calendar.DAY_OF_YEAR, -days) }.timeInMillis)

    fun yesterday(now: Long): Long =
        calendar(now).apply { add(Calendar.DAY_OF_YEAR, -1) }.timeInMillis

    /**
     * Inclusive millisecond range for a filter, or null for "no date filter".
     * [customStart] / [customEnd] are already local start/end-of-day values.
     */
    fun rangeFor(
        filter: DateFilter,
        now: Long,
        customStart: Long? = null,
        customEnd: Long? = null
    ): LongRange? = when (filter) {
        DateFilter.ALL -> null
        DateFilter.TODAY -> startOfDay(now)..endOfDay(now)
        DateFilter.YESTERDAY -> {
            val day = yesterday(now)
            startOfDay(day)..endOfDay(day)
        }
        DateFilter.LAST_7_DAYS -> daysAgoStart(6, now)..endOfDay(now)
        DateFilter.LAST_30_DAYS -> daysAgoStart(29, now)..endOfDay(now)
        DateFilter.THIS_MONTH -> startOfMonth(now)..endOfDay(now)
        DateFilter.CUSTOM -> customStart?.let { start ->
            start..(customEnd ?: endOfDay(start))
        }
    }

    fun contains(millis: Long, range: LongRange?): Boolean = range == null || millis in range

    /** "Today", "Yesterday" or "13 December 2026" for a date group header. */
    fun dateLabel(dayStart: Long, now: Long): String {
        val day = startOfDay(dayStart)
        val today = startOfDay(now)
        val yesterdayStart = startOfDay(yesterday(now))
        return when (day) {
            today -> "Today"
            yesterdayStart -> "Yesterday"
            else -> SimpleDateFormat("d MMMM yyyy", Locale.getDefault()).format(Date(day))
        }
    }

    fun fullDate(millis: Long): String =
        SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(Date(millis))

    fun shortDate(millis: Long): String =
        SimpleDateFormat("d MMM", Locale.getDefault()).format(Date(millis))

    // ── Conversions between the date picker (UTC) and local days ──────────

    fun utcToLocalStartOfDay(utcMillis: Long): Long {
        val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = utcMillis }
        return Calendar.getInstance().apply {
            clear()
            set(
                utc.get(Calendar.YEAR),
                utc.get(Calendar.MONTH),
                utc.get(Calendar.DAY_OF_MONTH),
                0,
                0,
                0
            )
        }.timeInMillis
    }

    fun utcToLocalEndOfDay(utcMillis: Long): Long = endOfDay(utcToLocalStartOfDay(utcMillis))

    fun localToUtcDate(localMillis: Long): Long {
        val local = calendar(localMillis)
        return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(
                local.get(Calendar.YEAR),
                local.get(Calendar.MONTH),
                local.get(Calendar.DAY_OF_MONTH),
                0,
                0,
                0
            )
        }.timeInMillis
    }
}

/**
 * Groups notes by creation day, newest day first. Inside each day the existing
 * ordering is kept: pinned notes first, then most recently updated.
 */
fun groupNotesByCreatedDate(notes: List<Note>): List<Pair<Long, List<Note>>> =
    notes
        .groupBy { DateRanges.startOfDay(it.createdAt) }
        .toList()
        .sortedByDescending { it.first }
        .map { (day, group) ->
            day to group.sortedWith(
                compareByDescending<Note> { it.isPinned }.thenByDescending { it.updatedAt }
            )
        }
