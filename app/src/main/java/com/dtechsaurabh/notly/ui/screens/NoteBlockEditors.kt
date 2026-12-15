package com.dtechsaurabh.notly.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dtechsaurabh.notly.data.ChecklistBlock
import com.dtechsaurabh.notly.data.ChecklistItem
import com.dtechsaurabh.notly.data.TextBlock
import com.dtechsaurabh.notly.ui.components.NotlyDateFormat
import com.dtechsaurabh.notly.ui.components.NotlyIcons
import com.dtechsaurabh.notly.ui.components.SmallIconButton
import com.dtechsaurabh.notly.ui.theme.NotlyColors
import com.dtechsaurabh.notly.ui.theme.NotlyGradients
import java.util.UUID

/**
 * Editable paragraph inside a note. Multiple text blocks can surround
 * checklist blocks.
 */
@Composable
fun TextBlockEditor(
    block: TextBlock,
    placeholder: String,
    canDelete: Boolean,
    requestFocus: Boolean,
    onFocusHandled: () -> Unit,
    onTextChange: (String) -> Unit,
    onDelete: () -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(requestFocus) {
        if (requestFocus) {
            focusRequester.requestFocus()
            onFocusHandled()
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.Top
    ) {
        BasicTextField(
            value = block.text,
            onValueChange = onTextChange,
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 24.sp
            ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            minLines = 2,
            maxLines = Int.MAX_VALUE,
            modifier = Modifier
                .weight(1f)
                .focusRequester(focusRequester),
            decorationBox = { innerTextField ->
                Box(Modifier.fillMaxWidth()) {
                    if (block.text.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                        )
                    }
                    innerTextField()
                }
            }
        )
        if (canDelete) {
            SmallIconButton(
                icon = NotlyIcons.Close,
                contentDescription = "Remove text section",
                onClick = onDelete,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.50f)
            )
        }
    }
}

/**
 * A checklist block that can live anywhere between text blocks. Items keep
 * their own reminder and checked state.
 */
@Composable
fun ChecklistBlockEditor(
    block: ChecklistBlock,
    pendingFocusId: String?,
    onFocusHandled: () -> Unit,
    onItemsChange: (List<ChecklistItem>) -> Unit,
    onRequestFocus: (String) -> Unit,
    onDeleteBlock: () -> Unit
) {
    var reminderItem by remember { mutableStateOf<ChecklistItem?>(null) }
    val completed = block.items.count { it.isChecked }
    val total = block.items.size

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        shadowElevation = 1.dp
    ) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = NotlyIcons.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Checklist",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (total > 0) {
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "$completed of $total completed",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(Modifier.weight(1f))
                SmallIconButton(
                    icon = NotlyIcons.Close,
                    contentDescription = "Remove checklist",
                    onClick = onDeleteBlock,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.60f)
                )
            }

            if (total > 0) {
                Spacer(Modifier.height(6.dp))
                ChecklistProgress(completed = completed, total = total)
            }
            Spacer(Modifier.height(4.dp))

            block.items.forEach { item ->
                key(item.id) {
                    ChecklistItemRow(
                        item = item,
                        requestFocus = pendingFocusId == item.id,
                        onFocusHandled = onFocusHandled,
                        onCheckedChange = {
                            onItemsChange(
                                block.items.map {
                                    if (it.id == item.id) it.copy(isChecked = !it.isChecked) else it
                                }
                            )
                        },
                        onTextChange = { text ->
                            onItemsChange(
                                block.items.map {
                                    if (it.id == item.id) it.copy(text = text) else it
                                }
                            )
                        },
                        onReminderClick = { reminderItem = item },
                        onDelete = { onItemsChange(block.items.filterNot { it.id == item.id }) }
                    )
                }
            }

            Spacer(Modifier.height(4.dp))
            AddItemButton(text = "Add item") {
                val id = UUID.randomUUID().toString()
                onItemsChange(block.items + ChecklistItem(id = id, text = ""))
                onRequestFocus(id)
            }
        }
    }

    reminderItem?.let { item ->
        ReminderPickerDialog(
            title = "Item reminder",
            subtitle = item.text.ifBlank { "Checklist item" },
            initialMillis = item.reminderAt,
            onDismiss = { reminderItem = null },
            onSave = { millis ->
                onItemsChange(
                    block.items.map {
                        if (it.id == item.id) it.copy(reminderAt = millis) else it
                    }
                )
                reminderItem = null
            }
        )
    }
}

@Composable
private fun ChecklistItemRow(
    item: ChecklistItem,
    requestFocus: Boolean,
    onFocusHandled: () -> Unit,
    onCheckedChange: () -> Unit,
    onTextChange: (String) -> Unit,
    onReminderClick: () -> Unit,
    onDelete: () -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(requestFocus) {
        if (requestFocus) {
            focusRequester.requestFocus()
            onFocusHandled()
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .padding(top = 2.dp)
                .size(24.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(
                    if (item.isChecked) {
                        NotlyGradients.gold
                    } else {
                        SolidColor(Color.Transparent)
                    }
                )
                .border(
                    width = 1.5.dp,
                    color = if (item.isChecked) Color.Transparent else MaterialTheme.colorScheme.outline,
                    shape = RoundedCornerShape(8.dp)
                )
                .clickable(
                    role = Role.Checkbox,
                    onClickLabel = if (item.isChecked) "Mark item as pending" else "Mark item as done",
                    onClick = onCheckedChange
                ),
            contentAlignment = Alignment.Center
        ) {
            if (item.isChecked) {
                Icon(
                    imageVector = NotlyIcons.Check,
                    contentDescription = null,
                    tint = NotlyColors.deepShadow,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(Modifier.width(10.dp))

        Column(Modifier.weight(1f)) {
            BasicTextField(
                value = item.text,
                onValueChange = onTextChange,
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    color = if (item.isChecked) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    textDecoration = if (item.isChecked) TextDecoration.LineThrough else null
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester),
                decorationBox = { innerTextField ->
                    Box(Modifier.fillMaxWidth()) {
                        if (item.text.isEmpty()) {
                            Text(
                                text = "Checklist item",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                            )
                        }
                        innerTextField()
                    }
                }
            )
            if (item.reminderAt != null) {
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = NotlyIcons.Bell,
                        contentDescription = null,
                        tint = NotlyColors.accentAmber,
                        modifier = Modifier.size(11.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = NotlyDateFormat.compactDateTime(item.reminderAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        SmallIconButton(
            icon = NotlyIcons.Bell,
            contentDescription = if (item.reminderAt != null) "Edit item reminder" else "Add item reminder",
            onClick = onReminderClick,
            tint = if (item.reminderAt != null) {
                NotlyColors.bellShadow
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.50f)
            },
            background = if (item.reminderAt != null) {
                NotlyColors.paleGold.copy(alpha = 0.55f)
            } else {
                Color.Transparent
            }
        )
        SmallIconButton(
            icon = NotlyIcons.Close,
            contentDescription = "Delete checklist item",
            onClick = onDelete,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.60f)
        )
    }
}

@Composable
private fun ChecklistProgress(completed: Int, total: Int) {
    val fraction = if (total == 0) 0f else completed.toFloat() / total
    val complete = total > 0 && completed == total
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

@Composable
private fun AddItemButton(text: String, onClick: () -> Unit) {
    val shape = RoundedCornerShape(50)
    Row(
        modifier = Modifier
            .clip(shape)
            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.50f), shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = NotlyIcons.Add,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(15.dp)
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}
