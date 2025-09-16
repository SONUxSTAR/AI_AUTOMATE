package com.securesnap.ui.settings

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import com.securesnap.R
import com.securesnap.services.AdminReceiver
import com.securesnap.util.SharedPreferenceManager

class SettingsFragment : PreferenceFragmentCompat() {

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        setPreferencesFromResource(R.xml.preferences, rootKey)

        // Handle Stealth Mode preference
        findPreference<Preference>(SharedPreferenceManager.KEY_STEALTH_MODE)?.setOnPreferenceChangeListener { _, newValue ->
            handleStealthMode(newValue as Boolean)
            true
        }

        // Handle Uninstall Helper preference
        findPreference<Preference>(SharedPreferenceManager.KEY_UNINSTALL_HELPER)?.setOnPreferenceClickListener {
            deactivateDeviceAdmin()
            true
        }
    }

    private fun handleStealthMode(enabled: Boolean) {
        AlertDialog.Builder(requireContext())
            .setTitle(if (enabled) "Enable Stealth Mode?" else "Disable Stealth Mode?")
            .setMessage(R.string.pref_dialog_stealth_mode_warning)
            .setPositiveButton("Confirm") { _, _ ->
                setStealthMode(enabled)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun setStealthMode(enable: Boolean) {
        val componentName = ComponentName(requireContext(), "com.securesnap.Launcher")
        val newStatus = if (enable) {
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        } else {
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        }
        requireActivity().packageManager.setComponentEnabledSetting(
            componentName,
            newStatus,
            PackageManager.DONT_KILL_APP
        )
    }

    private fun deactivateDeviceAdmin() {
        val devicePolicyManager = requireContext().getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        val adminComponent = ComponentName(requireContext(), AdminReceiver::class.java)
        if (devicePolicyManager.isAdminActive(adminComponent)) {
            devicePolicyManager.removeActiveAdmin(adminComponent)
            // The system will guide the user through deactivation.
        }
    }
}
