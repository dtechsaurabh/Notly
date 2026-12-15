package com.dtechsaurabh.notly

import android.app.Activity
import android.Manifest
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import android.view.ViewTreeObserver
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import com.dtechsaurabh.notly.data.NotlyAppState
import com.dtechsaurabh.notly.data.NotlyStorage
import com.dtechsaurabh.notly.data.rememberNotlyAppState
import com.dtechsaurabh.notly.notifications.ExactAlarmSupport
import com.dtechsaurabh.notly.notifications.NotlyNotifications
import com.dtechsaurabh.notly.notifications.ReminderIssue
import com.dtechsaurabh.notly.notifications.ReminderScheduler
import com.dtechsaurabh.notly.notifications.readReminderSystemStatus
import com.dtechsaurabh.notly.ui.components.NotlyBottomBar
import com.dtechsaurabh.notly.ui.components.NotlyFab
import com.dtechsaurabh.notly.ui.components.NotlyIcons
import com.dtechsaurabh.notly.ui.navigation.NotlyTab
import com.dtechsaurabh.notly.ui.screens.AddReminderDialog
import com.dtechsaurabh.notly.ui.screens.HomeScreen
import com.dtechsaurabh.notly.ui.screens.NoteEditorScreen
import com.dtechsaurabh.notly.ui.screens.NotesScreen
import com.dtechsaurabh.notly.ui.screens.QrScannerScreen
import com.dtechsaurabh.notly.ui.screens.RemindersScreen
import com.dtechsaurabh.notly.ui.screens.SettingsScreen
import com.dtechsaurabh.notly.ui.theme.NotlyTheme
import com.dtechsaurabh.notly.ui.theme.ThemeMode

/**
 * Root Notly application: owns navigation, the theme preference and the
 * in-memory note/reminder state.
 */
@Composable
fun NotlyApp() {
    val state: NotlyAppState = rememberNotlyAppState()
    val context = LocalContext.current
    val storage = remember(context) { NotlyStorage(context.applicationContext) }
    var themeMode by rememberSaveable {
        mutableStateOf(
            ThemeMode.entries.firstOrNull { it.name == storage.loadThemeModeName() }
                ?: ThemeMode.SYSTEM
        )
    }
    LaunchedEffect(themeMode) { storage.saveThemeModeName(themeMode.name) }

    // Ask for notification permission once (Android 13+) so reminders can be posted.
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // Keep the system alarms in sync with the reminders (date + 2-minute early alarm).
    val remindersSnapshot = state.reminders.toList()
    LaunchedEffect(remindersSnapshot) {
        ReminderScheduler.sync(context.applicationContext, remindersSnapshot)
    }

    // Keep the reminder-system status fresh: re-read whenever the window
    // regains focus (e.g. after returning from system settings).
    val view = LocalView.current
    var reminderStatus by remember { mutableStateOf(readReminderSystemStatus(context)) }
    DisposableEffect(view) {
        val observer = view.viewTreeObserver
        val listener = ViewTreeObserver.OnWindowFocusChangeListener { hasFocus ->
            if (hasFocus) {
                reminderStatus = readReminderSystemStatus(context)
                ReminderScheduler.sync(context.applicationContext, state.reminders.toList())
            }
        }
        observer.addOnWindowFocusChangeListener(listener)
        onDispose { observer.removeOnWindowFocusChangeListener(listener) }
    }

    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    NotlyTheme(darkTheme = darkTheme) {
        var currentTab by rememberSaveable { mutableStateOf(NotlyTab.HOME) }
        var editorOpen by rememberSaveable { mutableStateOf(false) }
        var editorNoteId by rememberSaveable { mutableStateOf<String?>(null) }
        var editorFocusItemId by rememberSaveable { mutableStateOf<String?>(null) }
        var editorPrefillTitle by rememberSaveable { mutableStateOf("") }
        var editorPrefillContent by rememberSaveable { mutableStateOf("") }
        var showReminderDialog by rememberSaveable { mutableStateOf(false) }
        var reminderPrefillTitle by rememberSaveable { mutableStateOf("") }
        var reminderPrefillNote by rememberSaveable { mutableStateOf("") }
        val editingNote = state.noteById(editorNoteId)

        StatusBarAppearance(darkTheme = darkTheme)

        var showExitConfirm by rememberSaveable { mutableStateOf(false) }
        val activity = context.findActivity()

        // Back on a secondary tab returns Home; back on Home confirms exit.
        BackHandler(enabled = !editorOpen && currentTab != NotlyTab.HOME) {
            currentTab = NotlyTab.HOME
        }
        BackHandler(enabled = !editorOpen && currentTab == NotlyTab.HOME) {
            showExitConfirm = true
        }

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (!editorOpen) {
                    NotlyBottomBar(
                        selectedTab = currentTab,
                        onTabSelected = { currentTab = it }
                    )
                }
            },
            floatingActionButton = {
                if (!editorOpen) {
                    when (currentTab) {
                        NotlyTab.HOME, NotlyTab.NOTES -> NotlyFab(
                            icon = NotlyIcons.Add,
                            contentDescription = "Add note",
                            onClick = {
                                editorNoteId = null
                                editorFocusItemId = null
                                editorPrefillTitle = ""
                                editorPrefillContent = ""
                                editorOpen = true
                            }
                        )

                        NotlyTab.REMINDERS -> NotlyFab(
                            icon = NotlyIcons.Bell,
                            contentDescription = "Add reminder",
                            onClick = {
                                reminderPrefillTitle = ""
                                reminderPrefillNote = ""
                                showReminderDialog = true
                            }
                        )

                        NotlyTab.QR, NotlyTab.SETTINGS -> Unit
                    }
                }
            }
        ) { innerPadding ->
            val bottomPadding = innerPadding.calculateBottomPadding()
            if (editorOpen) {
                NoteEditorScreen(
                    existing = editingNote,
                    onBack = {
                        editorOpen = false
                        editorFocusItemId = null
                        editorPrefillTitle = ""
                        editorPrefillContent = ""
                    },
                    onSave = { note ->
                        if (editingNote == null) state.addNote(note) else state.updateNote(note)
                        editorOpen = false
                        editorFocusItemId = null
                        editorPrefillTitle = ""
                        editorPrefillContent = ""
                    },
                    onDelete = { noteId ->
                        state.deleteNote(noteId)
                        editorOpen = false
                        editorFocusItemId = null
                        editorPrefillTitle = ""
                        editorPrefillContent = ""
                    },
                    initialChecklistItemId = editorFocusItemId,
                    prefillTitle = editorPrefillTitle,
                    prefillContent = editorPrefillContent
                )
            } else {
                when (currentTab) {
                    NotlyTab.HOME -> HomeScreen(
                        state = state,
                        onOpenNotes = { currentTab = NotlyTab.NOTES },
                        onOpenReminders = { currentTab = NotlyTab.REMINDERS },
                        onOpenSettings = { currentTab = NotlyTab.SETTINGS },
                        onEditNote = { noteId ->
                            editorNoteId = noteId
                            editorFocusItemId = null
                            editorPrefillTitle = ""
                            editorPrefillContent = ""
                            editorOpen = true
                        },
                        onAddReminder = {
                            reminderPrefillTitle = ""
                            reminderPrefillNote = ""
                            showReminderDialog = true
                        },
                        onToggleFavorite = state::toggleFavorite,
                        onTogglePinned = state::togglePinned,
                        bottomPadding = bottomPadding
                    )

                    NotlyTab.NOTES -> NotesScreen(
                        notes = state.notes,
                        onEditNote = { noteId ->
                            editorNoteId = noteId
                            editorFocusItemId = null
                            editorPrefillTitle = ""
                            editorPrefillContent = ""
                            editorOpen = true
                        },
                        onToggleFavorite = state::toggleFavorite,
                        onTogglePinned = state::togglePinned,
                        bottomPadding = bottomPadding
                    )

                    NotlyTab.QR -> QrScannerScreen(
                        onSaveAsNote = { title, content ->
                            editorNoteId = null
                            editorFocusItemId = null
                            editorPrefillTitle = title
                            editorPrefillContent = content
                            editorOpen = true
                        },
                        onSetReminder = { title, note ->
                            reminderPrefillTitle = title
                            reminderPrefillNote = note
                            showReminderDialog = true
                        },
                        bottomPadding = bottomPadding
                    )

                    NotlyTab.REMINDERS -> RemindersScreen(
                        upcoming = state.upcomingReminders,
                        completed = state.completedReminders,
                        onToggleDone = state::toggleReminderDone,
                        onDelete = state::deleteReminder,
                        onClearCompleted = state::clearCompletedReminders,
                        onOpenNote = { noteId, checklistItemId ->
                            if (state.noteById(noteId) != null) {
                                editorNoteId = noteId
                                editorFocusItemId = checklistItemId
                                editorOpen = true
                            }
                        },
                        reminderStatus = reminderStatus,
                        onFixReminderIssue = { issue ->
                            val intent = when (issue) {
                                ReminderIssue.NOTIFICATIONS_DISABLED ->
                                    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                        .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)

                                ReminderIssue.SOUND_DISABLED ->
                                    Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS)
                                        .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                        .putExtra(Settings.EXTRA_CHANNEL_ID, NotlyNotifications.CHANNEL_ID)

                                ReminderIssue.EXACT_ALARMS_DISABLED ->
                                    ExactAlarmSupport.requestIntent(context)
                            }
                            intent?.let { context.startActivity(it) }
                        },
                        bottomPadding = bottomPadding
                    )

                    NotlyTab.SETTINGS -> SettingsScreen(
                        noteCount = state.notes.size,
                        reminderCount = state.reminders.size,
                        completedReminderCount = state.completedReminders.size,
                        themeMode = themeMode,
                        onThemeModeChange = { themeMode = it },
                        onClearCompleted = state::clearCompletedReminders,
                        onSendTestNotification = {
                            NotlyNotifications.showTestNotification(context)
                        },
                        onResetAllData = {
                            state.clearAllData()
                            themeMode = ThemeMode.SYSTEM
                            storage.clearAll()
                        },
                        bottomPadding = bottomPadding
                    )
                }
            }
        }

        if (showReminderDialog) {
            AddReminderDialog(
                onDismiss = {
                    showReminderDialog = false
                    reminderPrefillTitle = ""
                    reminderPrefillNote = ""
                },
                onAdd = { title, note, dueAt ->
                    state.addReminder(title, note, dueAt)
                    showReminderDialog = false
                    reminderPrefillTitle = ""
                    reminderPrefillNote = ""
                },
                initialTitle = reminderPrefillTitle,
                initialNote = reminderPrefillNote
            )
        }

        if (showExitConfirm) {
            AlertDialog(
                onDismissRequest = { showExitConfirm = false },
                title = {
                    Text(
                        text = "Exit Notly?",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                text = {
                    Text(
                        text = "Are you sure you want to exit the app?",
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showExitConfirm = false
                            activity?.finish()
                        }
                    ) {
                        Text("Exit")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showExitConfirm = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

/**
 * Keeps status-bar icons light (headers are always blue) and navigation-bar
 * icons in sync with the selected theme.
 */
@Composable
private fun StatusBarAppearance(darkTheme: Boolean) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context.findActivity() ?: return@SideEffect
            WindowCompat.getInsetsController(activity.window, view).apply {
                isAppearanceLightStatusBars = false
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }
}

private fun Context.findActivity(): Activity? {
    var context: Context = this
    while (context is ContextWrapper) {
        if (context is Activity) return context
        context = context.baseContext
    }
    return null
}
