package com.securesnap.workers

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.securesnap.data.db.AppDatabase
import com.securesnap.data.repository.CaptureEventRepositoryImpl
import com.securesnap.util.SecureStorageManager
import com.securesnap.util.SharedPreferenceManager

class CleanupWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    private val TAG = "CleanupWorker"

    // Poor man's dependency injection
    private val db by lazy { AppDatabase.getDatabase(appContext) }
    private val secureStorage by lazy { SecureStorageManager(appContext) }
    private val eventRepository by lazy { CaptureEventRepositoryImpl(db.captureEventDao(), secureStorage) }
    private val preferenceManager by lazy { SharedPreferenceManager(appContext) }

    override suspend fun doWork(): Result {
        Log.d(TAG, "CleanupWorker started.")
        try {
            val autoDeleteDays = preferenceManager.getInt(SharedPreferenceManager.KEY_AUTO_DELETE_DAYS, 7)

            if (autoDeleteDays > 0) {
                Log.d(TAG, "Deleting events older than $autoDeleteDays days.")
                eventRepository.deleteOldEvents(autoDeleteDays)
            } else {
                Log.d(TAG, "Auto-delete is disabled.")
            }

            return Result.success()
        } catch (e: Exception) {
            Log.e(TAG, "Error during cleanup.", e)
            return Result.failure()
        }
    }

    companion object {
        const val WORK_NAME = "com.securesnap.workers.CleanupWorker"
    }
}
