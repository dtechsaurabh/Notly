package com.dtechsaurabh.notly

import androidx.compose.runtime.mutableStateListOf
import com.dtechsaurabh.notly.data.ChecklistBlock
import com.dtechsaurabh.notly.data.ChecklistItem
import com.dtechsaurabh.notly.data.Note
import com.dtechsaurabh.notly.data.NoteCategory
import com.dtechsaurabh.notly.data.NotlyAppState
import com.dtechsaurabh.notly.data.QrHistoryEntry
import com.dtechsaurabh.notly.data.Reminder
import com.dtechsaurabh.notly.data.TextBlock
import com.dtechsaurabh.notly.data.decodeBlocks
import com.dtechsaurabh.notly.data.decodeChecklist
import com.dtechsaurabh.notly.data.decodeNotes
import com.dtechsaurabh.notly.data.decodeQrHistory
import com.dtechsaurabh.notly.data.decodeReminders
import com.dtechsaurabh.notly.data.encodeBlocks
import com.dtechsaurabh.notly.data.encodeChecklist
import com.dtechsaurabh.notly.data.encodeNotes
import com.dtechsaurabh.notly.data.encodeQrHistory
import com.dtechsaurabh.notly.data.encodeReminders
import com.dtechsaurabh.notly.notifications.PRE_REMINDER_OFFSET_MS
import com.dtechsaurabh.notly.notifications.ReminderIssue
import com.dtechsaurabh.notly.notifications.ReminderSystemStatus
import com.dtechsaurabh.notly.notifications.planReminderAlarms
import com.dtechsaurabh.notly.ui.components.DateFilter
import com.dtechsaurabh.notly.ui.components.DateRanges
import com.dtechsaurabh.notly.ui.components.groupNotesByCreatedDate
import com.dtechsaurabh.notly.ui.screens.NoteFilter
import com.dtechsaurabh.notly.ui.screens.QuickDue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.URLEncoder
import java.util.Calendar

class NotlyLogicTest {

    private val favoriteIdea = Note(
        id = "1",
        title = "Design inspiration",
        content = "Blue and gold",
        category = NoteCategory.IDEAS,
        isFavorite = true,
        isPinned = false
    )
    private val pinnedWork = Note(
        id = "2",
        title = "Launch checklist",
        content = "Ship it",
        category = NoteCategory.WORK,
        isFavorite = false,
        isPinned = true
    )

    @Test
    fun favoritesFilterMatchesOnlyFavorites() {
        assertTrue(NoteFilter.FAVORITES.matches(favoriteIdea))
        assertFalse(NoteFilter.FAVORITES.matches(pinnedWork))
    }

    @Test
    fun pinnedFilterMatchesOnlyPinned() {
        assertTrue(NoteFilter.PINNED.matches(pinnedWork))
        assertFalse(NoteFilter.PINNED.matches(favoriteIdea))
    }

    @Test
    fun categoryFiltersMatchTheirCategory() {
        assertTrue(NoteFilter.IDEAS.matches(favoriteIdea))
        assertFalse(NoteFilter.IDEAS.matches(pinnedWork))
        assertTrue(NoteFilter.WORK.matches(pinnedWork))
    }

    @Test
    fun everyCategoryHasAMatchingFilter() {
        NoteCategory.entries.forEach { category ->
            val note = Note("id", "Title", "", category)
            val filter = NoteFilter.entries.first { it.label == category.label }
            assertTrue("$filter should match $category", filter.matches(note))
        }
    }

    @Test
    fun everyCategoryRoundTripsThroughCodec() {
        val notes = NoteCategory.entries.mapIndexed { index, category ->
            Note("id-$index", category.label, "", category)
        }
        assertEquals(
            NoteCategory.entries.toList(),
            decodeNotes(encodeNotes(notes)).map { it.category }
        )
    }

    @Test
    fun allFilterMatchesEverything() {
        assertTrue(NoteFilter.ALL.matches(favoriteIdea))
        assertTrue(NoteFilter.ALL.matches(pinnedWork))
    }

    @Test
    fun quickDueOptionsAreAlwaysInTheFuture() {
        val now = System.currentTimeMillis()
        QuickDue.entries.forEach { option ->
            assertTrue("${option.name} should be in the future", option.dueAt() > now)
        }
    }

    @Test
    fun noteActionsUpdateState() {
        val state = NotlyAppState(mutableStateListOf(), mutableStateListOf())
        state.addNote(Note("n1", "Title", "Body", NoteCategory.PERSONAL))
        assertEquals(1, state.notes.size)

        state.toggleFavorite("n1")
        assertTrue(state.notes.first().isFavorite)

        state.togglePinned("n1")
        assertTrue(state.notes.first().isPinned)

        state.updateNote(state.notes.first().copy(title = "Updated"))
        assertEquals("Updated", state.notes.first().title)

        state.deleteNote("n1")
        assertTrue(state.notes.isEmpty())
    }

    @Test
    fun reminderActionsUpdateState() {
        val state = NotlyAppState(mutableStateListOf(), mutableStateListOf())
        state.addReminder("Call", "Bring the notes", 1000L)
        state.addReminder("Later", "", 5000L)

        assertEquals(listOf("Call", "Later"), state.upcomingReminders.map { it.title })

        val firstId = state.upcomingReminders.first().id
        state.toggleReminderDone(firstId)
        assertEquals(1, state.completedReminders.size)

        state.clearCompletedReminders()
        assertEquals(1, state.reminders.size)
    }

    @Test
    fun resetClearsAllNotesAndReminders() {
        val state = NotlyAppState(mutableStateListOf(), mutableStateListOf())
        state.addNote(Note("n1", "Title", "Body", NoteCategory.PERSONAL))
        state.addReminder("Call", "", 1000L)
        state.toggleReminderDone(state.upcomingReminders.first().id)

        state.clearAllData()

        assertTrue(state.notes.isEmpty())
        assertTrue(state.reminders.isEmpty())
        assertTrue(state.upcomingReminders.isEmpty())
        assertTrue(state.completedReminders.isEmpty())
    }

    @Test
    fun noteCodecRoundTripsRichContent() {
        val notes = listOf(
            Note(
                id = "n1",
                title = "Title with\nnewline",
                content = "Body | with separator, emoji 📝 and नमस्ते",
                category = NoteCategory.WORK,
                isFavorite = true,
                isPinned = false,
                updatedAt = 123456789L
            ),
            Note("n2", "", "", NoteCategory.TASKS, updatedAt = 1L)
        )
        assertEquals(notes, decodeNotes(encodeNotes(notes)))
    }

    @Test
    fun reminderCodecRoundTripsAndHandlesEmptyList() {
        val reminders = listOf(
            Reminder("r1", "Call mom", "Bring\nnotes", 999L, isDone = true)
        )
        assertEquals(reminders, decodeReminders(encodeReminders(reminders)))
        assertTrue(decodeNotes(encodeNotes(emptyList())).isEmpty())
        assertTrue(decodeReminders(encodeReminders(emptyList())).isEmpty())
    }

    // ── Date filters & grouping ─────────────────────────────────────────

    private fun localMillis(year: Int, month: Int, day: Int, hour: Int = 12, minute: Int = 0): Long =
        Calendar.getInstance().apply {
            clear()
            set(year, month, day, hour, minute, 0)
        }.timeInMillis

    @Test
    fun todayFilterOnlyMatchesToday() {
        val now = localMillis(2026, Calendar.DECEMBER, 14, 15)
        val range = DateRanges.rangeFor(DateFilter.TODAY, now)
        assertTrue(DateRanges.contains(now, range))
        assertTrue(DateRanges.contains(localMillis(2026, Calendar.DECEMBER, 14, 8), range))
        assertFalse(DateRanges.contains(localMillis(2026, Calendar.DECEMBER, 13, 23), range))
    }

    @Test
    fun yesterdayAndRollingFiltersRespectDayBoundaries() {
        val now = localMillis(2026, Calendar.DECEMBER, 14, 15)

        val yesterday = DateRanges.rangeFor(DateFilter.YESTERDAY, now)
        assertTrue(DateRanges.contains(localMillis(2026, Calendar.DECEMBER, 13, 10), yesterday))
        assertFalse(DateRanges.contains(now, yesterday))

        val last7 = DateRanges.rangeFor(DateFilter.LAST_7_DAYS, now)
        assertTrue(DateRanges.contains(localMillis(2026, Calendar.DECEMBER, 8, 9), last7))
        assertFalse(DateRanges.contains(localMillis(2026, Calendar.DECEMBER, 7, 23), last7))

        val last30 = DateRanges.rangeFor(DateFilter.LAST_30_DAYS, now)
        assertTrue(DateRanges.contains(localMillis(2026, Calendar.NOVEMBER, 15, 9), last30))
        assertFalse(DateRanges.contains(localMillis(2026, Calendar.NOVEMBER, 14, 23), last30))
    }

    @Test
    fun thisMonthFilterAndAllDates() {
        val now = localMillis(2026, Calendar.DECEMBER, 14)
        val thisMonth = DateRanges.rangeFor(DateFilter.THIS_MONTH, now)
        assertTrue(DateRanges.contains(localMillis(2026, Calendar.DECEMBER, 1, 0), thisMonth))
        assertFalse(DateRanges.contains(localMillis(2026, Calendar.NOVEMBER, 30, 23), thisMonth))

        assertTrue(DateRanges.rangeFor(DateFilter.ALL, now) == null)
        assertTrue(DateRanges.contains(localMillis(1999, Calendar.JANUARY, 1), null))
    }

    @Test
    fun customRangeUsesProvidedBounds() {
        val start = localMillis(2026, Calendar.DECEMBER, 10, 0)
        val end = localMillis(2026, Calendar.DECEMBER, 12, 23)
        val range = DateRanges.rangeFor(DateFilter.CUSTOM, System.currentTimeMillis(), start, end)
        assertTrue(DateRanges.contains(localMillis(2026, Calendar.DECEMBER, 11), range))
        assertFalse(DateRanges.contains(localMillis(2026, Calendar.DECEMBER, 9), range))
        assertFalse(DateRanges.contains(localMillis(2026, Calendar.DECEMBER, 13), range))
    }

    @Test
    fun utcPickerValuesMapToLocalDays() {
        val utcDate = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(2026, Calendar.DECEMBER, 14, 0, 0, 0)
        }.timeInMillis
        val localStart = DateRanges.utcToLocalStartOfDay(utcDate)
        val localEnd = DateRanges.utcToLocalEndOfDay(utcDate)
        val local = Calendar.getInstance().apply { timeInMillis = localStart }

        assertEquals(2026, local.get(Calendar.YEAR))
        assertEquals(Calendar.DECEMBER, local.get(Calendar.MONTH))
        assertEquals(14, local.get(Calendar.DAY_OF_MONTH))
        assertEquals(0, local.get(Calendar.HOUR_OF_DAY))
        assertTrue(localEnd - localStart >= 23 * 60 * 60 * 1000L)

        val utcAgain = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = DateRanges.localToUtcDate(localStart)
        }
        assertEquals(14, utcAgain.get(Calendar.DAY_OF_MONTH))
    }

    @Test
    fun notesGroupByCreationDayNewestFirst() {
        val today = localMillis(2026, Calendar.DECEMBER, 14, 9)
        val older = localMillis(2026, Calendar.DECEMBER, 12, 9)
        val notes = listOf(
            Note("a", "A", "", NoteCategory.PERSONAL, updatedAt = today, createdAt = today),
            Note("b", "B", "", NoteCategory.WORK, updatedAt = older, createdAt = older),
            Note(
                "c", "C", "", NoteCategory.WORK,
                isPinned = true,
                updatedAt = today - 1000,
                createdAt = today
            )
        )
        val groups = groupNotesByCreatedDate(notes)
        assertEquals(2, groups.size)
        assertEquals(DateRanges.startOfDay(today), groups[0].first)
        assertEquals(2, groups[0].second.size)
        // Existing ordering inside a day: pinned first.
        assertEquals("c", groups[0].second.first().id)
        assertEquals(DateRanges.startOfDay(older), groups[1].first)
    }

    @Test
    fun dateLabelsUseTodayYesterdayAndFullDate() {
        val now = localMillis(2026, Calendar.DECEMBER, 14, 15)
        assertEquals("Today", DateRanges.dateLabel(localMillis(2026, Calendar.DECEMBER, 14, 1), now))
        assertEquals("Yesterday", DateRanges.dateLabel(localMillis(2026, Calendar.DECEMBER, 13, 1), now))
        val olderLabel = DateRanges.dateLabel(localMillis(2026, Calendar.DECEMBER, 12, 1), now)
        assertFalse(olderLabel == "Today" || olderLabel == "Yesterday")
        assertTrue(olderLabel.contains("12"))
    }

    // ── Checklist ──────────────────────────────────────────────────────

    @Test
    fun legacyNoteRecordsStillDecode() {
        // Exactly what the previous version wrote: 7 URL-encoded fields.
        val legacy = listOf("legacy-1", "Old note", "Old content", "WORK", "true", "false", "1700000000000")
            .joinToString("|") { URLEncoder.encode(it, "UTF-8") }
        val notes = decodeNotes(legacy)
        assertEquals(1, notes.size)
        val note = notes.first()
        assertEquals("Old note", note.title)
        assertEquals(1700000000000L, note.updatedAt)
        assertEquals(1700000000000L, note.createdAt)
        assertTrue(note.isFavorite)
        assertTrue(note.checklist.isEmpty())
    }

    @Test
    fun checklistCodecRoundTripsSpecialCharacters() {
        val items = listOf(
            ChecklistItem("1", "Buy milk", isChecked = true),
            ChecklistItem("2", "Text | with ; separators, and\nnewline 📝")
        )
        assertEquals(items, decodeChecklist(encodeChecklist(items)))
    }

    @Test
    fun noteWithChecklistRoundTrips() {
        val note = Note(
            id = "n",
            title = "Trip prep",
            content = "Short plan",
            category = NoteCategory.PERSONAL,
            createdAt = 111L,
            updatedAt = 222L,
            checklist = listOf(
                ChecklistItem("i1", "Passport", isChecked = true),
                ChecklistItem("i2", "Charger")
            )
        )
        val decoded = decodeNotes(encodeNotes(listOf(note))).single()
        assertEquals(note, decoded)
        assertEquals(1, decoded.completedChecklistCount)
    }

    // ── Rich blocks & linked reminders ─────────────────────────────────

    @Test
    fun blocksCodecRoundTripsTextAndChecklists() {
        val blocks = listOf(
            TextBlock("b1", "Things to discuss\nwith a newline"),
            ChecklistBlock(
                "b2",
                listOf(
                    ChecklistItem("i1", "Prepare presentation", isChecked = true, reminderAt = 123L),
                    ChecklistItem("i2", "Contact | client ; with separators")
                )
            ),
            TextBlock("b3", "Meeting scheduled for tomorrow.")
        )
        assertEquals(blocks, decodeBlocks(encodeBlocks(blocks)))
    }

    @Test
    fun legacyChecklistItemsDecodeWithoutReminder() {
        // Three-field item written before item reminders existed.
        val item = decodeChecklist("id1,true,Buy%20milk").single()
        assertEquals("Buy milk", item.text)
        assertTrue(item.isChecked)
        assertTrue(item.reminderAt == null)
    }

    @Test
    fun legacyNoteGetsBlocksFromContent() {
        val legacy = listOf(
            "legacy-1", "Old note", "Old content", "WORK", "true", "false", "1700000000000"
        ).joinToString("|") { URLEncoder.encode(it, "UTF-8") }

        val note = decodeNotes(legacy).single()

        assertEquals(1, note.blocks.size)
        assertEquals("Old content", (note.blocks.single() as TextBlock).text)
        assertTrue(note.checklist.isEmpty())
    }

    @Test
    fun legacyReminderRecordsDecodeWithoutLinks() {
        val legacy = listOf("r1", "Call mom", "", "1700000000000", "false")
            .joinToString("|") { URLEncoder.encode(it, "UTF-8") }

        val reminder = decodeReminders(legacy).single()

        assertEquals("Call mom", reminder.title)
        assertTrue(reminder.noteId == null)
        assertTrue(reminder.checklistItemId == null)
    }

    @Test
    fun noteRemindersSyncWithoutDuplicates() {
        val state = NotlyAppState(mutableStateListOf(), mutableStateListOf())
        val item = ChecklistItem("i1", "Prepare presentation", reminderAt = 2000L)
        val note = Note(
            id = "n1",
            title = "Project meeting",
            content = "Agenda",
            category = NoteCategory.WORK,
            checklist = listOf(item),
            reminderAt = 1000L
        )

        state.addNote(note)
        assertEquals(2, state.reminders.size)
        assertTrue(state.reminders.any { it.id == "note-n1" })
        assertTrue(state.reminders.any { it.id == "item-i1" })

        // Saving again must not duplicate; done state is kept when time is unchanged.
        state.toggleReminderDone("note-n1")
        state.updateNote(note.copy(title = "Project meeting v2"))
        assertEquals(2, state.reminders.size)
        assertTrue(state.reminders.first { it.id == "note-n1" }.isDone)
        assertEquals("Project meeting v2", state.reminders.first { it.id == "item-i1" }.note)

        // Clearing reminders on the note removes the linked reminders.
        state.updateNote(
            note.copy(title = "Project meeting", reminderAt = null, checklist = emptyList())
        )
        assertTrue(state.reminders.isEmpty())
    }

    @Test
    fun deletingNoteKeepsStandaloneReminders() {
        val state = NotlyAppState(mutableStateListOf(), mutableStateListOf())
        state.addReminder("Standalone", "", 500L)
        state.addNote(
            Note("n1", "With reminder", "", NoteCategory.PERSONAL, reminderAt = 1000L)
        )
        assertEquals(2, state.reminders.size)

        state.deleteNote("n1")

        assertEquals(1, state.reminders.size)
        assertEquals("Standalone", state.reminders.single().title)
    }

    // ── Reminder alarm planning ────────────────────────────────────────

    @Test
    fun alarmPlanSchedulesDueAndPreNotifications() {
        val now = 1_000_000L
        val due = now + 10 * 60_000L

        val plans = planReminderAlarms(listOf(Reminder("r1", "Call mom", dueAt = due)), now)

        assertEquals(2, plans.size)
        assertEquals(due, plans.first { !it.isPre }.triggerAt)
        assertEquals(due - PRE_REMINDER_OFFSET_MS, plans.first { it.isPre }.triggerAt)
    }

    @Test
    fun alarmPlanSkipsPastDoneAndTooSoonReminders() {
        val now = 1_000_000L

        val plans = planReminderAlarms(
            listOf(
                Reminder("past", "Past", dueAt = now - 1),
                Reminder("done", "Done", dueAt = now + 60 * 60_000L, isDone = true),
                // Less than two minutes away – only the due alarm makes sense.
                Reminder("soon", "Soon", dueAt = now + 60_000L)
            ),
            now
        )

        assertEquals(listOf("soon"), plans.map { it.reminderId })
        assertFalse(plans.single().isPre)
    }

    @Test
    fun qrHistoryCodecRoundTrips() {
        val entries = listOf(
            QrHistoryEntry("1", "https://notly.app?a=1&b=2", 1000L),
            QrHistoryEntry("2", "WIFI:T:WPA;S:My;P:secret;;", 2000L)
        )
        assertEquals(entries, decodeQrHistory(encodeQrHistory(entries)))
        assertTrue(decodeQrHistory("").isEmpty())
    }

    @Test
    fun reminderIssuePrioritizesNotificationsThenSoundThenExactAlarms() {
        assertEquals(
            ReminderIssue.NOTIFICATIONS_DISABLED,
            ReminderSystemStatus(
                notificationsEnabled = false,
                soundEnabled = false,
                exactAlarmsAllowed = false
            ).issue
        )
        assertEquals(
            ReminderIssue.SOUND_DISABLED,
            ReminderSystemStatus(
                notificationsEnabled = true,
                soundEnabled = false,
                exactAlarmsAllowed = false
            ).issue
        )
        assertEquals(
            ReminderIssue.EXACT_ALARMS_DISABLED,
            ReminderSystemStatus(
                notificationsEnabled = true,
                soundEnabled = true,
                exactAlarmsAllowed = false
            ).issue
        )
        assertEquals(
            null,
            ReminderSystemStatus(
                notificationsEnabled = true,
                soundEnabled = true,
                exactAlarmsAllowed = true
            ).issue
        )
    }
}
