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

package com.securesnap.services

import android.app.admin.DeviceAdminReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.Toast
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.securesnap.R
import com.securesnap.workers.CaptureWorker

/**
 * A [DeviceAdminReceiver] responsible for detecting failed device unlock attempts.
 * This is the primary trigger for the app's core functionality.
 *
 * NOTE ON MODERN ANDROID:
 * The `onPasswordFailed` callback has significant limitations on Android 10+ and may not be invoked
 * reliably, especially for non-password screen lock types (e.g., pattern, PIN, biometrics).
 * Its effectiveness is highly dependent on the device manufacturer's implementation.
 * This implementation is provided for compatibility with older devices. A more reliable fallback,
 * such as a custom app-level lock screen, is recommended for modern OS versions.
 */
class IntruderDetectorReceiver : DeviceAdminReceiver() {

    override fun onEnabled(context: Context, intent: Intent) {
        super.onEnabled(context, intent)
        Log.d(TAG, "Device admin enabled")
        Toast.makeText(context, R.string.device_admin_label, Toast.LENGTH_SHORT).show()
    }

    override fun onDisabled(context: Context, intent: Intent) {
        super.onDisabled(context, intent)
        Log.d(TAG, "Device admin disabled")
        Toast.makeText(context, "SecureSnap device admin disabled.", Toast.LENGTH_SHORT).show()
    }

    /**
     * Called after the user has failed to enter the device password a certain number of times.
     * The number of failed attempts is configured by the user in system settings.
     */
    override fun onPasswordFailed(context: Context, intent: Intent) {
        super.onPasswordFailed(context, intent)

        // Check if the service is enabled in preferences before proceeding.
        val prefs = com.securesnap.util.SharedPreferenceManager(context)
        if (!prefs.isServiceEnabled) {
            Log.d(TAG, "Service is disabled in settings, ignoring failed attempt.")
            return
        }

        Log.w(TAG, "A failed password attempt was detected. Enqueuing capture work.")

        // Schedule the capture work using WorkManager to ensure it runs off the main thread
        // and can complete even if the app process is killed.
        val captureWorkRequest = OneTimeWorkRequestBuilder<CaptureWorker>().build()
        WorkManager.getInstance(context).enqueue(captureWorkRequest)
    }

    companion object {
        private const val TAG = "IntruderDetector"
    }
}
