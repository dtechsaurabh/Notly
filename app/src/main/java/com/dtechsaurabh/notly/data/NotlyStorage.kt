package com.dtechsaurabh.notly.data

import android.content.Context

/**
 * Small SharedPreferences-backed store so notes, reminders and the theme
 * choice survive a cold app start. No external dependency needed.
 */
class NotlyStorage(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadNotes(): List<Note>? = prefs.getString(KEY_NOTES, null)?.let(::decodeNotes)

    fun saveNotes(notes: List<Note>) {
        prefs.edit().putString(KEY_NOTES, encodeNotes(notes)).apply()
    }

    fun loadReminders(): List<Reminder>? = prefs.getString(KEY_REMINDERS, null)?.let(::decodeReminders)

    fun saveReminders(reminders: List<Reminder>) {
        prefs.edit().putString(KEY_REMINDERS, encodeReminders(reminders)).apply()
    }

    fun loadThemeModeName(): String? = prefs.getString(KEY_THEME, null)

    fun saveThemeModeName(name: String) {
        prefs.edit().putString(KEY_THEME, name).apply()
    }

    fun loadQrHistory(): List<QrHistoryEntry> =
        prefs.getString(KEY_QR_HISTORY, null)?.let(::decodeQrHistory).orEmpty()

    fun saveQrHistory(entries: List<QrHistoryEntry>) {
        prefs.edit().putString(KEY_QR_HISTORY, encodeQrHistory(entries)).apply()
    }

    /** Wipes every persisted key: notes, reminders and theme choice. */
    fun clearAll() {
        prefs.edit().clear().apply()
    }

    private companion object {
        const val PREFS_NAME = "notly_store"
        const val KEY_NOTES = "notes"
        const val KEY_REMINDERS = "reminders"
        const val KEY_THEME = "theme_mode"
        const val KEY_QR_HISTORY = "qr_history"
    }
}
