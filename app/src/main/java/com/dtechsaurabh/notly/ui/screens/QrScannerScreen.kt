package com.dtechsaurabh.notly.ui.screens

import android.Manifest
import android.app.SearchManager
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.ContactsContract
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import android.view.ViewTreeObserver
import com.dtechsaurabh.notly.data.NotlyStorage
import com.dtechsaurabh.notly.data.QrHistoryEntry
import com.dtechsaurabh.notly.qr.QrContent
import com.dtechsaurabh.notly.qr.QrContentParser
import com.dtechsaurabh.notly.ui.components.NotlyDateFormat
import com.dtechsaurabh.notly.ui.components.NotlyIcons
import com.dtechsaurabh.notly.ui.components.NotlyTextField
import com.dtechsaurabh.notly.ui.components.NotlyWaveHeader
import com.dtechsaurabh.notly.ui.components.QrAction
import com.dtechsaurabh.notly.ui.components.QrCameraPreview
import com.dtechsaurabh.notly.ui.components.QrResultCard
import com.dtechsaurabh.notly.ui.components.SectionHeader
import com.dtechsaurabh.notly.ui.components.SmallIconButton
import com.dtechsaurabh.notly.ui.components.copyText
import com.dtechsaurabh.notly.ui.components.noteContent
import com.dtechsaurabh.notly.ui.components.previewText
import com.dtechsaurabh.notly.ui.components.securityLabel
import com.dtechsaurabh.notly.ui.components.suggestedTitle
import com.dtechsaurabh.notly.ui.components.typeIcon
import com.dtechsaurabh.notly.ui.components.typeLabel
import com.dtechsaurabh.notly.ui.theme.NotlyColors
import com.dtechsaurabh.notly.ui.theme.NotlyGradients
import kotlinx.coroutines.delay
import java.util.UUID

/**
 * QR scanner with smart content detection, safe actions, manual entry and a
 * local scan history.
 */
@Composable
fun QrScannerScreen(
    onSaveAsNote: (title: String, content: String) -> Unit,
    onSetReminder: (title: String, note: String) -> Unit,
    bottomPadding: Dp,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val storage = remember(context) { NotlyStorage(context.applicationContext) }
    val history = remember { mutableStateListOf(*storage.loadQrHistory().toTypedArray()) }

    var result by rememberSaveable { mutableStateOf<String?>(null) }
    var isScanning by rememberSaveable { mutableStateOf(true) }
    var torchOn by remember { mutableStateOf(false) }
    var hasFlash by remember { mutableStateOf(false) }
    var cameraError by remember { mutableStateOf<String?>(null) }
    var manualText by rememberSaveable { mutableStateOf("") }
    var copied by remember { mutableStateOf(false) }
    var showClearHistory by remember { mutableStateOf(false) }

    var permissionGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var permissionRequested by rememberSaveable { mutableStateOf(false) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        permissionGranted = granted
        permissionRequested = true
    }

    val isPreview = LocalInspectionMode.current
    LaunchedEffect(Unit) {
        if (!isPreview && !permissionGranted) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // Re-check the permission when coming back from the system settings.
    val view = LocalView.current
    DisposableEffect(view) {
        val observer = view.viewTreeObserver
        val listener = ViewTreeObserver.OnWindowFocusChangeListener { hasFocus ->
            if (hasFocus) {
                permissionGranted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.CAMERA
                ) == PackageManager.PERMISSION_GRANTED
            }
        }
        observer.addOnWindowFocusChangeListener(listener)
        onDispose { observer.removeOnWindowFocusChangeListener(listener) }
    }

    LaunchedEffect(copied) {
        if (copied) {
            delay(2000)
            copied = false
        }
    }

    fun recordScan(raw: String) {
        if (raw.isBlank()) return
        history.removeAll { it.content == raw }
        history.add(0, QrHistoryEntry(UUID.randomUUID().toString(), raw, System.currentTimeMillis()))
        while (history.size > MAX_HISTORY) history.removeAt(history.lastIndex)
        storage.saveQrHistory(history)
    }

    fun showResult(raw: String) {
        if (raw.isBlank()) return
        result = raw
        isScanning = false
        torchOn = false
        copied = false
        recordScan(raw)
    }

    fun handleAction(action: QrAction, content: QrContent) {
        when (action) {
            QrAction.OPEN -> (content as? QrContent.Url)?.let { openWebsite(context, it.url) }
            QrAction.SEARCH -> searchOnWeb(context, content.raw)
            QrAction.EMAIL -> (content as? QrContent.Email)?.let { composeEmail(context, it) }
            QrAction.DIAL -> (content as? QrContent.Phone)?.let { dialNumber(context, it.number) }
            QrAction.SMS -> (content as? QrContent.Sms)?.let { sendSms(context, it) }
            QrAction.ADD_CONTACT -> (content as? QrContent.Contact)?.let { addContact(context, it) }
            QrAction.WIFI_SETTINGS -> openWifiSettings(context)
            QrAction.SAVE_NOTE -> onSaveAsNote(content.suggestedTitle(), content.noteContent())
            QrAction.SET_REMINDER -> onSetReminder(content.suggestedTitle(), content.noteContent())
            QrAction.COPY -> {
                copyToClipboard(context, content.copyText())
                copied = true
            }

            QrAction.SHARE -> shareText(context, content.raw)
        }
    }

    val parsed = remember(result) { result?.let(QrContentParser::parse) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        NotlyWaveHeader {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "QR Scanner",
                        style = MaterialTheme.typography.headlineLarge,
                        color = NotlyColors.onHero
                    )
                    Text(
                        text = "Scan any QR code to discover its content.",
                        style = MaterialTheme.typography.labelMedium,
                        color = NotlyColors.onHeroMuted
                    )
                }
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = NotlyIcons.QrScan,
                        contentDescription = null,
                        tint = NotlyColors.accentGold,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 20.dp,
                bottom = bottomPadding + 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (parsed == null) {
                item(key = "scanner") {
                    ScannerCard(
                        permissionGranted = permissionGranted,
                        permissionRequested = permissionRequested,
                        cameraError = cameraError,
                        isScanning = isScanning,
                        torchOn = torchOn,
                        hasFlash = hasFlash,
                        onRequestPermission = {
                            permissionLauncher.launch(Manifest.permission.CAMERA)
                        },
                        onOpenSettings = { openAppSettings(context) },
                        onToggleTorch = { torchOn = !torchOn },
                        onQrCode = { value -> if (result == null) showResult(value) },
                        onCameraError = { message -> cameraError = message },
                        onTorchAvailabilityChanged = { available ->
                            hasFlash = available
                            if (!available) torchOn = false
                        }
                    )
                }
                item(key = "manual-entry") {
                    ManualEntryCard(
                        value = manualText,
                        onValueChange = { manualText = it },
                        onRead = { showResult(manualText) }
                    )
                }
            } else {
                item(key = "result") {
                    QrResultCard(
                        content = parsed,
                        copied = copied,
                        onAction = { action -> handleAction(action, parsed) },
                        onScanAgain = {
                            result = null
                            isScanning = true
                            copied = false
                        }
                    )
                }
            }

            if (history.isNotEmpty()) {
                item(key = "history-header") {
                    SectionHeader(
                        title = "Recent scans",
                        actionLabel = "Clear",
                        onAction = { showClearHistory = true }
                    )
                }
                items(history, key = { it.id }) { entry ->
                    HistoryRow(
                        entry = entry,
                        onOpen = {
                            result = entry.content
                            isScanning = false
                        },
                        onCopy = { copyToClipboard(context, entry.content) },
                        onDelete = {
                            history.removeAll { it.id == entry.id }
                            storage.saveQrHistory(history)
                        }
                    )
                }
            }
        }
    }

    if (showClearHistory) {
        AlertDialog(
            onDismissRequest = { showClearHistory = false },
            title = {
                Text("Clear scan history?", style = MaterialTheme.typography.titleLarge)
            },
            text = {
                Text(
                    "All recent scans will be removed from this device.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        history.clear()
                        storage.saveQrHistory(history)
                        showClearHistory = false
                    }
                ) {
                    Text(
                        text = "Clear",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearHistory = false }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }
}

private const val MAX_HISTORY = 30

// ── Scanner card ───────────────────────────────────────────────────────

@Composable
private fun ScannerCard(
    permissionGranted: Boolean,
    permissionRequested: Boolean,
    cameraError: String?,
    isScanning: Boolean,
    torchOn: Boolean,
    hasFlash: Boolean,
    onRequestPermission: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleTorch: () -> Unit,
    onQrCode: (String) -> Unit,
    onCameraError: (String) -> Unit,
    onTorchAvailabilityChanged: (Boolean) -> Unit
) {
    Column {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(NotlyColors.deepShadow)
        ) {
            if (permissionGranted && cameraError == null) {
                QrCameraPreview(
                    modifier = Modifier.fillMaxSize(),
                    isScanning = isScanning,
                    torchOn = torchOn,
                    onTorchAvailabilityChanged = onTorchAvailabilityChanged,
                    onQrCode = onQrCode,
                    onCameraError = onCameraError
                )
                ScanFrameOverlay(Modifier.fillMaxSize())
                if (hasFlash) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(14.dp)
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.35f))
                            .border(
                                1.dp,
                                NotlyColors.glassBorder.copy(alpha = 0.45f),
                                CircleShape
                            )
                            .clickable(onClick = onToggleTorch),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = NotlyIcons.FlashOn,
                            contentDescription = if (torchOn) "Turn flashlight off" else "Turn flashlight on",
                            tint = if (torchOn) NotlyColors.accentGold else Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            } else {
                CameraPermissionContent(
                    message = cameraError,
                    permissionRequested = permissionRequested,
                    onRequestPermission = onRequestPermission,
                    onOpenSettings = onOpenSettings
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Position the QR code inside the frame. Scanning stops automatically.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun CameraPermissionContent(
    message: String?,
    permissionRequested: Boolean,
    onRequestPermission: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = NotlyIcons.QrScan,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.85f),
            modifier = Modifier.size(40.dp)
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = if (message != null) "Camera unavailable" else "Camera access needed",
            style = MaterialTheme.typography.titleMedium,
            color = Color.White
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = message ?: "Allow camera access to scan QR codes.",
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.72f),
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(NotlyGradients.gold)
                    .clickable(onClick = onRequestPermission)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Allow camera",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = NotlyColors.deepShadow
                )
            }
            TextButton(onClick = onOpenSettings) {
                Text("App settings", color = Color.White.copy(alpha = 0.85f))
            }
        }
        if (permissionRequested) {
            Text(
                text = "If no dialog appears, enable Camera for Notly in app settings.",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.60f),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun ScanFrameOverlay(modifier: Modifier = Modifier) {
    Canvas(modifier.padding(36.dp)) {
        val corner = 34.dp.toPx()
        val stroke = 4.dp.toPx()
        val color = Color.White.copy(alpha = 0.92f)

        fun bracket(from: Offset, horizontal: Float, vertical: Float) {
            drawLine(color, from, Offset(from.x + horizontal, from.y), stroke, cap = StrokeCap.Round)
            drawLine(color, from, Offset(from.x, from.y + vertical), stroke, cap = StrokeCap.Round)
        }

        bracket(Offset(0f, 0f), corner, corner)
        bracket(Offset(size.width, 0f), -corner, corner)
        bracket(Offset(0f, size.height), corner, -corner)
        bracket(Offset(size.width, size.height), -corner, -corner)
    }
}

// ── Manual entry & history ─────────────────────────────────────────────

@Composable
private fun ManualEntryCard(
    value: String,
    onValueChange: (String) -> Unit,
    onRead: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
        )
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = NotlyIcons.Edit,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Or paste QR content",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                NotlyTextField(
                    value = value,
                    onValueChange = onValueChange,
                    placeholder = "Paste content here",
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                SmallIconButton(
                    icon = NotlyIcons.Check,
                    contentDescription = "Read pasted content",
                    onClick = { if (value.isNotBlank()) onRead() },
                    tint = NotlyColors.onHero,
                    background = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun HistoryRow(
    entry: QrHistoryEntry,
    onOpen: () -> Unit,
    onCopy: () -> Unit,
    onDelete: () -> Unit
) {
    val content = remember(entry.content) { QrContentParser.parse(entry.content) }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outline.copy(alpha = 0.30f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpen)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = content.typeIcon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = content.typeLabel,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = content.previewText(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = NotlyDateFormat.noteTimestamp(entry.scannedAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.80f)
                )
            }
            SmallIconButton(
                icon = NotlyIcons.Copy,
                contentDescription = "Copy scanned content",
                onClick = onCopy
            )
            SmallIconButton(
                icon = NotlyIcons.Delete,
                contentDescription = "Delete scan",
                onClick = onDelete,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.60f)
            )
        }
    }
}

// ── Safe intent helpers ────────────────────────────────────────────────

private fun openWebsite(context: Context, url: String) {
    val uri = Uri.parse(url)
    if (uri.scheme?.lowercase() !in setOf("http", "https")) return
    launchSafely(context, Intent(Intent.ACTION_VIEW, uri), "No app can open this link")
}

private fun searchOnWeb(context: Context, query: String) {
    if (query.isBlank()) return
    val intent = Intent(Intent.ACTION_WEB_SEARCH).putExtra(SearchManager.QUERY, query)
    val fallback = Intent(
        Intent.ACTION_VIEW,
        Uri.parse("https://www.google.com/search?q=${Uri.encode(query)}")
    )
    if (!launchSafely(context, intent, null)) {
        launchSafely(context, fallback, "No app can search the web")
    }
}

private fun composeEmail(context: Context, email: QrContent.Email) {
    val uri = Uri.fromParts("mailto", email.address, null).buildUpon()
        .appendQueryParameter("subject", email.subject.orEmpty())
        .appendQueryParameter("body", email.body.orEmpty())
        .build()
    launchSafely(
        context,
        Intent(Intent.ACTION_SENDTO, uri),
        "No email app found"
    )
}

private fun dialNumber(context: Context, number: String) {
    launchSafely(
        context,
        Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", number, null)),
        "No dialer app found"
    )
}

private fun sendSms(context: Context, sms: QrContent.Sms) {
    val intent = Intent(Intent.ACTION_SENDTO, Uri.fromParts("smsto", sms.number, null))
        .putExtra("sms_body", sms.message.orEmpty())
    launchSafely(context, intent, "No messaging app found")
}

private fun addContact(context: Context, contact: QrContent.Contact) {
    val intent = Intent(Intent.ACTION_INSERT).apply {
        type = ContactsContract.Contacts.CONTENT_TYPE
        contact.name?.let { putExtra(ContactsContract.Intents.Insert.NAME, it) }
        contact.phones.firstOrNull()
            ?.let { putExtra(ContactsContract.Intents.Insert.PHONE, it) }
        contact.emails.firstOrNull()
            ?.let { putExtra(ContactsContract.Intents.Insert.EMAIL, it) }
        contact.organization?.let { putExtra(ContactsContract.Intents.Insert.COMPANY, it) }
    }
    launchSafely(context, intent, "No contacts app found")
}

private fun openWifiSettings(context: Context) {
    launchSafely(context, Intent(Settings.ACTION_WIFI_SETTINGS), "Could not open Wi-Fi settings")
}

private fun openAppSettings(context: Context) {
    launchSafely(
        context,
        Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.parse("package:${context.packageName}")
        ),
        "Could not open app settings"
    )
}

private fun shareText(context: Context, text: String) {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    launchSafely(context, Intent.createChooser(send, "Share QR content"), "Nothing to share with")
}

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("QR content", text))
}

private fun launchSafely(context: Context, intent: Intent, errorMessage: String?): Boolean = try {
    context.startActivity(intent)
    true
} catch (_: ActivityNotFoundException) {
    errorMessage?.let { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() }
    false
} catch (_: Exception) {
    errorMessage?.let { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() }
    false
}
