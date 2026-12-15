package com.dtechsaurabh.notly.data

import java.net.URLDecoder
import java.net.URLEncoder

/**
 * Dependency-free encoding for the in-memory models.
 *
 * Each record is a set of URL-encoded fields joined by separators that can
 * never appear inside a field, so arbitrary text (newlines, pipes, emoji,
 * non-latin scripts) round-trips safely.
 *
 * Note records are versioned by field count:
 *  - v1: 7 fields  – id, title, content, category, favorite, pinned, updatedAt
 *  - v2: 9 fields  – …v1 + createdAt + encoded checklist
 *  - v3: 11 fields – …v2 + encoded blocks + reminderAt
 * Decoding tolerates every version, so notes stored by older builds keep
 * working and are never lost.
 */
private const val FIELD_SEPARATOR = "|"
private const val RECORD_SEPARATOR = "\n"
private const val CHECKLIST_ITEM_SEPARATOR = ";"
private const val CHECKLIST_FIELD_SEPARATOR = ","
private const val BLOCK_SEPARATOR = "~"
private const val BLOCK_FIELD_SEPARATOR = ","
private const val BLOCK_TYPE_TEXT = "T"
private const val BLOCK_TYPE_CHECKLIST = "C"
private const val CHARSET = "UTF-8"

private fun encodeField(value: String): String = URLEncoder.encode(value, CHARSET)

private fun decodeField(value: String): String = URLDecoder.decode(value, CHARSET)

// ── Checklist ────────────────────────────────────────────────────────────

fun encodeChecklist(items: List<ChecklistItem>): String =
    items.joinToString(CHECKLIST_ITEM_SEPARATOR) { item ->
        listOf(
            item.id,
            item.isChecked.toString(),
            item.text,
            item.reminderAt?.toString().orEmpty()
        ).joinToString(CHECKLIST_FIELD_SEPARATOR) { encodeField(it) }
    }

fun decodeChecklist(raw: String): List<ChecklistItem> {
    if (raw.isBlank()) return emptyList()
    return raw.split(CHECKLIST_ITEM_SEPARATOR).mapNotNull { record ->
        val fields = record.split(CHECKLIST_FIELD_SEPARATOR).map(::decodeField)
        if (fields.size < 3) return@mapNotNull null
        ChecklistItem(
            id = fields[0],
            isChecked = fields[1].toBoolean(),
            text = fields[2],
            // Older items only had three fields.
            reminderAt = fields.getOrNull(3)?.toLongOrNull()
        )
    }
}

// ── Rich content blocks ──────────────────────────────────────────────────

fun encodeBlocks(blocks: List<NoteBlock>): String =
    blocks.joinToString(BLOCK_SEPARATOR) { block ->
        when (block) {
            is TextBlock -> listOf(
                BLOCK_TYPE_TEXT,
                encodeField(block.id),
                encodeField(block.text)
            ).joinToString(BLOCK_FIELD_SEPARATOR)

            is ChecklistBlock -> listOf(
                BLOCK_TYPE_CHECKLIST,
                encodeField(block.id),
                encodeField(encodeChecklist(block.items))
            ).joinToString(BLOCK_FIELD_SEPARATOR)
        }
    }

fun decodeBlocks(raw: String): List<NoteBlock> {
    if (raw.isBlank()) return emptyList()
    return raw.split(BLOCK_SEPARATOR).mapNotNull { record ->
        val fields = record.split(BLOCK_FIELD_SEPARATOR)
        when (fields.firstOrNull()) {
            BLOCK_TYPE_TEXT -> if (fields.size >= 3) {
                TextBlock(id = decodeField(fields[1]), text = decodeField(fields[2]))
            } else {
                null
            }

            BLOCK_TYPE_CHECKLIST -> if (fields.size >= 3) {
                ChecklistBlock(
                    id = decodeField(fields[1]),
                    items = decodeChecklist(decodeField(fields[2]))
                )
            } else {
                null
            }

            else -> null
        }
    }
}

// ── Notes ────────────────────────────────────────────────────────────────

fun encodeNotes(notes: List<Note>): String = notes.joinToString(RECORD_SEPARATOR) { note ->
    listOf(
        note.id,
        note.title,
        note.content,
        note.category.name,
        note.isFavorite.toString(),
        note.isPinned.toString(),
        note.updatedAt.toString(),
        note.createdAt.toString(),
        encodeChecklist(note.checklist),
        encodeBlocks(note.blocks),
        note.reminderAt?.toString().orEmpty()
    ).joinToString(FIELD_SEPARATOR) { encodeField(it) }
}

fun decodeNotes(raw: String): List<Note> {
    if (raw.isBlank()) return emptyList()
    return raw.split(RECORD_SEPARATOR).mapNotNull { record ->
        val fields = record.split(FIELD_SEPARATOR).map(::decodeField)
        if (fields.size < 7) return@mapNotNull null
        val updatedAt = fields[6].toLongOrNull() ?: System.currentTimeMillis()
        val content = fields[2]
        val checklist = fields.getOrNull(8)?.let(::decodeChecklist) ?: emptyList()
        Note(
            id = fields[0],
            title = fields[1],
            content = content,
            category = NoteCategory.entries.firstOrNull { it.name == fields[3] }
                ?: NoteCategory.PERSONAL,
            isFavorite = fields[4].toBoolean(),
            isPinned = fields[5].toBoolean(),
            updatedAt = updatedAt,
            // Legacy records have no createdAt/checklist/blocks fields.
            createdAt = fields.getOrNull(7)?.toLongOrNull() ?: updatedAt,
            checklist = checklist,
            // Notes saved before rich blocks existed get their blocks from
            // the plain content + checklist.
            blocks = fields.getOrNull(9)?.let(::decodeBlocks)
                ?: legacyBlocks(content, checklist),
            reminderAt = fields.getOrNull(10)?.toLongOrNull()
        )
    }
}

// ── Reminders ───────────────────────────────────────────────────────────

fun encodeReminders(reminders: List<Reminder>): String = reminders.joinToString(RECORD_SEPARATOR) { reminder ->
    listOf(
        reminder.id,
        reminder.title,
        reminder.note,
        reminder.dueAt.toString(),
        reminder.isDone.toString(),
        reminder.noteId.orEmpty(),
        reminder.checklistItemId.orEmpty()
    ).joinToString(FIELD_SEPARATOR) { encodeField(it) }
}

fun decodeReminders(raw: String): List<Reminder> {
    if (raw.isBlank()) return emptyList()
    return raw.split(RECORD_SEPARATOR).mapNotNull { record ->
        val fields = record.split(FIELD_SEPARATOR).map(::decodeField)
        if (fields.size < 5) return@mapNotNull null
        Reminder(
            id = fields[0],
            title = fields[1],
            note = fields[2],
            dueAt = fields[3].toLongOrNull() ?: System.currentTimeMillis(),
            isDone = fields[4].toBoolean(),
            noteId = fields.getOrNull(5)?.takeIf { it.isNotEmpty() },
            checklistItemId = fields.getOrNull(6)?.takeIf { it.isNotEmpty() }
        )
    }
}

// ── QR scan history ─────────────────────────────────────────────────────

fun encodeQrHistory(entries: List<QrHistoryEntry>): String =
    entries.joinToString(RECORD_SEPARATOR) { entry ->
        listOf(entry.id, entry.content, entry.scannedAt.toString())
            .joinToString(FIELD_SEPARATOR) { encodeField(it) }
    }

fun decodeQrHistory(raw: String): List<QrHistoryEntry> {
    if (raw.isBlank()) return emptyList()
    return raw.split(RECORD_SEPARATOR).mapNotNull { record ->
        val fields = record.split(FIELD_SEPARATOR).map(::decodeField)
        if (fields.size < 3) return@mapNotNull null
        QrHistoryEntry(
            id = fields[0],
            content = fields[1],
            scannedAt = fields[2].toLongOrNull() ?: System.currentTimeMillis()
        )
    }
}
