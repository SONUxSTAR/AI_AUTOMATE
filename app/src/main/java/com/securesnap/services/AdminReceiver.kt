package com.securesnap.services

import android.app.admin.DeviceAdminReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.securesnap.util.SharedPreferenceManager
import com.securesnap.workers.CaptureWorker

// Renaming the file content to AdminReceiver to match the manifest.
// The file name on disk is IntruderDetectorReceiver.kt, but the class name is what matters.
class AdminReceiver : DeviceAdminReceiver() {

    private val TAG = "AdminReceiver"

    override fun onPasswordFailed(context: Context, intent: Intent) {
        super.onPasswordFailed(context, intent)
        Log.d(TAG, "Password failed attempt detected.")

        val prefs = SharedPreferenceManager(context)
        if (!prefs.isAppEnabled()) {
            Log.d(TAG, "SecureSnap is disabled. Ignoring event.")
            return
        }

        // TODO: Implement attempt counting logic here if needed.
        // For now, trigger on first failure.

        Log.i(TAG, "Triggering capture worker.")
        val captureWorkRequest = OneTimeWorkRequestBuilder<CaptureWorker>().build()
        WorkManager.getInstance(context).enqueue(captureWorkRequest)
    }

    override fun onEnabled(context: Context, intent: Intent) {
        super.onEnabled(context, intent)
        Log.d(TAG, "Device admin enabled.")
    }

    override fun onDisabled(context: Context, intent: Intent) {
        super.onDisabled(context, intent)
        Log.d(TAG, "Device admin disabled.")
    }
}
