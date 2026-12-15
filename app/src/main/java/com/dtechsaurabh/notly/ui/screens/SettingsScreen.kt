package com.dtechsaurabh.notly.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.dtechsaurabh.notly.BuildConfig
import com.dtechsaurabh.notly.R
import com.dtechsaurabh.notly.ui.components.AppLogoMark
import com.dtechsaurabh.notly.ui.components.DeveloperCredit
import com.dtechsaurabh.notly.ui.components.NotlyIcons
import com.dtechsaurabh.notly.ui.components.NotlyWaveHeader
import com.dtechsaurabh.notly.ui.components.SectionHeader
import com.dtechsaurabh.notly.ui.theme.NotlyColors
import com.dtechsaurabh.notly.ui.theme.NotlyGradients
import com.dtechsaurabh.notly.ui.theme.ThemeMode

/**
 * Settings screen: appearance, data summary and the Notly brand card.
 */
@Composable
fun SettingsScreen(
    noteCount: Int,
    reminderCount: Int,
    completedReminderCount: Int,
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    onClearCompleted: () -> Unit,
    onSendTestNotification: () -> Unit,
    onResetAllData: () -> Unit,
    bottomPadding: Dp,
    modifier: Modifier = Modifier
) {
    var showResetConfirm by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        NotlyWaveHeader {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineLarge,
                color = NotlyColors.onHero
            )
            Text(
                text = "Make Notly yours",
                style = MaterialTheme.typography.labelMedium,
                color = NotlyColors.onHeroMuted
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 20.dp, bottom = bottomPadding + 32.dp)
        ) {
            SectionHeader(title = "Appearance")
            Spacer(Modifier.height(8.dp))
            SettingsCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconTile(icon = NotlyIcons.Star)
                    Spacer(Modifier.size(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = "Theme",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Choose how Notly looks",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        val selected = mode == themeMode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (selected) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    }
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        Color.Transparent
                                    },
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { onThemeModeChange(mode) }
                                .padding(vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
            SectionHeader(title = "Your data")
            Spacer(Modifier.height(8.dp))
            SettingsCard {
                SettingsRow(
                    icon = NotlyIcons.Note,
                    title = "Notes",
                    value = noteCount.toString()
                )
                SettingsDivider()
                SettingsRow(
                    icon = NotlyIcons.Bell,
                    title = "Reminders",
                    value = reminderCount.toString()
                )
                SettingsDivider()
                SettingsRow(
                    icon = NotlyIcons.CheckCircle,
                    title = "Completed reminders",
                    value = completedReminderCount.toString(),
                    actionLabel = if (completedReminderCount > 0) "Clear" else null,
                    onAction = onClearCompleted
                )
                SettingsDivider()
                SettingsRow(
                    icon = NotlyIcons.Delete,
                    title = "Reset all data",
                    value = "",
                    actionLabel = "Reset",
                    onAction = { showResetConfirm = true },
                    danger = true
                )
            }

            Spacer(Modifier.height(20.dp))
            SectionHeader(title = "Notifications")
            Spacer(Modifier.height(8.dp))
            SettingsCard {
                SettingsRow(
                    icon = NotlyIcons.Bell,
                    title = "Test notification",
                    value = "",
                    actionLabel = "Send",
                    onAction = onSendTestNotification
                )
            }

            Spacer(Modifier.height(20.dp))
            SectionHeader(title = "About Notly")
            Spacer(Modifier.height(8.dp))
            AboutCard()
            Spacer(Modifier.height(12.dp))
            SettingsCard {
                SettingsRow(
                    icon = NotlyIcons.Info,
                    title = "Version",
                    value = BuildConfig.VERSION_NAME
                )
                SettingsDivider()
                SettingsRow(
                    icon = NotlyIcons.Person,
                    title = "Developer",
                    value = stringResource(R.string.developer_name)
                )
                SettingsDivider()
                SettingsRow(
                    icon = NotlyIcons.Edit,
                    title = "Built with",
                    value = "Jetpack Compose"
                )
            }

            Spacer(Modifier.height(24.dp))
            Text(
                text = "${stringResource(R.string.app_name)} · ${stringResource(R.string.app_subtitle)}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "© 2026 ${stringResource(R.string.developer_name)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = {
                Text(
                    text = "Reset all data?",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = "All notes, checklists, reminders and your theme preference " +
                        "will be permanently deleted. This cannot be undone.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetConfirm = false
                        onResetAllData()
                    }
                ) {
                    Text(
                        text = "Reset",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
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
private fun AboutCard() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(NotlyGradients.hero)
    ) {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AppLogoMark(size = 48.dp)
                Spacer(Modifier.size(12.dp))
                Column {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge,
                        color = NotlyColors.onHero
                    )
                    Text(
                        text = stringResource(R.string.app_subtitle),
                        style = MaterialTheme.typography.labelMedium,
                        color = NotlyColors.onHeroMuted
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            DeveloperCredit(style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.height(6.dp))
            Text(
                text = "A premium home for your notes, reminders and ideas.",
                style = MaterialTheme.typography.bodySmall,
                color = NotlyColors.onHero.copy(alpha = 0.78f)
            )
        }
    }
}

@Composable
private fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        shadowElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(16.dp), content = content)
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    value: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    danger: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconTile(icon = icon, danger = danger)
        Spacer(Modifier.size(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        if (actionLabel != null && onAction != null) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onAction)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        } else {
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun IconTile(icon: ImageVector, danger: Boolean = false) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (danger) {
                    MaterialTheme.colorScheme.errorContainer
                } else {
                    MaterialTheme.colorScheme.primaryContainer
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (danger) {
                MaterialTheme.colorScheme.onErrorContainer
            } else {
                MaterialTheme.colorScheme.primary
            },
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun SettingsDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 46.dp)
            .height(1.dp)
            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.30f))
    )
}
