// Copyright 2024 Jules
//
// Licensed under the Apache License, Version 2.0 (the "License");
// you may not use this file except in compliance with the License.
// You may obtain a copy of the License at
//
//     http://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing, software
// distributed under the License is distributed on an "AS-IS" BASIS,
// WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// See the License for the specific language governing permissions and
// limitations under the License.

package com.securesnap.util

import android.content.Context
import android.content.SharedPreferences
import androidx.preference.PreferenceManager

/**
 * A utility class for easily accessing app settings from SharedPreferences.
 */
class SharedPreferenceManager(context: Context) {
    private val prefs: SharedPreferences = PreferenceManager.getDefaultSharedPreferences(context)

    val isServiceEnabled: Boolean
        get() = prefs.getBoolean("pref_service_enabled", false)

    val isEmailAlertEnabled: Boolean
        get() = prefs.getBoolean("pref_email_alert_enabled", false)

    val smtpHost: String
        get() = prefs.getString("pref_smtp_host", "") ?: ""

    val smtpPort: String
        get() = prefs.getString("pref_smtp_port", "587") ?: "587"

    val smtpUser: String
        get() = prefs.getString("pref_smtp_user", "") ?: ""

    val recipientEmail: String
        get() = prefs.getString("pref_recipient_email", "") ?: ""
}
