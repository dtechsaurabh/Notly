package com.dtechsaurabh.notly.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dtechsaurabh.notly.qr.QrContent
import com.dtechsaurabh.notly.ui.theme.NotlyColors
import com.dtechsaurabh.notly.ui.theme.NotlyGradients

/** User actions offered for a scanned QR code. */
enum class QrAction {
    OPEN, SEARCH, EMAIL, DIAL, SMS, ADD_CONTACT, WIFI_SETTINGS,
    SAVE_NOTE, SET_REMINDER, COPY, SHARE
}

data class QrActionItem(
    val action: QrAction,
    val label: String,
    val icon: ImageVector,
    val primary: Boolean = false
)

// ── Content helpers ─────────────────────────────────────────────────────

val QrContent.typeLabel: String
    get() = when (this) {
        is QrContent.Url -> "Website"
        is QrContent.Text -> "Plain text"
        is QrContent.Email -> "Email"
        is QrContent.Phone -> "Phone number"
        is QrContent.Wifi -> "Wi-Fi network"
        is QrContent.Contact -> "Contact"
        is QrContent.Sms -> "SMS"
        is QrContent.Other -> "Other content"
    }

val QrContent.typeIcon: ImageVector
    get() = when (this) {
        is QrContent.Url -> NotlyIcons.Link
        is QrContent.Text -> NotlyIcons.Note
        is QrContent.Email -> NotlyIcons.Email
        is QrContent.Phone -> NotlyIcons.Phone
        is QrContent.Wifi -> NotlyIcons.Wifi
        is QrContent.Contact -> NotlyIcons.Person
        is QrContent.Sms -> NotlyIcons.Sms
        is QrContent.Other -> NotlyIcons.Info
    }

fun QrContent.Wifi.securityLabel(): String = when (security.uppercase()) {
    "", "NOPASS", "OPEN" -> "Open"
    "WPA", "WPA2" -> "WPA/WPA2"
    else -> security.uppercase()
}

/** Short, safe line for the history list (never shows secrets like Wi-Fi passwords). */
fun QrContent.previewText(): String = when (this) {
    is QrContent.Wifi -> "Wi-Fi network: $ssid"
    is QrContent.Contact -> listOfNotNull(name, phones.firstOrNull(), emails.firstOrNull())
        .joinToString(" · ")
        .ifBlank { "Contact" }

    is QrContent.Email -> address
    is QrContent.Phone -> number
    is QrContent.Sms -> "SMS to $number"
    is QrContent.Url -> url
    is QrContent.Text -> raw.replace('\n', ' ')
    is QrContent.Other -> raw
}

/** Readable multi-line description used for display and saved notes. */
fun QrContent.readableText(): String = when (this) {
    is QrContent.Url -> url
    is QrContent.Text -> raw
    is QrContent.Email -> buildString {
        append("Email: $address")
        subject?.let { append("\nSubject: $it") }
        body?.let { append("\n\n$it") }
    }

    is QrContent.Phone -> number
    is QrContent.Wifi -> buildString {
        append("Network: $ssid")
        append("\nSecurity: ${securityLabel()}")
        password?.let { append("\nPassword: $it") }
        if (hidden) append("\nHidden network: yes")
    }

    is QrContent.Contact -> buildString {
        name?.let { append("Name: $it\n") }
        organization?.let { append("Organization: $it\n") }
        phones.forEach { append("Phone: $it\n") }
        emails.forEach { append("Email: $it\n") }
    }.trim().ifBlank { raw }

    is QrContent.Sms -> buildString {
        append("SMS to $number")
        message?.let { append("\n\n$it") }
    }

    is QrContent.Other -> raw
}

/** Complete scanned text plus readable details when they differ. */
fun QrContent.noteContent(): String {
    val readable = readableText().trim()
    return when {
        readable.isEmpty() -> raw
        readable == raw.trim() -> raw
        else -> "$readable\n\nRaw QR content:\n$raw"
    }
}

fun QrContent.suggestedTitle(): String = when (this) {
    is QrContent.Url -> "Scanned link"
    is QrContent.Wifi -> "Wi-Fi: $ssid"
    is QrContent.Contact -> name?.let { "Contact: $it" } ?: "Scanned contact"
    is QrContent.Email -> "Email: $address"
    is QrContent.Phone -> "Phone: $number"
    is QrContent.Sms -> "SMS: $number"
    is QrContent.Text, is QrContent.Other -> "Scanned QR Code"
}

fun QrContent.copyText(): String = when (this) {
    is QrContent.Wifi -> readableText()
    else -> raw
}

/** Primary action first, followed by secondary actions. */
fun actionsFor(content: QrContent): List<QrActionItem> = when (content) {
    is QrContent.Url -> listOf(
        QrActionItem(QrAction.OPEN, "Open website", NotlyIcons.Link, primary = true),
        QrActionItem(QrAction.SAVE_NOTE, "Save as note", NotlyIcons.Note),
        QrActionItem(QrAction.SET_REMINDER, "Set reminder", NotlyIcons.Bell),
        QrActionItem(QrAction.COPY, "Copy URL", NotlyIcons.Copy),
        QrActionItem(QrAction.SHARE, "Share", NotlyIcons.Share)
    )

    is QrContent.Text -> listOf(
        QrActionItem(QrAction.SAVE_NOTE, "Save as note", NotlyIcons.Note, primary = true),
        QrActionItem(QrAction.SEARCH, "Search on web", NotlyIcons.Search),
        QrActionItem(QrAction.SET_REMINDER, "Set reminder", NotlyIcons.Bell),
        QrActionItem(QrAction.COPY, "Copy", NotlyIcons.Copy),
        QrActionItem(QrAction.SHARE, "Share", NotlyIcons.Share)
    )

    is QrContent.Wifi -> listOf(
        QrActionItem(QrAction.SAVE_NOTE, "Save as note", NotlyIcons.Note, primary = true),
        QrActionItem(QrAction.COPY, "Copy details", NotlyIcons.Copy),
        QrActionItem(QrAction.SHARE, "Share", NotlyIcons.Share),
        QrActionItem(QrAction.WIFI_SETTINGS, "Wi-Fi settings", NotlyIcons.Wifi)
    )

    is QrContent.Contact -> listOf(
        QrActionItem(QrAction.ADD_CONTACT, "Add contact", NotlyIcons.Person, primary = true),
        QrActionItem(QrAction.SAVE_NOTE, "Save as note", NotlyIcons.Note),
        QrActionItem(QrAction.COPY, "Copy details", NotlyIcons.Copy),
        QrActionItem(QrAction.SHARE, "Share", NotlyIcons.Share)
    )

    is QrContent.Email -> listOf(
        QrActionItem(QrAction.EMAIL, "Compose email", NotlyIcons.Email, primary = true),
        QrActionItem(QrAction.SAVE_NOTE, "Save as note", NotlyIcons.Note),
        QrActionItem(QrAction.COPY, "Copy", NotlyIcons.Copy),
        QrActionItem(QrAction.SHARE, "Share", NotlyIcons.Share)
    )

    is QrContent.Phone -> listOf(
        QrActionItem(QrAction.DIAL, "Dial number", NotlyIcons.Phone, primary = true),
        QrActionItem(QrAction.COPY, "Copy number", NotlyIcons.Copy),
        QrActionItem(QrAction.SAVE_NOTE, "Save as note", NotlyIcons.Note),
        QrActionItem(QrAction.SHARE, "Share", NotlyIcons.Share)
    )

    is QrContent.Sms -> listOf(
        QrActionItem(QrAction.SMS, "Send SMS", NotlyIcons.Sms, primary = true),
        QrActionItem(QrAction.COPY, "Copy", NotlyIcons.Copy),
        QrActionItem(QrAction.SAVE_NOTE, "Save as note", NotlyIcons.Note),
        QrActionItem(QrAction.SHARE, "Share", NotlyIcons.Share)
    )

    is QrContent.Other -> listOf(
        QrActionItem(QrAction.COPY, "Copy", NotlyIcons.Copy, primary = true),
        QrActionItem(QrAction.SHARE, "Share", NotlyIcons.Share),
        QrActionItem(QrAction.SAVE_NOTE, "Save as note", NotlyIcons.Note)
    )
}

// ── UI ─────────────────────────────────────────────────────────────────

/**
 * Result card shown after a scan: detected type, full content and the actions
 * that make sense for that type.
 */
@Composable
fun QrResultCard(
    content: QrContent,
    copied: Boolean,
    onAction: (QrAction) -> Unit,
    onScanAgain: () -> Unit,
    modifier: Modifier = Modifier
) {
    val actions = remember(content) { actionsFor(content) }
    val primary = actions.firstOrNull { it.primary } ?: actions.firstOrNull()
    val secondary = actions.filterNot { it === primary }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        shadowElevation = 2.dp
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(NotlyGradients.goldSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = content.typeIcon,
                        contentDescription = null,
                        tint = NotlyColors.bellShadow,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = content.typeLabel,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Scanned QR content",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                SelectionContainer {
                    Column(Modifier.padding(12.dp)) {
                        ContentDetails(content)
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            if (primary != null) {
                GradientButton(
                    text = primary.label,
                    icon = primary.icon,
                    onClick = { onAction(primary.action) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (secondary.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                secondary.chunked(2).forEach { rowActions ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowActions.forEach { action ->
                            SecondaryAction(
                                action = action,
                                modifier = Modifier.weight(1f),
                                onClick = { onAction(action.action) }
                            )
                        }
                        if (rowActions.size == 1) Spacer(Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }
            if (copied) {
                Text(
                    text = "Copied to clipboard",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(8.dp))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Scan another QR code",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(role = Role.Button, onClick = onScanAgain)
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun ContentDetails(content: QrContent) {
    when (content) {
        is QrContent.Url -> DetailField(label = "Website", value = content.url)
        is QrContent.Text -> if (content.raw.isBlank()) {
            Text(
                text = "The QR code was empty.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            DetailField(label = "Text", value = content.raw)
        }

        is QrContent.Email -> {
            DetailField(label = "To", value = content.address)
            content.subject?.let { DetailField(label = "Subject", value = it) }
            content.body?.let { DetailField(label = "Message", value = it) }
        }

        is QrContent.Phone -> DetailField(label = "Phone number", value = content.number)

        is QrContent.Wifi -> {
            DetailField(label = "Network (SSID)", value = content.ssid)
            DetailField(label = "Security", value = content.securityLabel())
            content.password?.let { DetailField(label = "Password", value = it) }
            if (content.hidden) DetailField(label = "Hidden network", value = "Yes")
        }

        is QrContent.Contact -> {
            content.name?.let { DetailField(label = "Name", value = it) }
            content.organization?.let { DetailField(label = "Organization", value = it) }
            content.phones.forEach { DetailField(label = "Phone", value = it) }
            content.emails.forEach { DetailField(label = "Email", value = it) }
            if (content.name == null && content.phones.isEmpty() && content.emails.isEmpty()) {
                DetailField(label = "Raw vCard", value = content.raw)
            }
        }

        is QrContent.Sms -> {
            DetailField(label = "To", value = content.number)
            content.message?.let { DetailField(label = "Message", value = it) }
        }

        is QrContent.Other -> {
            DetailField(label = "Scheme", value = content.scheme ?: "unknown")
            DetailField(label = "Content", value = content.raw)
        }
    }
}

@Composable
private fun DetailField(label: String, value: String) {
    Column(Modifier.padding(vertical = 3.dp)) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            letterSpacing = 1.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun SecondaryAction(
    action: QrActionItem,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = action.icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = action.label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
