package com.dtechsaurabh.notly.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.dtechsaurabh.notly.MainActivity
import com.dtechsaurabh.notly.R
import com.dtechsaurabh.notly.data.Reminder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Builds the reminder notifications. The channel uses the system's default
 * notification sound and high importance so reminders pop up on top.
 */
object NotlyNotifications {

    const val CHANNEL_ID = "notly_reminders"
    private const val CHANNEL_NAME = "Reminders"
    private const val TEST_NOTIFICATION_ID = 1

    const val ACTION_DISMISS = "com.dtechsaurabh.notly.action.DISMISS_REMINDER"
    const val EXTRA_NOTIFICATION_ID = "notification_id"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java)
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return

        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Note and checklist reminders"
            val sound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            if (sound != null) {
                setSound(
                    sound,
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
            }
        }
        manager.createNotificationChannel(channel)
    }

    fun showReminder(context: Context, reminder: Reminder, isPre: Boolean) {
        ensureChannel(context)
        if (!canPostNotifications(context)) return

        val notificationId = notificationId(reminder.id, isPre)
        val time = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(reminder.dueAt))
        val contentText = when {
            isPre -> "In 2 minutes · starts at $time"
            reminder.note.isNotBlank() -> "${reminder.note} · $time"
            else -> "Now · $time"
        }

        val openAppIntent = openAppIntent(context)

        val dismissIntent = PendingIntent.getBroadcast(
            context,
            notificationId,
            Intent(context, ReminderActionReceiver::class.java)
                .setAction(ACTION_DISMISS)
                .putExtra(EXTRA_NOTIFICATION_ID, notificationId),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_bell)
            .setContentTitle(if (isPre) "${reminder.title} in 2 minutes" else reminder.title)
            .setContentText(contentText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(contentText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
            .setContentIntent(openAppIntent)
            .addAction(0, "OK", openAppIntent)
            .addAction(0, "Dismiss", dismissIntent)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        } catch (_: SecurityException) {
            // Permission was revoked between the check and the call.
        }

        // The early notification is no longer useful once the due one is shown.
        if (!isPre) {
            NotificationManagerCompat.from(context)
                .cancel(notificationId(reminder.id, isPre = true))
        }
    }

    /**
     * Posts an immediate notification so users can confirm that notifications
     * and the sound work on their device.
     */
    fun showTestNotification(context: Context) {
        ensureChannel(context)
        if (!canPostNotifications(context)) return

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_bell)
            .setContentTitle("Notly test reminder")
            .setContentText("If you can hear this, notifications are working.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
            .setContentIntent(openAppIntent(context))
            .build()

        try {
            NotificationManagerCompat.from(context).notify(TEST_NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
            // Permission was revoked between the check and the call.
        }
    }

    fun cancel(context: Context, notificationId: Int) {
        NotificationManagerCompat.from(context).cancel(notificationId)
    }

    private fun openAppIntent(context: Context): PendingIntent =
        PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

    private fun canPostNotifications(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

    private fun notificationId(reminderId: String, isPre: Boolean): Int =
        "$reminderId:${if (isPre) "pre" else "due"}".hashCode()
}
