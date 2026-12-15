package com.dtechsaurabh.notly.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dtechsaurabh.notly.data.Note
import com.dtechsaurabh.notly.data.NoteCategory
import com.dtechsaurabh.notly.ui.theme.NotlyColors
import com.dtechsaurabh.notly.ui.theme.NotlyDimens
import com.dtechsaurabh.notly.ui.theme.NotlyGradients

/**
 * Blue dot color for a note category. Kept in the UI layer so the data model
 * stays free of styling concerns.
 */
fun NoteCategory.indicatorColor(): Color = when (this) {
    NoteCategory.PERSONAL -> NotlyColors.royalBlue
    NoteCategory.WORK -> NotlyColors.deepWaveBright
    NoteCategory.IDEAS -> NotlyColors.cyanHighlight
    NoteCategory.TASKS -> NotlyColors.lightWave
    NoteCategory.STUDY -> NotlyColors.secondaryWave
    NoteCategory.MONEY -> NotlyColors.accentAmber
}

/**
 * White / ice-blue note card with a category indicator, gold favorite star and
 * gold pin accent.
 */
@Composable
fun NoteCard(
    note: Note,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onTogglePinned: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(NotlyDimens.cardRadius)
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
    ) {
        Column(modifier = Modifier.padding(NotlyDimens.cardPadding)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(width = 4.dp, height = 16.dp)
                        .clip(RoundedCornerShape(50))
                        .background(note.category.indicatorColor())
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = note.category.label.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 1.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.weight(1f))
                SmallIconButton(
                    icon = NotlyIcons.Pin,
                    contentDescription = if (note.isPinned) "Unpin note" else "Pin note",
                    onClick = onTogglePinned,
                    tint = if (note.isPinned) NotlyColors.bellShadow else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                    background = if (note.isPinned) NotlyColors.paleGold.copy(alpha = 0.55f) else Color.Transparent
                )
                Spacer(Modifier.width(2.dp))
                SmallIconButton(
                    icon = if (note.isFavorite) NotlyIcons.Star else NotlyIcons.StarBorder,
                    contentDescription = if (note.isFavorite) "Remove from favorites" else "Add to favorites",
                    onClick = onToggleFavorite,
                    tint = if (note.isFavorite) NotlyColors.accentAmber else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = note.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (note.content.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = note.content.replace('\n', ' '),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (note.hasChecklist) {
                ChecklistProgress(note = note)
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = NotlyDateFormat.noteTimestamp(note.updatedAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f)
                )
                if (note.reminderAt != null) {
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = NotlyIcons.Bell,
                        contentDescription = "Reminder set",
                        tint = NotlyColors.accentAmber,
                        modifier = Modifier.size(12.dp)
                    )
                }
                Spacer(Modifier.weight(1f))
                if (note.isPinned) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(NotlyColors.paleGold.copy(alpha = 0.55f))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "Pinned",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = NotlyColors.bellShadow
                        )
                    }
                }
            }
        }
    }
}

/**
 * Compact checklist progress (count + thin bar) shown on cards that contain
 * checklist items. Gold when everything is done.
 */
@Composable
private fun ChecklistProgress(note: Note) {
    val total = note.checklist.size
    val done = note.completedChecklistCount
    val fraction = if (total == 0) 0f else done.toFloat() / total
    val complete = total > 0 && done == total

    Spacer(Modifier.height(10.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = NotlyIcons.CheckCircle,
            contentDescription = null,
            tint = if (complete) NotlyColors.accentAmber else MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(14.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = "$done of $total completed",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.weight(1f))
        Text(
            text = "${(fraction * 100).toInt()}%",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = if (complete) NotlyColors.accentAmber else MaterialTheme.colorScheme.primary
        )
    }
    Spacer(Modifier.height(6.dp))
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(4.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction)
                .height(4.dp)
                .clip(CircleShape)
                .background(if (complete) NotlyGradients.gold else NotlyGradients.actionBlue)
        )
    }
}
