package com.dtechsaurabh.notly.ui.preview

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dtechsaurabh.notly.data.ChecklistItem
import com.dtechsaurabh.notly.data.Note
import com.dtechsaurabh.notly.data.NoteCategory
import com.dtechsaurabh.notly.data.NotlyAppState
import com.dtechsaurabh.notly.data.Reminder
import com.dtechsaurabh.notly.ui.theme.NotlyTheme

/**
 * Deterministic data used by the @Preview functions in this package.
 */
object PreviewData {
    private const val HOUR = 60L * 60L * 1000L
    private const val DAY = 24L * HOUR
    private val now = System.currentTimeMillis()

    val notes = listOf(
        Note(
            id = "preview-1",
            title = "Welcome to Notly",
            content = "A calm home for your notes and reminders. Pin what matters and star the ideas you love.",
            category = NoteCategory.PERSONAL,
            isFavorite = true,
            isPinned = true,
            updatedAt = now - 12 * 60 * 1000L,
            createdAt = now - 12 * 60 * 1000L,
            reminderAt = now + 2 * HOUR,
            checklist = listOf(
                ChecklistItem("c1", "Explore the brand theme", isChecked = true),
                ChecklistItem("c2", "Write your first note", isChecked = true),
                ChecklistItem("c3", "Schedule a reminder", reminderAt = now + 2 * HOUR)
            )
        ),
        Note(
            id = "preview-2",
            title = "Product launch checklist",
            content = "Everything we need before shipping the update.",
            category = NoteCategory.WORK,
            isPinned = true,
            updatedAt = now - 2 * HOUR,
            createdAt = now - 2 * HOUR,
            checklist = listOf(
                ChecklistItem("c4", "Finalize the palette", isChecked = true),
                ChecklistItem("c5", "Review the notes screen"),
                ChecklistItem("c6", "Prepare release notes")
            )
        ),
        Note(
            id = "preview-3",
            title = "Design inspiration",
            content = "Deep blue gradients with warm gold accents and soft glass cards.",
            category = NoteCategory.IDEAS,
            isFavorite = true,
            updatedAt = now - 5 * HOUR,
            createdAt = now - 5 * HOUR
        ),
        Note(
            id = "preview-4",
            title = "Weekend groceries",
            content = "Oat milk, blueberries, coffee beans and something sweet for Sunday.",
            category = NoteCategory.TASKS,
            updatedAt = now - DAY,
            createdAt = now - DAY
        ),
        Note(
            id = "preview-5",
            title = "Books to read",
            content = "The Design of Everyday Things\nRefactoring UI\nDeep Work",
            category = NoteCategory.IDEAS,
            updatedAt = now - 2 * DAY,
            createdAt = now - 2 * DAY
        )
    )

    val reminders = listOf(
        Reminder("r1", "Team sync with design", "Review the new screens", now + 3 * HOUR),
        Reminder("r2", "Call mom", dueAt = now + DAY),
        Reminder("r3", "Submit expense report", "Attach receipts", now + 2 * DAY),
        Reminder("r4", "Water the plants", dueAt = now - 5 * HOUR, isDone = true)
    )

    fun appState(): NotlyAppState = NotlyAppState(
        notes = mutableStateListOf(*notes.toTypedArray()),
        reminders = mutableStateListOf(*reminders.toTypedArray())
    )
}

/**
 * Light surface wrapper used by component previews.
 */
@Composable
fun PreviewShell(content: @Composable () -> Unit) {
    NotlyTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(modifier = Modifier.padding(16.dp)) {
                content()
            }
        }
    }
}
