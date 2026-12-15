package com.dtechsaurabh.notly.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.activity.compose.BackHandler
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dtechsaurabh.notly.data.ChecklistBlock
import com.dtechsaurabh.notly.data.Note
import com.dtechsaurabh.notly.data.NoteBlock
import com.dtechsaurabh.notly.data.NoteCategory
import com.dtechsaurabh.notly.data.TextBlock
import com.dtechsaurabh.notly.data.checklistItems
import com.dtechsaurabh.notly.data.cleanBlocks
import com.dtechsaurabh.notly.data.decodeBlocks
import com.dtechsaurabh.notly.data.encodeBlocks
import com.dtechsaurabh.notly.data.legacyBlocks
import com.dtechsaurabh.notly.data.plainText
import com.dtechsaurabh.notly.ui.components.GradientButton
import com.dtechsaurabh.notly.ui.components.HeaderIconButton
import com.dtechsaurabh.notly.ui.components.NotlyControlChip
import com.dtechsaurabh.notly.ui.components.NotlyDateFormat
import com.dtechsaurabh.notly.ui.components.NotlyIcons
import com.dtechsaurabh.notly.ui.components.indicatorColor
import com.dtechsaurabh.notly.ui.theme.NotlyColors
import com.dtechsaurabh.notly.ui.theme.NotlyGradients
import java.util.UUID

private val BlocksSaver = Saver<SnapshotStateList<NoteBlock>, String>(
    save = { encodeBlocks(it) },
    restore = { raw -> mutableStateListOf(*decodeBlocks(raw).toTypedArray()) }
)

/**
 * Note editor for both new and existing notes.
 *
 * A note is an ordered list of blocks (text / checklist), so checklists can be
 * placed anywhere between paragraphs. Reminders can be attached to the whole
 * note or to individual checklist items.
 */
@Composable
fun NoteEditorScreen(
    existing: Note?,
    onBack: () -> Unit,
    onSave: (Note) -> Unit,
    onDelete: (String) -> Unit,
    initialChecklistItemId: String? = null,
    prefillTitle: String = "",
    prefillContent: String = "",
    modifier: Modifier = Modifier
) {
    var title by rememberSaveable(existing?.id) {
        mutableStateOf(existing?.title ?: prefillTitle)
    }
    var category by rememberSaveable(existing?.id) {
        mutableStateOf(existing?.category ?: NoteCategory.PERSONAL)
    }
    var favorite by rememberSaveable(existing?.id) { mutableStateOf(existing?.isFavorite ?: false) }
    var pinned by rememberSaveable(existing?.id) { mutableStateOf(existing?.isPinned ?: false) }
    var reminderAt by rememberSaveable(existing?.id) { mutableStateOf(existing?.reminderAt ?: 0L) }
    var pendingFocusId by rememberSaveable { mutableStateOf(initialChecklistItemId) }
    var showNoteReminderPicker by remember { mutableStateOf(false) }
    var showCategoryMenu by remember { mutableStateOf(false) }
    var showAddMenu by remember { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    var isDirty by rememberSaveable(existing?.id) { mutableStateOf(false) }
    var showUnsavedDialog by rememberSaveable { mutableStateOf(false) }

    val blocks = rememberSaveable(existing?.id, saver = BlocksSaver) {
        mutableStateListOf<NoteBlock>().apply {
            addAll(
                existing?.blocks.orEmpty().ifEmpty {
                    // Notes built outside the codec may only have content/checklist.
                    legacyBlocks(
                        existing?.content ?: prefillContent,
                        existing?.checklist.orEmpty()
                    ).ifEmpty { listOf(TextBlock(id = UUID.randomUUID().toString())) }
                }
            )
        }
    }

    val visibleBlocks = blocks.toList().cleanBlocks()
    val visibleChecklist = visibleBlocks.checklistItems()
    val visibleContent = visibleBlocks.plainText()
    val canSave = title.isNotBlank() ||
        visibleContent.isNotBlank() ||
        visibleChecklist.any { it.text.isNotBlank() || it.reminderAt != null } ||
        reminderAt > 0L

    fun addTextBlock() {
        val id = UUID.randomUUID().toString()
        blocks.add(TextBlock(id = id))
        pendingFocusId = id
        isDirty = true
    }

    fun addChecklistBlock() {
        blocks.add(ChecklistBlock(id = UUID.randomUUID().toString()))
        isDirty = true
    }

    fun saveNote() {
        val savedBlocks = blocks.toList().cleanBlocks()
        val now = System.currentTimeMillis()
        onSave(
            Note(
                id = existing?.id ?: UUID.randomUUID().toString(),
                title = title.trim().ifBlank { "Untitled note" },
                content = savedBlocks.plainText(),
                category = category,
                isFavorite = favorite,
                isPinned = pinned,
                updatedAt = now,
                createdAt = existing?.createdAt ?: now,
                checklist = savedBlocks.checklistItems(),
                blocks = savedBlocks,
                reminderAt = reminderAt.takeIf { it > 0L }
            )
        )
    }

    /** Asks before throwing away unsaved edits. */
    fun requestClose() {
        if (isDirty) showUnsavedDialog = true else onBack()
    }

    BackHandler(onBack = ::requestClose)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .imePadding()
    ) {
        // ── Header ───────────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(NotlyGradients.actionBlue)
        ) {
            Row(
                modifier = Modifier
                    .statusBarsPadding()
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HeaderIconButton(
                    icon = NotlyIcons.ArrowBack,
                    contentDescription = "Back",
                    onClick = ::requestClose
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (existing == null) "New note" else "Edit note",
                    style = MaterialTheme.typography.titleMedium,
                    color = NotlyColors.onHero,
                    modifier = Modifier.weight(1f)
                )
                HeaderIconButton(
                    icon = if (favorite) NotlyIcons.Star else NotlyIcons.StarBorder,
                    contentDescription = "Toggle favorite",
                    onClick = {
                        favorite = !favorite
                        isDirty = true
                    },
                    tint = if (favorite) NotlyColors.accentGold else NotlyColors.onHero
                )
                Spacer(Modifier.width(4.dp))
                HeaderIconButton(
                    icon = NotlyIcons.Pin,
                    contentDescription = "Toggle pin",
                    onClick = {
                        pinned = !pinned
                        isDirty = true
                    },
                    tint = if (pinned) NotlyColors.accentGold else NotlyColors.onHero
                )
                if (existing != null) {
                    Spacer(Modifier.width(4.dp))
                    Box {
                        HeaderIconButton(
                            icon = NotlyIcons.MoreVert,
                            contentDescription = "More options",
                            onClick = { showMoreMenu = true }
                        )
                        DropdownMenu(
                            expanded = showMoreMenu,
                            onDismissRequest = { showMoreMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = NotlyIcons.Delete,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Text(
                                            text = "Delete note",
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                },
                                onClick = {
                                    showMoreMenu = false
                                    confirmDelete = true
                                }
                            )
                        }
                    }
                }
            }
        }

        // ── Writing area ─────────────────────────────────────────────────
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            BasicTextField(
                value = title,
                onValueChange = {
                    title = it
                    isDirty = true
                },
                textStyle = MaterialTheme.typography.headlineMedium.copy(
                    color = MaterialTheme.colorScheme.onSurface
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                maxLines = 3,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp, bottom = 14.dp),
                decorationBox = { innerTextField ->
                    Box(Modifier.fillMaxWidth()) {
                        if (title.isEmpty()) {
                            Text(
                                text = "Give your note a title...",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                            )
                        }
                        innerTextField()
                    }
                }
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            )
            Spacer(Modifier.height(8.dp))

            blocks.forEach { block ->
                key(block.id) {
                    when (block) {
                        is TextBlock -> TextBlockEditor(
                            block = block,
                            placeholder = if (blocks.firstOrNull()?.id == block.id) {
                                "Start writing your thoughts..."
                            } else {
                                "Continue writing..."
                            },
                            canDelete = blocks.size > 1,
                            requestFocus = pendingFocusId == block.id,
                            onFocusHandled = { pendingFocusId = null },
                            onTextChange = { text ->
                                val index = blocks.indexOfFirst { it.id == block.id }
                                if (index >= 0) {
                                    blocks[index] = TextBlock(id = block.id, text = text)
                                    isDirty = true
                                }
                            },
                            onDelete = {
                                blocks.removeAll { it.id == block.id }
                                isDirty = true
                            }
                        )

                        is ChecklistBlock -> ChecklistBlockEditor(
                            block = block,
                            pendingFocusId = pendingFocusId,
                            onFocusHandled = { pendingFocusId = null },
                            onItemsChange = { items ->
                                val index = blocks.indexOfFirst { it.id == block.id }
                                if (index >= 0) {
                                    blocks[index] = ChecklistBlock(id = block.id, items = items)
                                    isDirty = true
                                }
                            },
                            onRequestFocus = { pendingFocusId = it },
                            onDeleteBlock = {
                                blocks.removeAll { it.id == block.id }
                                isDirty = true
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Box {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.50f),
                            shape = RoundedCornerShape(50)
                        )
                        .clickable(role = Role.Button) { showAddMenu = true }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = NotlyIcons.Add,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Add content",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                DropdownMenu(
                    expanded = showAddMenu,
                    onDismissRequest = { showAddMenu = false }
                ) {
                    DropdownMenuItem(
                        text = { MenuOption(NotlyIcons.Edit, "Add text") },
                        onClick = {
                            showAddMenu = false
                            addTextBlock()
                        }
                    )
                    DropdownMenuItem(
                        text = { MenuOption(NotlyIcons.CheckCircle, "Add checklist") },
                        onClick = {
                            showAddMenu = false
                            addChecklistBlock()
                        }
                    )
                    DropdownMenuItem(
                        text = { MenuOption(NotlyIcons.Bell, "Add reminder") },
                        onClick = {
                            showAddMenu = false
                            showNoteReminderPicker = true
                        }
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
        }

        // ── Bottom controls ──────────────────────────────────────────────
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 12.dp
        ) {
            Column(
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.weight(1f)) {
                        NotlyControlChip(
                            label = category.label,
                            leading = {
                                Box(
                                    Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(category.indicatorColor())
                                )
                            },
                            trailing = NotlyIcons.ChevronDown,
                            onClick = { showCategoryMenu = true },
                            modifier = Modifier.fillMaxWidth()
                        )
                        DropdownMenu(
                            expanded = showCategoryMenu,
                            onDismissRequest = { showCategoryMenu = false }
                        ) {
                            NoteCategory.entries.forEach { entry ->
                                DropdownMenuItem(
                                    text = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(entry.indicatorColor())
                                            )
                                            Spacer(Modifier.width(10.dp))
                                            Text(entry.label)
                                        }
                                    },
                                    onClick = {
                                        category = entry
                                        isDirty = true
                                        showCategoryMenu = false
                                    }
                                )
                            }
                        }
                    }

                    Box(Modifier.weight(1f)) {
                        val hasReminder = reminderAt > 0L
                        NotlyControlChip(
                            label = if (hasReminder) {
                                NotlyDateFormat.compactDateTime(reminderAt)
                            } else {
                                "Reminder"
                            },
                            leading = {
                                Icon(
                                    imageVector = NotlyIcons.Bell,
                                    contentDescription = null,
                                    tint = if (hasReminder) {
                                        NotlyColors.bellShadow
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            onClick = { showNoteReminderPicker = true },
                            highlighted = hasReminder,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                GradientButton(
                    text = if (existing == null) "Save note" else "Update note",
                    icon = NotlyIcons.Check,
                    enabled = canSave,
                    onClick = { saveNote() },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (showNoteReminderPicker) {
        ReminderPickerDialog(
            title = "Note reminder",
            subtitle = title.ifBlank { "Untitled note" },
            initialMillis = reminderAt.takeIf { it > 0L },
            onDismiss = { showNoteReminderPicker = false },
            onSave = { millis ->
                reminderAt = millis ?: 0L
                isDirty = true
                showNoteReminderPicker = false
            }
        )
    }

    if (showUnsavedDialog) {
        AlertDialog(
            onDismissRequest = { showUnsavedDialog = false },
            title = {
                Text(
                    text = "Save changes?",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = "Do you want to save your changes before leaving?",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Row {
                    TextButton(onClick = { showUnsavedDialog = false }) {
                        Text(
                            text = "Cancel",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (canSave) {
                        TextButton(
                            onClick = {
                                showUnsavedDialog = false
                                saveNote()
                            }
                        ) {
                            Text(
                                text = "Save",
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showUnsavedDialog = false
                        onBack()
                    }
                ) {
                    Text(
                        text = "Discard",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        )
    }

    if (confirmDelete && existing != null) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = {
                Text(
                    text = "Delete note?",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = "“${existing.title}” will be permanently removed.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmDelete = false
                        onDelete(existing.id)
                    }
                ) {
                    Text(
                        text = "Delete",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) {
                    Text(
                        text = "Cancel",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        )
    }
}

@Composable
private fun MenuOption(icon: ImageVector, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
