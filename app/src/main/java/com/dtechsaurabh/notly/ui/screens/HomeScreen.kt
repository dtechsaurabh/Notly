package com.dtechsaurabh.notly.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.dtechsaurabh.notly.R
import com.dtechsaurabh.notly.data.NotlyAppState
import com.dtechsaurabh.notly.ui.components.AppLogoMark
import com.dtechsaurabh.notly.ui.components.DeveloperCredit
import com.dtechsaurabh.notly.ui.components.HeaderIconButton
import com.dtechsaurabh.notly.ui.components.NoteCard
import com.dtechsaurabh.notly.ui.components.NotlyDateFormat
import com.dtechsaurabh.notly.ui.components.NotlyIcons
import com.dtechsaurabh.notly.ui.components.NotlyWaveHeader
import com.dtechsaurabh.notly.ui.components.ReminderCard
import com.dtechsaurabh.notly.ui.components.SectionHeader
import com.dtechsaurabh.notly.ui.theme.NotlyColors
import com.dtechsaurabh.notly.ui.theme.NotlyGradients

/**
 * Premium blue gradient dashboard with quick access, pinned notes and the next
 * upcoming reminder.
 */
@Composable
fun HomeScreen(
    state: NotlyAppState,
    onOpenNotes: () -> Unit,
    onOpenReminders: () -> Unit,
    onOpenSettings: () -> Unit,
    onEditNote: (String) -> Unit,
    onAddReminder: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onTogglePinned: (String) -> Unit,
    bottomPadding: Dp,
    modifier: Modifier = Modifier
) {
    val pinned = state.notes.filter { it.isPinned }
    val recent = state.notes
        .filterNot { it.isPinned }
        .sortedByDescending { it.updatedAt }
        .take(3)
    val nextReminder = state.upcomingReminders.firstOrNull()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        NotlyWaveHeader {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AppLogoMark(size = 42.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineMedium,
                        color = NotlyColors.onHero
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stringResource(R.string.app_subtitle),
                            style = MaterialTheme.typography.labelMedium,
                            color = NotlyColors.onHeroMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(Modifier.width(8.dp))
                        DeveloperCredit(onGlass = true)
                    }
                }
                HeaderIconButton(
                    icon = NotlyIcons.Settings,
                    contentDescription = "Open settings",
                    onClick = onOpenSettings
                )
            }
            Spacer(Modifier.height(20.dp))
            Text(
                text = NotlyDateFormat.greeting().uppercase(),
                style = MaterialTheme.typography.labelMedium,
                letterSpacing = 1.2.sp,
                fontWeight = FontWeight.SemiBold,
                color = NotlyColors.onHeroMuted
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Welcome back",
                style = MaterialTheme.typography.headlineLarge,
                color = NotlyColors.onHero
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Your ideas, beautifully organized.",
                style = MaterialTheme.typography.bodyMedium,
                color = NotlyColors.onHero.copy(alpha = 0.78f)
            )
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickAccessCard(
                    modifier = Modifier.weight(1f),
                    icon = NotlyIcons.Note,
                    label = "Notes",
                    value = "${state.notes.size} saved",
                    onClick = onOpenNotes
                )
                QuickAccessCard(
                    modifier = Modifier.weight(1f),
                    icon = NotlyIcons.Bell,
                    label = "Reminders",
                    value = "${state.upcomingReminders.size} upcoming",
                    gold = true,
                    onClick = onOpenReminders
                )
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (pinned.isNotEmpty()) {
                item(key = "pinned-header") {
                    SectionHeader(
                        title = "Pinned",
                        actionLabel = "See all",
                        onAction = onOpenNotes
                    )
                }
                item(key = "pinned-row") {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(pinned, key = { it.id }) { note ->
                            NoteCard(
                                note = note,
                                onClick = { onEditNote(note.id) },
                                onToggleFavorite = { onToggleFavorite(note.id) },
                                onTogglePinned = { onTogglePinned(note.id) },
                                modifier = Modifier.width(292.dp)
                            )
                        }
                    }
                }
            }

            item(key = "reminder-header") {
                SectionHeader(
                    title = "Upcoming reminder",
                    actionLabel = "View all",
                    onAction = onOpenReminders
                )
            }
            item(key = "reminder-next") {
                if (nextReminder != null) {
                    ReminderCard(
                        reminder = nextReminder,
                        onToggleDone = { state.toggleReminderDone(nextReminder.id) },
                        onDelete = { state.deleteReminder(nextReminder.id) }
                    )
                } else {
                    NoReminderCard(onAddReminder = onAddReminder)
                }
            }

            item(key = "recent-header") {
                if (recent.isNotEmpty()) {
                    SectionHeader(
                        title = "Recent notes",
                        actionLabel = "All notes",
                        onAction = onOpenNotes
                    )
                }
            }
            items(recent, key = { it.id }) { note ->
                NoteCard(
                    note = note,
                    onClick = { onEditNote(note.id) },
                    onToggleFavorite = { onToggleFavorite(note.id) },
                    onTogglePinned = { onTogglePinned(note.id) }
                )
            }
        }
    }
}

@Composable
private fun QuickAccessCard(
    icon: ImageVector,
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    gold: Boolean = false
) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier = modifier
            .clip(shape)
            .background(Color.White.copy(alpha = 0.14f))
            .border(1.dp, NotlyColors.glassBorder.copy(alpha = 0.55f), shape)
            .clickable(
                role = Role.Button,
                onClickLabel = "$label, $value",
                onClick = onClick
            )
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    if (gold) {
                        NotlyGradients.goldSoft
                    } else {
                        SolidColor(Color.White.copy(alpha = 0.18f))
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (gold) NotlyColors.bellShadow else NotlyColors.onHero,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.width(10.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = NotlyColors.onHero
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelSmall,
                color = NotlyColors.onHero.copy(alpha = 0.72f)
            )
        }
    }
}

@Composable
private fun NoReminderCard(onAddReminder: () -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Surface(
        onClick = onAddReminder,
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, NotlyColors.accentGold.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(NotlyGradients.goldSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = NotlyIcons.Bell,
                    contentDescription = null,
                    tint = NotlyColors.bellShadow,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = "No reminders yet",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Tap to schedule your first one",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = NotlyIcons.Add,
                contentDescription = null,
                tint = NotlyColors.accentAmber,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
