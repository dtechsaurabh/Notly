package com.dtechsaurabh.notly.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.dtechsaurabh.notly.data.Reminder
import com.dtechsaurabh.notly.notifications.ReminderIssue
import com.dtechsaurabh.notly.notifications.ReminderSystemStatus
import com.dtechsaurabh.notly.ui.components.EmptyState
import com.dtechsaurabh.notly.ui.components.NotlyIcons
import com.dtechsaurabh.notly.ui.components.NotlyWaveHeader
import com.dtechsaurabh.notly.ui.components.ReminderCard
import com.dtechsaurabh.notly.ui.components.SectionHeader
import com.dtechsaurabh.notly.ui.theme.NotlyColors

/**
 * Reminders screen with upcoming / completed sections and gold indicators.
 */
@Composable
fun RemindersScreen(
    upcoming: List<Reminder>,
    completed: List<Reminder>,
    onToggleDone: (String) -> Unit,
    onDelete: (String) -> Unit,
    onClearCompleted: () -> Unit,
    onOpenNote: (noteId: String, checklistItemId: String?) -> Unit,
    reminderStatus: ReminderSystemStatus,
    onFixReminderIssue: (ReminderIssue) -> Unit,
    bottomPadding: Dp,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        NotlyWaveHeader {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Reminders",
                        style = MaterialTheme.typography.headlineLarge,
                        color = NotlyColors.onHero
                    )
                    Text(
                        text = "${upcoming.size} upcoming · ${completed.size} completed",
                        style = MaterialTheme.typography.labelMedium,
                        color = NotlyColors.onHeroMuted
                    )
                }
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = NotlyIcons.Bell,
                        contentDescription = null,
                        tint = if (upcoming.isNotEmpty()) NotlyColors.accentGold else NotlyColors.onHero,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 20.dp,
                bottom = bottomPadding + 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val issue = reminderStatus.issue
            if (issue != null) {
                item(key = "reminder-status-hint") {
                    ReminderStatusHint(issue = issue, onFix = { onFixReminderIssue(issue) })
                }
            }
            item(key = "upcoming-header") {
                SectionHeader(title = "Upcoming")
            }
            if (upcoming.isEmpty()) {
                item(key = "upcoming-empty") {
                    EmptyState(
                        icon = NotlyIcons.Bell,
                        title = "All clear",
                        message = "Use the gold button to schedule a reminder."
                    )
                }
            } else {
                items(upcoming, key = { it.id }) { reminder ->
                    ReminderCard(
                        reminder = reminder,
                        onToggleDone = { onToggleDone(reminder.id) },
                        onDelete = { onDelete(reminder.id) },
                        onClick = reminder.noteId?.let { noteId ->
                            { onOpenNote(noteId, reminder.checklistItemId) }
                        },
                        canDelete = reminder.noteId == null
                    )
                }
            }

            if (completed.isNotEmpty()) {
                item(key = "completed-header") {
                    Spacer(Modifier.height(8.dp))
                    SectionHeader(
                        title = "Completed",
                        actionLabel = "Clear all",
                        onAction = onClearCompleted
                    )
                }
                items(completed, key = { it.id }) { reminder ->
                    ReminderCard(
                        reminder = reminder,
                        onToggleDone = { onToggleDone(reminder.id) },
                        onDelete = { onDelete(reminder.id) },
                        onClick = reminder.noteId?.let { noteId ->
                            { onOpenNote(noteId, reminder.checklistItemId) }
                        },
                        canDelete = reminder.noteId == null
                    )
                }
            }
        }
    }
}

/** Small banner shown when notifications, their sound or exact alarms are off. */
@Composable
private fun ReminderStatusHint(issue: ReminderIssue, onFix: () -> Unit) {
    val title = when (issue) {
        ReminderIssue.NOTIFICATIONS_DISABLED -> "Notifications are off"
        ReminderIssue.SOUND_DISABLED -> "Notification sound is off"
        ReminderIssue.EXACT_ALARMS_DISABLED -> "Allow exact alarms"
    }
    val message = when (issue) {
        ReminderIssue.NOTIFICATIONS_DISABLED -> "Allow them so reminders can reach you."
        ReminderIssue.SOUND_DISABLED -> "Turn the sound on for Notly reminders."
        ReminderIssue.EXACT_ALARMS_DISABLED -> "Otherwise reminders may arrive late."
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.secondaryContainer
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = NotlyIcons.Bell,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.80f)
                )
            }
            TextButton(onClick = onFix) {
                Text("Fix")
            }
        }
    }
}
