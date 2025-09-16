package com.securesnap.workers

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.os.BatteryManager
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.securesnap.data.models.CaptureEvent
import com.securesnap.data.repository.CaptureEventRepositoryImpl
import com.securesnap.data.db.AppDatabase
import com.securesnap.domain.CameraFacing
import com.securesnap.services.CameraServiceImpl
import com.securesnap.services.LocationServiceImpl
import com.securesnap.util.SecureStorageManager
import com.securesnap.util.SharedPreferenceManager
import java.util.Date
import java.util.UUID

class CaptureWorker(
    private val appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    private val TAG = "CaptureWorker"

    // Poor man's dependency injection
    private val db by lazy { AppDatabase.getDatabase(appContext) }
    private val secureStorage by lazy { SecureStorageManager(appContext) }
    private val eventRepository by lazy { CaptureEventRepositoryImpl(db.captureEventDao(), secureStorage) }
    private val cameraService by lazy { CameraServiceImpl(appContext) }
    private val locationService by lazy { LocationServiceImpl(appContext) }
    private val preferenceManager by lazy { SharedPreferenceManager(appContext) }

    override suspend fun doWork(): Result {
        Log.d(TAG, "CaptureWorker started.")

        try {
            // 1. Get Device Status
            val batteryLevel = getBatteryLevel()
            val networkStatus = getNetworkStatus()
            Log.d(TAG, "Device status: Battery=$batteryLevel%, Network=$networkStatus")

            // 2. Get Location
            val location = locationService.getLastKnownLocation()
            Log.d(TAG, "Location: ${location?.latitude}, ${location?.longitude}")

            // 3. Take Photo
            val photoFileName = "IMG_${UUID.randomUUID()}.jpg"
            val encryptedFile = secureStorage.getEncryptedFile(photoFileName)

            val cameraToUse = if (preferenceManager.getString(SharedPreferenceManager.KEY_CAMERA_SELECT, "front") == "front") {
                CameraFacing.FRONT
            } else {
                CameraFacing.BACK
            }

            val success = encryptedFile.openFileOutput().use { outputStream ->
                cameraService.takePhoto(cameraToUse, outputStream)
            }

            if (!success) {
                Log.e(TAG, "Failed to capture photo.")
                return Result.failure()
            }
            Log.d(TAG, "Photo captured and saved to $photoFileName")

            // 4. Save Event to Database
            val event = CaptureEvent(
                timestamp = Date(),
                photoPath = photoFileName,
                latitude = location?.latitude,
                longitude = location?.longitude,
                batteryLevel = batteryLevel,
                networkStatus = networkStatus
            )
            val eventId = eventRepository.addEvent(event)
            Log.d(TAG, "Event saved to database with ID: $eventId")

            // 5. Trigger Alert Worker
            scheduleEmailAlert(eventId)

            return Result.success()
        } catch (e: Exception) {
            Log.e(TAG, "Error in CaptureWorker", e)
            return Result.failure()
        }
    }

    private fun getBatteryLevel(): Int {
        val batteryManager = appContext.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        return batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
    }

    private fun getNetworkStatus(): String {
        val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val activeNetwork = cm.activeNetworkInfo
        return when {
            activeNetwork?.isConnected == true -> activeNetwork.typeName
            else -> "Not Connected"
        }
    }

    private fun scheduleEmailAlert(eventId: Long) {
        val emailWorkRequest = OneTimeWorkRequestBuilder<EmailAlertWorker>()
            .setInputData(Data.Builder().putLong("EVENT_ID", eventId).build())
            .build()
        WorkManager.getInstance(appContext).enqueue(emailWorkRequest)
        Log.d(TAG, "EmailAlertWorker scheduled for event ID: $eventId")
    }
}
