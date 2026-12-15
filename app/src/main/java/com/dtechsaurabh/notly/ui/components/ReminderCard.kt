package com.dtechsaurabh.notly.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dtechsaurabh.notly.data.Reminder
import com.dtechsaurabh.notly.ui.theme.NotlyColors
import com.dtechsaurabh.notly.ui.theme.NotlyDimens
import com.dtechsaurabh.notly.ui.theme.NotlyGradients

/**
 * Reminder card with a gold bell badge, clear due date and a gold completion
 * indicator.
 */
@Composable
fun ReminderCard(
    reminder: Reminder,
    onToggleDone: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    canDelete: Boolean = true
) {
    val done = reminder.isDone
    val overdue = !done && reminder.dueAt < System.currentTimeMillis()
    val badge = NotlyDateFormat.reminderBadge(reminder.dueAt, done)
    val shape = RoundedCornerShape(NotlyDimens.cardRadius)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier
                        .clip(shape)
                        .clickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                }
            ),
        shape = shape,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        border = BorderStroke(
            width = 1.dp,
            color = if (overdue) {
                NotlyColors.warmAmber.copy(alpha = 0.50f)
            } else {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
            }
        )
    ) {
        Row(
            modifier = Modifier.padding(NotlyDimens.cardPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (done) {
                            SolidColor(MaterialTheme.colorScheme.surfaceVariant)
                        } else {
                            NotlyGradients.goldSoft
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = NotlyIcons.Bell,
                    contentDescription = null,
                    tint = if (done) MaterialTheme.colorScheme.onSurfaceVariant else NotlyColors.bellShadow,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = reminder.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = if (done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                        textDecoration = if (done) TextDecoration.LineThrough else null,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (badge != null) {
                        Spacer(Modifier.width(6.dp))
                        ReminderBadge(text = badge, overdue = overdue)
                    }
                }
                Spacer(Modifier.size(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = NotlyIcons.Clock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = NotlyDateFormat.reminderTimestamp(reminder.dueAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (reminder.note.isNotBlank()) {
                    Spacer(Modifier.size(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (reminder.noteId != null) {
                            Icon(
                                imageVector = NotlyIcons.Note,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                        }
                        Text(
                            text = reminder.note,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (done) NotlyGradients.gold else SolidColor(Color.Transparent))
                    .border(
                        width = if (done) 0.dp else 1.5.dp,
                        color = if (done) Color.Transparent else MaterialTheme.colorScheme.outline,
                        shape = CircleShape
                    )
                    .clickable(
                        role = Role.Button,
                        onClickLabel = if (done) "Mark as pending" else "Mark as done",
                        onClick = onToggleDone
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (done) NotlyIcons.Check else NotlyIcons.Circle,
                    contentDescription = if (done) "Mark as pending" else "Mark as done",
                    tint = if (done) NotlyColors.deepShadow else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
            if (done && canDelete) {
                SmallIconButton(
                    icon = NotlyIcons.Delete,
                    contentDescription = "Delete reminder",
                    onClick = onDelete,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                )
            }
        }
    }
}

@Composable
private fun ReminderBadge(text: String, overdue: Boolean) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(
                if (overdue) NotlyColors.warmAmber.copy(alpha = 0.16f) else NotlyColors.paleGold
            )
            .padding(horizontal = 7.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = if (overdue) NotlyColors.burntOrange else NotlyColors.bellShadow
        )
    }
}
