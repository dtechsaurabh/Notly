package com.dtechsaurabh.notly.ui.preview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dtechsaurabh.notly.ui.components.AppLogoMark
import com.dtechsaurabh.notly.ui.components.DeveloperCredit
import com.dtechsaurabh.notly.ui.components.EmptyState
import com.dtechsaurabh.notly.ui.components.GradientButton
import com.dtechsaurabh.notly.ui.components.HeaderIconButton
import com.dtechsaurabh.notly.ui.components.NoteCard
import com.dtechsaurabh.notly.ui.components.NotlyBottomBar
import com.dtechsaurabh.notly.ui.components.NotlyChip
import com.dtechsaurabh.notly.ui.components.NotlyFab
import com.dtechsaurabh.notly.ui.components.NotlyIcons
import com.dtechsaurabh.notly.ui.components.NotlySearchBar
import com.dtechsaurabh.notly.ui.components.NotlyTextField
import com.dtechsaurabh.notly.ui.components.NotlyWaveHeader
import com.dtechsaurabh.notly.ui.components.QrResultCard
import com.dtechsaurabh.notly.ui.components.ReminderCard
import com.dtechsaurabh.notly.ui.components.SectionHeader
import com.dtechsaurabh.notly.ui.components.SmallIconButton
import com.dtechsaurabh.notly.ui.navigation.NotlyTab
import com.dtechsaurabh.notly.qr.QrContent
import com.dtechsaurabh.notly.ui.theme.NotlyColors
import com.dtechsaurabh.notly.ui.theme.NotlyTheme

@Preview(name = "Brand header", widthDp = 411, heightDp = 236, showBackground = true)
@Composable
private fun BrandHeaderPreview() {
    NotlyTheme {
        NotlyWaveHeader {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AppLogoMark(size = 42.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Notly",
                        style = MaterialTheme.typography.headlineMedium,
                        color = NotlyColors.onHero
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Notes & Reminders",
                            style = MaterialTheme.typography.labelMedium,
                            color = NotlyColors.onHeroMuted
                        )
                        Spacer(Modifier.width(8.dp))
                        DeveloperCredit(onGlass = true)
                    }
                }
                HeaderIconButton(
                    icon = NotlyIcons.Settings,
                    contentDescription = "Settings",
                    onClick = {}
                )
            }
        }
    }
}

@Preview(name = "Note card", widthDp = 411, showBackground = true)
@Composable
private fun NoteCardPreview() {
    PreviewShell {
        NoteCard(
            note = PreviewData.notes.first(),
            onClick = {},
            onToggleFavorite = {},
            onTogglePinned = {}
        )
    }
}

@Preview(name = "Reminder card", widthDp = 411, showBackground = true)
@Composable
private fun ReminderCardPreview() {
    PreviewShell {
        ReminderCard(
            reminder = PreviewData.reminders.first(),
            onToggleDone = {},
            onDelete = {}
        )
    }
}

@Preview(name = "Bottom navigation", widthDp = 411, showBackground = true)
@Composable
private fun BottomBarPreview() {
    PreviewShell {
        NotlyBottomBar(selectedTab = NotlyTab.NOTES, onTabSelected = {})
    }
}

@Preview(name = "Search bar", widthDp = 411, showBackground = true)
@Composable
private fun SearchBarPreview() {
    PreviewShell {
        NotlySearchBar(value = "", onValueChange = {})
    }
}

@Preview(name = "Filter chips", widthDp = 411, showBackground = true)
@Composable
private fun ChipsPreview() {
    PreviewShell {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NotlyChip(label = "All", selected = true, onClick = {})
                NotlyChip(label = "Favorites", selected = false, onClick = {})
                NotlyChip(label = "Pinned", selected = false, onClick = {})
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NotlyChip(
                    label = "Personal",
                    selected = false,
                    onClick = {},
                    dotColor = NotlyColors.royalBlue
                )
                NotlyChip(
                    label = "Work",
                    selected = true,
                    onClick = {},
                    dotColor = NotlyColors.deepWaveBright
                )
            }
        }
    }
}

@Preview(name = "Empty state", widthDp = 411, showBackground = true)
@Composable
private fun EmptyStatePreview() {
    PreviewShell {
        EmptyState(
            icon = NotlyIcons.Note,
            title = "No notes here",
            message = "Tap the gold button to write your first note."
        )
    }
}

@Preview(name = "Buttons & FAB", widthDp = 411, showBackground = true)
@Composable
private fun ButtonsPreview() {
    PreviewShell {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            GradientButton(
                text = "Save note",
                icon = NotlyIcons.Check,
                onClick = {},
                modifier = Modifier.fillMaxWidth()
            )
            GradientButton(
                text = "Disabled",
                onClick = {},
                enabled = false,
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NotlyFab(
                    icon = NotlyIcons.Add,
                    contentDescription = "Add note",
                    onClick = {}
                )
                SmallIconButton(
                    icon = NotlyIcons.Star,
                    contentDescription = "Favorite",
                    onClick = {},
                    tint = NotlyColors.accentAmber
                )
                SmallIconButton(
                    icon = NotlyIcons.Pin,
                    contentDescription = "Pin",
                    onClick = {}
                )
            }
        }
    }
}

@Preview(name = "Text fields", widthDp = 411, showBackground = true)
@Composable
private fun TextFieldsPreview() {
    PreviewShell {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            NotlyTextField(
                value = "",
                onValueChange = {},
                placeholder = "What should we remind you about?"
            )
            NotlyTextField(
                value = "Buy gold paint",
                onValueChange = {},
                placeholder = "Checklist item",
                singleLine = true
            )
        }
    }
}

@Preview(name = "Section header", widthDp = 411, showBackground = true)
@Composable
private fun SectionHeaderPreview() {
    PreviewShell {
        SectionHeader(title = "Pinned", actionLabel = "See all", onAction = {})
    }
}

@Preview(name = "QR result card", widthDp = 411, showBackground = true)
@Composable
private fun QrResultCardPreview() {
    PreviewShell {
        QrResultCard(
            content = QrContent.Url(
                raw = "https://notly.app/design-system",
                url = "https://notly.app/design-system"
            ),
            copied = false,
            onAction = {},
            onScanAgain = {}
        )
    }
}

@Preview(name = "Logo & developer credit", widthDp = 411, showBackground = true)
@Composable
private fun LogoPreview() {
    PreviewShell {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AppLogoMark(size = 56.dp)
            Spacer(Modifier.width(16.dp))
            Column {
                Text(
                    text = "Notly",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.width(4.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(NotlyColors.deepNavy)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    DeveloperCredit()
                }
            }
        }
    }
}
