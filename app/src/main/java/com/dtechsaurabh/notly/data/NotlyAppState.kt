package com.dtechsaurabh.notly.data

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.platform.LocalContext
import java.util.UUID

/**
 * Simple, dependency-free state holder for the Notly app.
 *
 * The two lists are snapshot state, so any mutation recomposes the UI. They are
 * kept across configuration changes / process death through savers and are
 * persisted to [NotlyStorage] so they survive a cold start too.
 */
@Stable
class NotlyAppState(
    val notes: SnapshotStateList<Note>,
    val reminders: SnapshotStateList<Reminder>
) {
    val upcomingReminders: List<Reminder>
        get() = reminders.filter { !it.isDone }.sortedBy { it.dueAt }

    val completedReminders: List<Reminder>
        get() = reminders.filter { it.isDone }.sortedByDescending { it.dueAt }

    fun noteById(id: String?): Note? = notes.firstOrNull { it.id == id }

    fun addNote(note: Note) {
        notes.add(0, note)
        syncNoteReminders(note)
    }

    fun updateNote(note: Note) {
        val index = notes.indexOfFirst { it.id == note.id }
        if (index >= 0) notes[index] = note
        syncNoteReminders(note)
    }

    fun deleteNote(noteId: String) {
        notes.removeAll { it.id == noteId }
        // Linked reminders are managed by the note, standalone ones are kept.
        reminders.removeAll { it.noteId == noteId }
    }

    fun toggleFavorite(noteId: String) {
        val index = notes.indexOfFirst { it.id == noteId }
        if (index >= 0) notes[index] = notes[index].copy(isFavorite = !notes[index].isFavorite)
    }

    fun togglePinned(noteId: String) {
        val index = notes.indexOfFirst { it.id == noteId }
        if (index >= 0) notes[index] = notes[index].copy(isPinned = !notes[index].isPinned)
    }

    fun addReminder(title: String, note: String, dueAt: Long) {
        reminders.add(
            Reminder(
                id = UUID.randomUUID().toString(),
                title = title,
                note = note,
                dueAt = dueAt
            )
        )
        reminders.sortBy { it.dueAt }
    }

    fun toggleReminderDone(reminderId: String) {
        val index = reminders.indexOfFirst { it.id == reminderId }
        if (index >= 0) reminders[index] = reminders[index].copy(isDone = !reminders[index].isDone)
    }

    fun deleteReminder(reminderId: String) {
        reminders.removeAll { it.id == reminderId }
    }

    fun clearCompletedReminders() {
        reminders.removeAll { it.isDone }
    }

    /** Removes every note and reminder – used by Settings ▸ Reset all data. */
    fun clearAllData() {
        notes.clear()
        reminders.clear()
    }

    /**
     * Keeps the reminders list in sync with the reminders inside a note.
     *
     * Linked reminders use stable ids (`note-<noteId>` and `item-<itemId>`), so
     * saving a note twice never creates duplicates. A linked reminder that no
     * longer exists on the note (cleared, item deleted, block removed) is
     * removed, and standalone reminders are never touched.
     */
    private fun syncNoteReminders(note: Note) {
        val linked = buildMap<String, Reminder> {
            note.reminderAt?.let { dueAt ->
                put(
                    "note-${note.id}",
                    Reminder(
                        id = "note-${note.id}",
                        title = note.title,
                        note = "Whole note reminder",
                        dueAt = dueAt,
                        noteId = note.id
                    )
                )
            }
            note.checklist.forEach { item ->
                item.reminderAt?.let { dueAt ->
                    put(
                        "item-${item.id}",
                        Reminder(
                            id = "item-${item.id}",
                            title = item.text.ifBlank { "Checklist item" },
                            note = note.title,
                            dueAt = dueAt,
                            noteId = note.id,
                            checklistItemId = item.id
                        )
                    )
                }
            }
        }

        reminders.removeAll { it.noteId == note.id && it.id !in linked.keys }

        linked.forEach { (id, reminder) ->
            val index = reminders.indexOfFirst { it.id == id }
            if (index >= 0) {
                val current = reminders[index]
                // Keep the done state unless the due time actually changed.
                reminders[index] = reminder.copy(
                    isDone = if (current.dueAt == reminder.dueAt) current.isDone else false
                )
            } else {
                reminders.add(reminder)
            }
        }
        reminders.sortBy { it.dueAt }
    }
}

private val NotesSaver = Saver<SnapshotStateList<Note>, String>(
    save = { encodeNotes(it) },
    restore = { raw -> mutableStateListOf(*decodeNotes(raw).toTypedArray()) }
)

private val RemindersSaver = Saver<SnapshotStateList<Reminder>, String>(
    save = { encodeReminders(it) },
    restore = { raw -> mutableStateListOf(*decodeReminders(raw).toTypedArray()) }
)

@Composable
fun rememberNotlyAppState(): NotlyAppState {
    val context = LocalContext.current
    val storage = remember(context) { NotlyStorage(context.applicationContext) }

    val notes = rememberSaveable(saver = NotesSaver) {
        mutableStateListOf(*storage.loadNotes().orEmpty().toTypedArray())
    }
    val reminders = rememberSaveable(saver = RemindersSaver) {
        mutableStateListOf(*storage.loadReminders().orEmpty().toTypedArray())
    }

    val notesSnapshot = notes.toList()
    val remindersSnapshot = reminders.toList()
    LaunchedEffect(notesSnapshot, remindersSnapshot) {
        storage.saveNotes(notesSnapshot)
        storage.saveReminders(remindersSnapshot)
    }

    return remember(notes, reminders) { NotlyAppState(notes, reminders) }
}
