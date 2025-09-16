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

package com.securesnap.workers

import android.Manifest
import android.app.Notification
import android.content.Context
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkerParameters
import com.securesnap.R
import com.securesnap.SecureSnapApp
import com.securesnap.data.models.CaptureEvent
import com.securesnap.domain.CameraService
import com.securesnap.domain.CaptureEventRepository
import com.securesnap.domain.LocationService
import com.securesnap.services.CameraServiceImpl
import com.securesnap.services.LocationServiceImpl
import java.util.Date

class CaptureWorker(
    private val appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    // Manually getting the repository from the Application class
    private val eventRepository: CaptureEventRepository by lazy {
        (appContext as SecureSnapApp).repository
    }
    // Instantiate the services
    private val cameraService: CameraService = CameraServiceImpl(appContext)
    private val locationService: LocationService = LocationServiceImpl(appContext)


    override suspend fun doWork(): Result {
        Log.d(TAG, "CaptureWorker started.")

        if (ActivityCompat.checkSelfPermission(appContext, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            Log.e(TAG, "Camera permission not granted. Cannot proceed.")
            return Result.failure()
        }

        val foregroundInfo = createForegroundInfo(appContext.getString(R.string.notification_text_running))
        setForeground(foregroundInfo)

        try {
            // 1. Capture Photo
            val photoFile = cameraService.takePhoto(CameraService.CameraSelector.FRONT)
            if (photoFile == null) {
                Log.e(TAG, "Failed to capture photo.")
                return Result.failure()
            }
            Log.d(TAG, "Photo captured successfully at ${photoFile.absolutePath}")

            // 2. Fetch Location
            val location = locationService.getLastKnownLocation()
            Log.d(TAG, "Location fetched: ${location?.latitude}, ${location?.longitude}")

            // 3. Get Device Status
            val batteryLevel = getBatteryLevel()
            val networkType = getNetworkType()

            // 4. Create CaptureEvent
            val event = CaptureEvent(
                timestamp = Date(),
                photoPath = photoFile.absolutePath,
                latitude = location?.latitude,
                longitude = location?.longitude,
                batteryLevel = batteryLevel,
                networkType = networkType
            )

            // 5. Save to Database
            eventRepository.insertEvent(event)
            Log.d(TAG, "Event saved to database.")

            // 6. Trigger Alerting mechanism
            sendAlerts(event)

            // Update notification to show success
            val successNotification = createNotification(appContext.getString(R.string.notification_text_success))
            notificationManager.notify(NOTIFICATION_ID, successNotification)


            return Result.success()

        } catch (e: Exception) {
            Log.e(TAG, "Error during capture work", e)
            val failureNotification = createNotification(appContext.getString(R.string.notification_text_failure))
            notificationManager.notify(NOTIFICATION_ID, failureNotification)
            return Result.failure()
        }
    }

    private suspend fun sendAlerts(event: CaptureEvent) {
        val prefs = com.securesnap.util.SharedPreferenceManager(appContext)
        if (prefs.isEmailAlertEnabled) {
            val secureStorage = com.securesnap.util.SecureStorageManager(appContext)
            val password = secureStorage.get(com.securesnap.util.SecureStorageManager.KEY_SMTP_PASSWORD)

            if (password.isNullOrBlank() || prefs.smtpHost.isBlank() || prefs.recipientEmail.isBlank()) {
                Log.w(TAG, "SMTP settings are incomplete. Skipping email alert.")
                return
            }

            val alerter = com.securesnap.services.EmailAlerter()
            try {
                setForeground(createForegroundInfo(appContext.getString(R.string.notification_text_sending_alert)))
                alerter.sendEmailAlert(
                    event = event,
                    smtpHost = prefs.smtpHost,
                    smtpPort = prefs.smtpPort,
                    smtpUser = prefs.smtpUser,
                    smtpPass = password,
                    recipient = prefs.recipientEmail
                )
                Log.i(TAG, "Email alert task completed.")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to send email alert.", e)
                // We don't fail the whole worker if the alert fails,
                // as the capture itself was successful.
            }
        }
    }

    private fun getBatteryLevel(): Int {
        val batteryManager = appContext.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        return batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
    }

    private fun getNetworkType(): String {
        val connectivityManager = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork ?: return "NONE"
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return "UNKNOWN"

        return when {
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "WIFI"
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "MOBILE"
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "ETHERNET"
            else -> "UNKNOWN"
        }
    }

    private fun createForegroundInfo(contentText: String): ForegroundInfo {
        val notification = createNotification(contentText)
        return ForegroundInfo(NOTIFICATION_ID, notification)
    }

    private fun createNotification(contentText: String): Notification {
        return NotificationCompat.Builder(appContext, SecureSnapApp.CHANNEL_ID)
            .setContentTitle(appContext.getString(R.string.notification_title))
            .setContentText(contentText)
            .setSmallIcon(R.drawable.ic_placeholder_logo)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private val notificationManager =
        appContext.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager

    companion object {
        private const val TAG = "CaptureWorker"
        private const val NOTIFICATION_ID = 101
    }
}
