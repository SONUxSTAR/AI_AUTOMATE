package com.securesnap.util

import android.content.Context
import android.content.SharedPreferences
import androidx.preference.PreferenceManager

class SharedPreferenceManager(context: Context) {

    private val prefs: SharedPreferences = PreferenceManager.getDefaultSharedPreferences(context)

    companion object {
        // General
        const val KEY_APP_ENABLED = "pref_app_enabled"

        // Trigger
        const val KEY_UNLOCK_ATTEMPTS = "pref_unlock_attempts"
        const val KEY_USE_APP_LOCK = "pref_use_app_lock"

        // Capture
        const val KEY_CAMERA_SELECT = "pref_camera_select"
        const val KEY_PHOTO_COUNT = "pref_photo_count"
        const val KEY_CAPTURE_DELAY = "pref_capture_delay"

        // Storage
        const val KEY_AUTO_DELETE_DAYS = "pref_auto_delete"

        // SMTP
        const val KEY_SMTP_HOST = "pref_smtp_host"
        const val KEY_SMTP_PORT = "pref_smtp_port"
        const val KEY_SMTP_USER = "pref_smtp_user"
        const val KEY_SMTP_PASS = "pref_smtp_password"
        const val KEY_SMTP_RECIPIENT = "pref_smtp_recipient"

        // Advanced
        const val KEY_STEALTH_MODE = "pref_stealth_mode"
    }

    fun isAppEnabled(): Boolean = prefs.getBoolean(KEY_APP_ENABLED, false)

    fun getUnlockAttempts(): Int = prefs.getString(KEY_UNLOCK_ATTEMPTS, "1")?.toIntOrNull() ?: 1

    fun isStealthModeEnabled(): Boolean = prefs.getBoolean(KEY_STEALTH_MODE, false)

    // Example of getting a value
    fun getString(key: String, defaultValue: String? = null): String? {
        return prefs.getString(key, defaultValue)
    }

    fun getInt(key: String, defaultValue: Int = 0): Int {
        // Preference library often saves numbers as strings
        return prefs.getString(key, defaultValue.toString())?.toIntOrNull() ?: defaultValue
    }

    fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener) {
        prefs.registerOnSharedPreferenceChangeListener(listener)
    }

    fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener) {
        prefs.unregisterOnSharedPreferenceChangeListener(listener)
    }
}
