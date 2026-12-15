package com.dtechsaurabh.notly.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.dtechsaurabh.notly.ui.components.GradientButton
import com.dtechsaurabh.notly.ui.components.NotlyChip
import com.dtechsaurabh.notly.ui.components.NotlyDateFormat
import com.dtechsaurabh.notly.ui.components.NotlyIcons
import com.dtechsaurabh.notly.ui.components.NotlyTextField
import com.dtechsaurabh.notly.ui.theme.NotlyColors
import com.dtechsaurabh.notly.ui.theme.NotlyGradients
import java.util.Calendar

/**
 * Quick scheduling options offered by the "New reminder" dialog.
 */
enum class QuickDue(val label: String) {
    IN_AN_HOUR("In 1 hour"),
    THIS_EVENING("This evening"),
    TOMORROW("Tomorrow 9 AM"),
    NEXT_WEEK("Next week");

    fun dueAt(): Long {
        val calendar = Calendar.getInstance()
        when (this) {
            IN_AN_HOUR -> calendar.add(Calendar.HOUR_OF_DAY, 1)
            THIS_EVENING -> {
                calendar.set(Calendar.HOUR_OF_DAY, 18)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                if (calendar.timeInMillis <= System.currentTimeMillis()) {
                    calendar.add(Calendar.DAY_OF_MONTH, 1)
                }
            }
            TOMORROW -> {
                calendar.add(Calendar.DAY_OF_MONTH, 1)
                calendar.set(Calendar.HOUR_OF_DAY, 9)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
            }
            NEXT_WEEK -> {
                calendar.add(Calendar.DAY_OF_MONTH, 7)
                calendar.set(Calendar.HOUR_OF_DAY, 9)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
            }
        }
        return calendar.timeInMillis
    }
}

/**
 * Rounded dialogue used to create a new reminder.
 */
@Composable
fun AddReminderDialog(
    onDismiss: () -> Unit,
    onAdd: (title: String, note: String, dueAt: Long) -> Unit,
    initialTitle: String = "",
    initialNote: String = ""
) {
    var title by rememberSaveable { mutableStateOf(initialTitle) }
    var note by rememberSaveable { mutableStateOf(initialNote) }
    var quick by rememberSaveable { mutableStateOf(QuickDue.IN_AN_HOUR) }
    var customDueAt by rememberSaveable { mutableStateOf(0L) }
    var showTimePicker by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(Modifier.padding(24.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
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
                    Spacer(Modifier.size(12.dp))
                    Column {
                        Text(
                            text = "New reminder",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "We'll keep it at the top of your list.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(18.dp))
                NotlyTextField(
                    value = title,
                    onValueChange = { title = it },
                    placeholder = "What should we remind you about?",
                    singleLine = true
                )
                Spacer(Modifier.height(10.dp))
                NotlyTextField(
                    value = note,
                    onValueChange = { note = it },
                    placeholder = "Add a note (optional)",
                    singleLine = true
                )
                Spacer(Modifier.height(18.dp))
                Text(
                    text = "When",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickDue.entries.forEach { option ->
                        NotlyChip(
                            label = option.label,
                            selected = customDueAt == 0L && quick == option,
                            onClick = {
                                quick = option
                                customDueAt = 0L
                            }
                        )
                    }
                    NotlyChip(
                        label = if (customDueAt > 0L) {
                            NotlyDateFormat.compactDateTime(customDueAt)
                        } else {
                            "Custom…"
                        },
                        selected = customDueAt > 0L,
                        onClick = { showTimePicker = true }
                    )
                }
                Spacer(Modifier.height(22.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .height(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .border(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.outline,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable(onClick = onDismiss)
                            .padding(horizontal = 18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Cancel",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    GradientButton(
                        text = "Add reminder",
                        onClick = {
                            val dueAt = if (customDueAt > 0L) customDueAt else quick.dueAt()
                            onAdd(title.trim(), note.trim(), dueAt)
                        },
                        enabled = title.isNotBlank(),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    if (showTimePicker) {
        ReminderPickerDialog(
            title = "Reminder time",
            subtitle = title.ifBlank { "New reminder" },
            initialMillis = customDueAt.takeIf { it > 0L },
            onDismiss = { showTimePicker = false },
            onSave = { millis ->
                customDueAt = millis ?: 0L
                showTimePicker = false
            }
        )
    }
}
