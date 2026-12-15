package com.dtechsaurabh.notly.ui.preview

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dtechsaurabh.notly.ui.screens.AddReminderDialog
import com.dtechsaurabh.notly.ui.screens.DateRangePickerDialog
import com.dtechsaurabh.notly.ui.screens.HomeScreen
import com.dtechsaurabh.notly.ui.screens.NoteEditorScreen
import com.dtechsaurabh.notly.ui.screens.NotesScreen
import com.dtechsaurabh.notly.ui.screens.QrScannerScreen
import com.dtechsaurabh.notly.ui.screens.ReminderPickerDialog
import com.dtechsaurabh.notly.ui.screens.RemindersScreen
import com.dtechsaurabh.notly.ui.screens.SettingsScreen
import com.dtechsaurabh.notly.ui.theme.NotlyTheme
import com.dtechsaurabh.notly.notifications.ReminderSystemStatus
import com.dtechsaurabh.notly.ui.theme.ThemeMode

private const val PHONE_WIDTH = 411
private const val PHONE_HEIGHT = 891

@Preview(
    name = "Home – light",
    widthDp = PHONE_WIDTH,
    heightDp = PHONE_HEIGHT,
    showBackground = true
)
@Preview(
    name = "Home – dark",
    widthDp = PHONE_WIDTH,
    heightDp = PHONE_HEIGHT,
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun HomeScreenPreview() {
    NotlyTheme {
        HomeScreen(
            state = PreviewData.appState(),
            onOpenNotes = {},
            onOpenReminders = {},
            onOpenSettings = {},
            onEditNote = {},
            onAddReminder = {},
            onToggleFavorite = {},
            onTogglePinned = {},
            bottomPadding = 0.dp
        )
    }
}

@Preview(
    name = "Notes – light",
    widthDp = PHONE_WIDTH,
    heightDp = PHONE_HEIGHT,
    showBackground = true
)
@Preview(
    name = "Notes – dark",
    widthDp = PHONE_WIDTH,
    heightDp = PHONE_HEIGHT,
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun NotesScreenPreview() {
    NotlyTheme {
        NotesScreen(
            notes = PreviewData.notes,
            onEditNote = {},
            onToggleFavorite = {},
            onTogglePinned = {},
            bottomPadding = 0.dp
        )
    }
}

@Preview(
    name = "Reminders – light",
    widthDp = PHONE_WIDTH,
    heightDp = PHONE_HEIGHT,
    showBackground = true
)
@Preview(
    name = "Reminders – dark",
    widthDp = PHONE_WIDTH,
    heightDp = PHONE_HEIGHT,
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun RemindersScreenPreview() {
    NotlyTheme {
        RemindersScreen(
            upcoming = PreviewData.reminders.filter { !it.isDone },
            completed = PreviewData.reminders.filter { it.isDone },
            onToggleDone = {},
            onDelete = {},
            onClearCompleted = {},
            onOpenNote = { _, _ -> },
            reminderStatus = ReminderSystemStatus(
                notificationsEnabled = true,
                soundEnabled = true,
                exactAlarmsAllowed = false
            ),
            onFixReminderIssue = {},
            bottomPadding = 0.dp
        )
    }
}

@Preview(
    name = "Settings – light",
    widthDp = PHONE_WIDTH,
    heightDp = PHONE_HEIGHT,
    showBackground = true
)
@Preview(
    name = "Settings – dark",
    widthDp = PHONE_WIDTH,
    heightDp = PHONE_HEIGHT,
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun SettingsScreenPreview() {
    NotlyTheme {
        SettingsScreen(
            noteCount = PreviewData.notes.size,
            reminderCount = PreviewData.reminders.size,
            completedReminderCount = PreviewData.reminders.count { it.isDone },
            themeMode = ThemeMode.SYSTEM,
            onThemeModeChange = {},
            onClearCompleted = {},
            onSendTestNotification = {},
            onResetAllData = {},
            bottomPadding = 0.dp
        )
    }
}

@Preview(
    name = "Editor – new note",
    widthDp = PHONE_WIDTH,
    heightDp = PHONE_HEIGHT,
    showBackground = true
)
@Composable
private fun NoteEditorNewPreview() {
    NotlyTheme {
        NoteEditorScreen(
            existing = null,
            onBack = {},
            onSave = {},
            onDelete = {}
        )
    }
}

@Preview(
    name = "Editor – edit note",
    widthDp = PHONE_WIDTH,
    heightDp = PHONE_HEIGHT,
    showBackground = true
)
@Preview(
    name = "Editor – edit note (dark)",
    widthDp = PHONE_WIDTH,
    heightDp = PHONE_HEIGHT,
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun NoteEditorEditPreview() {
    NotlyTheme {
        NoteEditorScreen(
            existing = PreviewData.notes.first(),
            onBack = {},
            onSave = {},
            onDelete = {}
        )
    }
}

@Preview(name = "Add reminder dialog", widthDp = PHONE_WIDTH, heightDp = PHONE_HEIGHT)
@Composable
private fun AddReminderDialogPreview() {
    NotlyTheme {
        AddReminderDialog(onDismiss = {}, onAdd = { _, _, _ -> })
    }
}

@Preview(name = "Date range picker", widthDp = PHONE_WIDTH, heightDp = PHONE_HEIGHT)
@Composable
private fun DateRangePickerDialogPreview() {
    NotlyTheme {
        DateRangePickerDialog(
            initialStart = null,
            initialEnd = null,
            onDismiss = {},
            onApply = { _, _ -> }
        )
    }
}

@Preview(name = "QR Scanner", widthDp = PHONE_WIDTH, heightDp = PHONE_HEIGHT, showBackground = true)
@Composable
private fun QrScannerScreenPreview() {
    NotlyTheme {
        QrScannerScreen(
            onSaveAsNote = { _, _ -> },
            onSetReminder = { _, _ -> },
            bottomPadding = 0.dp
        )
    }
}

@Preview(name = "Reminder picker", widthDp = PHONE_WIDTH, heightDp = PHONE_HEIGHT)
@Composable
private fun ReminderPickerDialogPreview() {
    NotlyTheme {
        ReminderPickerDialog(
            title = "Note reminder",
            subtitle = "Project meeting",
            initialMillis = null,
            onDismiss = {},
            onSave = {}
        )
    }
}
