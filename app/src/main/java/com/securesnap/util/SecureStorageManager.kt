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
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

/**
 * Manages secure storage of sensitive data, such as passwords, using
 * Android's EncryptedSharedPreferences.
 */
class SecureStorageManager(context: Context) {

    private val sharedPreferences: SharedPreferences

    init {
        // Create a master key for encryption
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        // Initialize EncryptedSharedPreferences
        sharedPreferences = EncryptedSharedPreferences.create(
            context,
            ENCRYPTED_PREFS_FILE_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    /**
     * Saves a sensitive string value securely.
     * @param key The key under which to store the value.
     * @param value The string value to store.
     */
    fun save(key: String, value: String) {
        with(sharedPreferences.edit()) {
            putString(key, value)
            apply()
        }
    }

    /**
     * Retrieves a securely stored string value.
     * @param key The key of the value to retrieve.
     * @return The decrypted string value, or null if not found.
     */
    fun get(key: String): String? {
        return sharedPreferences.getString(key, null)
    }

    /**
     * Clears a securely stored value.
     * @param key The key of the value to remove.
     */
    fun clear(key: String) {
        with(sharedPreferences.edit()) {
            remove(key)
            apply()
        }
    }

    companion object {
        private const val ENCRYPTED_PREFS_FILE_NAME = "secure_snap_encrypted_prefs"
        const val KEY_SMTP_PASSWORD = "smtp_password"
    }
}
