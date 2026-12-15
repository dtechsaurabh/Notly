package com.dtechsaurabh.notly.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.dtechsaurabh.notly.data.Note
import com.dtechsaurabh.notly.data.NoteCategory
import com.dtechsaurabh.notly.ui.components.DateFilter
import com.dtechsaurabh.notly.ui.components.DateRanges
import com.dtechsaurabh.notly.ui.components.EmptyState
import com.dtechsaurabh.notly.ui.components.NoteCard
import com.dtechsaurabh.notly.ui.components.NotlyControlChip
import com.dtechsaurabh.notly.ui.components.NotlyIcons
import com.dtechsaurabh.notly.ui.components.NotlySearchBar
import com.dtechsaurabh.notly.ui.components.NotlyWaveHeader
import com.dtechsaurabh.notly.ui.components.groupNotesByCreatedDate
import com.dtechsaurabh.notly.ui.components.indicatorColor
import com.dtechsaurabh.notly.ui.theme.NotlyColors

/**
 * Filter applied to the notes list. Kept as an enum so it can be saved with
 * [rememberSaveable] out of the box.
 */
enum class NoteFilter(val label: String) {
    ALL("All"),
    FAVORITES("Favorites"),
    PINNED("Pinned"),
    PERSONAL("Personal"),
    WORK("Work"),
    IDEAS("Ideas"),
    TASKS("Tasks"),
    STUDY("Study"),
    MONEY("Money");

    fun matches(note: Note): Boolean = when (this) {
        ALL -> true
        FAVORITES -> note.isFavorite
        PINNED -> note.isPinned
        PERSONAL -> note.category == NoteCategory.PERSONAL
        WORK -> note.category == NoteCategory.WORK
        IDEAS -> note.category == NoteCategory.IDEAS
        TASKS -> note.category == NoteCategory.TASKS
        STUDY -> note.category == NoteCategory.STUDY
        MONEY -> note.category == NoteCategory.MONEY
    }
}

/**
 * Notes screen: search, category and date dropdowns, and the date-grouped
 * note list.
 */
@Composable
fun NotesScreen(
    notes: List<Note>,
    onEditNote: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onTogglePinned: (String) -> Unit,
    bottomPadding: Dp,
    modifier: Modifier = Modifier
) {
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf(NoteFilter.ALL) }
    var dateFilter by rememberSaveable { mutableStateOf(DateFilter.ALL) }
    // Stored as Long (0 = unset) so it is always saveable across process death.
    var customStart by rememberSaveable { mutableStateOf(0L) }
    var customEnd by rememberSaveable { mutableStateOf(0L) }
    var showCustomPicker by rememberSaveable { mutableStateOf(false) }
    var showCategoryMenu by rememberSaveable { mutableStateOf(false) }
    var showDateMenu by rememberSaveable { mutableStateOf(false) }

    val now = System.currentTimeMillis()
    val dateRange = DateRanges.rangeFor(
        filter = dateFilter,
        now = now,
        customStart = customStart.takeIf { it > 0L },
        customEnd = customEnd.takeIf { it > 0L }
    )

    fun clearFilters() {
        filter = NoteFilter.ALL
        dateFilter = DateFilter.ALL
        customStart = 0L
        customEnd = 0L
    }

    val visibleNotes = notes
        .filter { filter.matches(it) }
        .filter { DateRanges.contains(it.createdAt, dateRange) }
        .filter { note ->
            query.isBlank() ||
                note.title.contains(query, ignoreCase = true) ||
                note.content.contains(query, ignoreCase = true) ||
                note.checklist.any { it.text.contains(query, ignoreCase = true) }
        }
    val groupedNotes = groupNotesByCreatedDate(visibleNotes)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        NotlyWaveHeader {
            Text(
                text = "Notes",
                style = MaterialTheme.typography.headlineLarge,
                color = NotlyColors.onHero
            )
            Text(
                text = "${notes.size} notes in your notepad",
                style = MaterialTheme.typography.labelMedium,
                color = NotlyColors.onHeroMuted
            )
            Spacer(Modifier.height(14.dp))
            NotlySearchBar(
                value = query,
                onValueChange = { query = it },
                placeholder = "Search your notes"
            )
        }

        // Category + date dropdowns. They are independent state: changing one
        // never resets the other.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.weight(1f)) {
                NotlyControlChip(
                    label = filter.label,
                    leading = { FilterLeadingIcon(filter) },
                    trailing = NotlyIcons.ChevronDown,
                    highlighted = filter != NoteFilter.ALL,
                    onClick = { showCategoryMenu = true },
                    modifier = Modifier.fillMaxWidth()
                )
                DropdownMenu(
                    expanded = showCategoryMenu,
                    onDismissRequest = { showCategoryMenu = false }
                ) {
                    NoteFilter.entries.forEach { entry ->
                        DropdownMenuItem(
                            text = { Text(entry.label) },
                            leadingIcon = {
                                when (entry) {
                                    NoteFilter.FAVORITES -> MenuIcon(NotlyIcons.Star)
                                    NoteFilter.PINNED -> MenuIcon(NotlyIcons.Pin)
                                    NoteFilter.ALL -> MenuIcon(NotlyIcons.Note)
                                    else -> {
                                        val color = entry.dotColor()
                                        if (color != null) {
                                            Box(
                                                Modifier
                                                    .size(9.dp)
                                                    .clip(CircleShape)
                                                    .background(color)
                                            )
                                        }
                                    }
                                }
                            },
                            trailingIcon = selectedCheck(entry == filter),
                            onClick = {
                                filter = entry
                                showCategoryMenu = false
                            }
                        )
                    }
                }
            }

            Box(Modifier.weight(1f)) {
                NotlyControlChip(
                    label = dateFilter.label,
                    leading = {
                        Icon(
                            imageVector = NotlyIcons.Calendar,
                            contentDescription = null,
                            tint = if (dateFilter != DateFilter.ALL) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    trailing = NotlyIcons.ChevronDown,
                    highlighted = dateFilter != DateFilter.ALL,
                    onClick = { showDateMenu = true },
                    modifier = Modifier.fillMaxWidth()
                )
                DropdownMenu(
                    expanded = showDateMenu,
                    onDismissRequest = { showDateMenu = false }
                ) {
                    DateFilter.entries.forEach { entry ->
                        DropdownMenuItem(
                            text = { Text(entry.label) },
                            trailingIcon = selectedCheck(entry == dateFilter),
                            onClick = {
                                showDateMenu = false
                                if (entry == DateFilter.CUSTOM) {
                                    showCustomPicker = true
                                } else {
                                    dateFilter = entry
                                }
                            }
                        )
                    }
                    if (dateFilter != DateFilter.ALL) {
                        DropdownMenuItem(
                            text = { Text("Clear date filter") },
                            leadingIcon = { MenuIcon(NotlyIcons.Close) },
                            onClick = {
                                dateFilter = DateFilter.ALL
                                customStart = 0L
                                customEnd = 0L
                                showDateMenu = false
                            }
                        )
                    }
                }
            }

            if (filter != NoteFilter.ALL || dateFilter != DateFilter.ALL) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable(role = Role.Button, onClick = ::clearFilters),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = NotlyIcons.Close,
                        contentDescription = "Clear filters",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        if (dateFilter == DateFilter.CUSTOM && customStart > 0L) {
            Row(
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = NotlyIcons.Calendar,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "${DateRanges.fullDate(customStart)} – ${DateRanges.fullDate(if (customEnd > 0L) customEnd else customStart)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = "Clear",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable {
                            dateFilter = DateFilter.ALL
                            customStart = 0L
                            customEnd = 0L
                        }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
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
                top = 8.dp,
                bottom = bottomPadding + 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (groupedNotes.isEmpty()) {
                item {
                    EmptyState(
                        icon = if (query.isNotBlank()) NotlyIcons.Search else NotlyIcons.Note,
                        title = if (query.isNotBlank()) "No matches found" else "No notes here",
                        message = when {
                            query.isNotBlank() -> "Try a different search term, category or date."
                            filter != NoteFilter.ALL || dateFilter != DateFilter.ALL ->
                                "No notes match these filters. Try clearing one."
                            else -> "Tap the gold button to write your first note."
                        }
                    )
                }
            } else {
                groupedNotes.forEach { (day, group) ->
                    item(key = "date-header-$day") {
                        DateGroupHeader(
                            label = DateRanges.dateLabel(day, now),
                            count = group.size
                        )
                    }
                    items(group, key = { it.id }) { note ->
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
    }

    if (showCustomPicker) {
        DateRangePickerDialog(
            initialStart = customStart.takeIf { it > 0L },
            initialEnd = customEnd.takeIf { it > 0L },
            onDismiss = { showCustomPicker = false },
            onApply = { start, end ->
                customStart = start
                customEnd = end
                dateFilter = DateFilter.CUSTOM
                showCustomPicker = false
            }
        )
    }
}

/** Dot color for category filters, mirroring the note card indicator. */
private fun NoteFilter.dotColor(): Color? = when (this) {
    NoteFilter.PERSONAL -> NoteCategory.PERSONAL.indicatorColor()
    NoteFilter.WORK -> NoteCategory.WORK.indicatorColor()
    NoteFilter.IDEAS -> NoteCategory.IDEAS.indicatorColor()
    NoteFilter.TASKS -> NoteCategory.TASKS.indicatorColor()
    NoteFilter.STUDY -> NoteCategory.STUDY.indicatorColor()
    NoteFilter.MONEY -> NoteCategory.MONEY.indicatorColor()
    else -> null
}

@Composable
private fun FilterLeadingIcon(filter: NoteFilter) {
    when (filter) {
        NoteFilter.FAVORITES -> Icon(
            imageVector = NotlyIcons.Star,
            contentDescription = null,
            tint = NotlyColors.accentAmber,
            modifier = Modifier.size(16.dp)
        )

        NoteFilter.PINNED -> Icon(
            imageVector = NotlyIcons.Pin,
            contentDescription = null,
            tint = NotlyColors.accentAmber,
            modifier = Modifier.size(16.dp)
        )

        else -> {
            val color = filter.dotColor()
            if (color != null) {
                Box(
                    Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(color)
                )
            } else {
                Icon(
                    imageVector = NotlyIcons.Note,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun MenuIcon(icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Icon(
        imageVector = icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(18.dp)
    )
}

@Composable
private fun selectedCheck(selected: Boolean): (@Composable () -> Unit)? =
    if (selected) {
        {
            Icon(
                imageVector = NotlyIcons.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
        }
    } else {
        null
    }

@Composable
private fun DateGroupHeader(label: String, count: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer)
                .padding(horizontal = 8.dp, vertical = 2.dp)
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Spacer(Modifier.width(10.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.30f))
        )
    }
}
