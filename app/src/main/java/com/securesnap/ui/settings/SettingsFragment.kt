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

package com.securesnap.ui.settings

import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.text.InputType
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.preference.EditTextPreference
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import androidx.preference.SwitchPreferenceCompat
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.securesnap.R
import com.securesnap.ui.MainActivity
import com.securesnap.util.DeviceAdminManager
import com.securesnap.util.SecureStorageManager
import com.securesnap.workers.CaptureWorker

class SettingsFragment : PreferenceFragmentCompat() {

    private lateinit var secureStorage: SecureStorageManager
    private lateinit var serviceEnabledPref: SwitchPreferenceCompat
    private lateinit var stealthModePref: SwitchPreferenceCompat

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        setPreferencesFromResource(R.xml.preferences, rootKey)
        secureStorage = SecureStorageManager(requireContext())

        serviceEnabledPref = findPreference("pref_service_enabled")!!
        stealthModePref = findPreference("pref_stealth_mode")!!

        setupServiceEnablePreference()
        setupTestCapturePreference()
        setupSmtpPasswordPreference()
        setupStealthModePreference()
    }

    override fun onResume() {
        super.onResume()
        // Update the state of the service switch based on whether device admin is active
        updateServiceSwitchState()
    }

    private fun setupServiceEnablePreference() {
        serviceEnabledPref.onPreferenceChangeListener = Preference.OnPreferenceChangeListener { _, newValue ->
            val isEnabled = newValue as Boolean
            if (isEnabled) {
                if (!DeviceAdminManager.isDeviceAdminActive(requireContext())) {
                    DeviceAdminManager.requestDeviceAdminActivation(requireActivity(), RC_DEVICE_ADMIN)
                    // We return false because we want to wait for the result from the activation screen
                    // The switch will be updated in onResume()
                    return@OnPreferenceChangeListener false
                }
            } else {
                // The user can disable the service, but we don't deactivate the admin permission here.
                // Deactivation must be done manually by the user in system settings.
                // We show a toast to inform them.
                Toast.makeText(requireContext(), "Service disabled. Admin permission remains active.", Toast.LENGTH_LONG).show()
            }
            true
        }
    }

    private fun setupTestCapturePreference() {
        findPreference<Preference>("pref_test_capture")?.setOnPreferenceClickListener {
            Toast.makeText(requireContext(), R.string.settings_test_capture_toast, Toast.LENGTH_SHORT).show()
            val captureWorkRequest = OneTimeWorkRequestBuilder<CaptureWorker>().build()
            WorkManager.getInstance(requireContext()).enqueue(captureWorkRequest)
            true
        }
    }

    private fun setupSmtpPasswordPreference() {
        val smtpPasswordPref = findPreference<Preference>("pref_smtp_password")!!
        val storedPassword = secureStorage.get(SecureStorageManager.KEY_SMTP_PASSWORD)
        smtpPasswordPref.summary = if (storedPassword.isNullOrEmpty()) "Not set" else "********"

        smtpPasswordPref.setOnPreferenceClickListener {
            showPasswordInputDialog(smtpPasswordPref)
            true
        }
    }

    private fun showPasswordInputDialog(preference: Preference) {
        val editText = EditText(requireContext()).apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        }

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.settings_smtp_password_title)
            .setView(editText)
            .setPositiveButton(R.string.dialog_ok) { _, _ ->
                val newPassword = editText.text.toString()
                if (newPassword.isNotBlank()) {
                    secureStorage.save(SecureStorageManager.KEY_SMTP_PASSWORD, newPassword)
                    preference.summary = "********"
                } else {
                    secureStorage.clear(SecureStorageManager.KEY_SMTP_PASSWORD)
                    preference.summary = "Not set"
                }
            }
            .setNegativeButton(R.string.dialog_cancel, null)
            .show()
    }

    private fun setupStealthModePreference() {
        stealthModePref.onPreferenceChangeListener = Preference.OnPreferenceChangeListener { _, newValue ->
            val enableStealth = newValue as Boolean
            showStealthModeConfirmation(enableStealth)
            // Return false because we handle the preference state change manually after dialog confirmation
            false
        }
    }

    private fun showStealthModeConfirmation(enable: Boolean) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Stealth Mode")
            .setMessage(R.string.settings_stealth_mode_warning)
            .setPositiveButton(R.string.dialog_yes) { _, _ ->
                setStealthMode(enable)
                stealthModePref.isChecked = enable
            }
            .setNegativeButton(R.string.dialog_no, null)
            .show()
    }

    private fun setStealthMode(enable: Boolean) {
        val packageManager = requireActivity().packageManager
        val mainActivity = ComponentName(requireContext(), MainActivity::class.java)
        val alias = ComponentName(requireContext(), "com.securesnap.LauncherAlias")

        packageManager.setComponentEnabledSetting(
            mainActivity,
            if (enable) PackageManager.COMPONENT_ENABLED_STATE_DISABLED else PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            PackageManager.DONT_KILL_APP
        )
        packageManager.setComponentEnabledSetting(
            alias,
            if (enable) PackageManager.COMPONENT_ENABLED_STATE_ENABLED else PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
            PackageManager.DONT_KILL_APP
        )
        Toast.makeText(requireContext(), "Stealth mode updated. A device restart may be required.", Toast.LENGTH_LONG).show()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == RC_DEVICE_ADMIN) {
            if (resultCode == Activity.RESULT_OK) {
                Toast.makeText(requireContext(), "Device admin activated!", Toast.LENGTH_SHORT).show()
                updateServiceSwitchState()
            } else {
                Toast.makeText(requireContext(), "Device admin activation failed.", Toast.LENGTH_SHORT).show()
                serviceEnabledPref.isChecked = false
            }
        }
    }

    private fun updateServiceSwitchState() {
        serviceEnabledPref.isChecked = DeviceAdminManager.isDeviceAdminActive(requireContext())
    }

    companion object {
        private const val RC_DEVICE_ADMIN = 101
    }
}
