package com.dtechsaurabh.notly.data

/**
 * Categories available when creating a note.
 */
enum class NoteCategory(val label: String) {
    PERSONAL("Personal"),
    WORK("Work"),
    IDEAS("Ideas"),
    TASKS("Tasks"),
    STUDY("Study"),
    MONEY("Money")
}

/**
 * A single checkbox row inside a note. The reminder is optional and belongs to
 * the item only – it never affects other items or the note reminder.
 */
data class ChecklistItem(
    val id: String,
    val text: String,
    val isChecked: Boolean = false,
    val reminderAt: Long? = null
)

/**
 * A piece of rich note content. Notes are an ordered list of blocks, so text
 * and checklists can be freely mixed (text → checklist → text → ...).
 */
sealed interface NoteBlock {
    val id: String
}

data class TextBlock(
    override val id: String,
    val text: String = ""
) : NoteBlock

data class ChecklistBlock(
    override val id: String,
    val items: List<ChecklistItem> = emptyList()
) : NoteBlock

data class Note(
    val id: String,
    val title: String,
    val content: String,
    val category: NoteCategory,
    val isFavorite: Boolean = false,
    val isPinned: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis(),
    /**
     * Creation time used for date-wise grouping and date filters. Notes stored
     * by older versions of the app did not have this field, so it defaults to
     * [updatedAt] when read back.
     */
    val createdAt: Long = updatedAt,
    /**
     * Flattened checklist items. Kept in sync with [blocks] when a note is
     * saved so cards, search and progress keep working.
     */
    val checklist: List<ChecklistItem> = emptyList(),
    /**
     * Rich editor content. Older notes without blocks are migrated on read by
     * the codec using their [content] and [checklist].
     */
    val blocks: List<NoteBlock> = emptyList(),
    /** Optional reminder timestamp for the whole note. */
    val reminderAt: Long? = null
) {
    val completedChecklistCount: Int
        get() = checklist.count { it.isChecked }

    val hasChecklist: Boolean
        get() = checklist.isNotEmpty()
}

/** All checklist items across the note's checklist blocks. */
fun List<NoteBlock>.checklistItems(): List<ChecklistItem> =
    filterIsInstance<ChecklistBlock>().flatMap { it.items }

/** Plain text of all text blocks (used for previews and search). */
fun List<NoteBlock>.plainText(): String =
    filterIsInstance<TextBlock>()
        .map { it.text.trim() }
        .filter { it.isNotEmpty() }
        .joinToString("\n\n")

/**
 * Normalizes editor content before saving: trims trailing whitespace and drops
 * checklist items that are completely empty (no text and no reminder).
 */
fun List<NoteBlock>.cleanBlocks(): List<NoteBlock> = map { block ->
    when (block) {
        is TextBlock -> block.copy(text = block.text.trimEnd())
        is ChecklistBlock -> block.copy(
            items = block.items.filter { it.text.isNotBlank() || it.reminderAt != null }
        )
    }
}

/**
 * Builds blocks for notes saved by older versions that only had a text content
 * and a flat checklist.
 */
fun legacyBlocks(content: String, checklist: List<ChecklistItem>): List<NoteBlock> = buildList {
    if (content.isNotBlank()) add(TextBlock(id = "legacy-text", text = content))
    if (checklist.isNotEmpty()) add(ChecklistBlock(id = "legacy-checklist", items = checklist))
}

data class Reminder(
    val id: String,
    val title: String,
    val note: String = "",
    val dueAt: Long,
    val isDone: Boolean = false,
    /** Set when this reminder belongs to a note. */
    val noteId: String? = null,
    /** Set when this reminder belongs to one checklist item of a note. */
    val checklistItemId: String? = null
)

/** One entry of the local QR scan history. */
data class QrHistoryEntry(
    val id: String,
    val content: String,
    val scannedAt: Long
)
