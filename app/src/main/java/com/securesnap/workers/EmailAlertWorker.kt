package com.securesnap.workers

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.securesnap.data.db.AppDatabase
import com.securesnap.data.repository.CaptureEventRepositoryImpl
import com.securesnap.services.EmailAlerter
import com.securesnap.util.SecureStorageManager
import com.securesnap.util.SharedPreferenceManager

class EmailAlertWorker(
    private val appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    private val TAG = "EmailAlertWorker"

    // Poor man's dependency injection
    private val db by lazy { AppDatabase.getDatabase(appContext) }
    private val secureStorage by lazy { SecureStorageManager(appContext) }
    private val eventRepository by lazy { CaptureEventRepositoryImpl(db.captureEventDao(), secureStorage) }
    private val preferenceManager by lazy { SharedPreferenceManager(appContext) }
    private val emailAlerter by lazy { EmailAlerter() }

    override suspend fun doWork(): Result {
        val eventId = inputData.getLong("EVENT_ID", -1)
        if (eventId == -1L) {
            Log.e(TAG, "No event ID provided.")
            return Result.failure()
        }
        Log.d(TAG, "EmailAlertWorker started for event ID: $eventId")

        val event = eventRepository.getEventById(eventId)
        if (event == null) {
            Log.e(TAG, "Event with ID $eventId not found.")
            // Don't retry if the event is gone
            return Result.success()
        }

        val smtpConfig = getSmtpConfig()
        if (smtpConfig == null) {
            Log.e(TAG, "SMTP is not configured. Cannot send email.")
            return Result.failure() // Can retry if configured later
        }

        return try {
            val photoStream = eventRepository.getDecryptedPhotoStream(event.photoPath)
            emailAlerter.sendEmailWithAttachment(smtpConfig, event, photoStream)
            Result.success()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to send email. Will retry.", e)
            Result.retry()
        }
    }

    private fun getSmtpConfig(): EmailAlerter.SmtpConfig? {
        val host = preferenceManager.getString(SharedPreferenceManager.KEY_SMTP_HOST)
        val port = preferenceManager.getString(SharedPreferenceManager.KEY_SMTP_PORT)
        val user = preferenceManager.getString(SharedPreferenceManager.KEY_SMTP_USER)
        val pass = preferenceManager.getString(SharedPreferenceManager.KEY_SMTP_PASS) // This should be decrypted
        val recipient = preferenceManager.getString(SharedPreferenceManager.KEY_SMTP_RECIPIENT)

        if (host.isNullOrBlank() || port.isNullOrBlank() || user.isNullOrBlank() || pass.isNullOrBlank() || recipient.isNullOrBlank()) {
            return null
        }
        // TODO: Decrypt password from Keystore before using it.
        return EmailAlerter.SmtpConfig(host, port, user, pass, recipient)
    }
}
