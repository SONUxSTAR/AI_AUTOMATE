package com.securesnap.ui

import android.app.Application
import com.securesnap.data.db.AppDatabase
import com.securesnap.data.repository.CaptureEventRepositoryImpl
import com.securesnap.domain.CaptureEventRepository
import com.securesnap.util.SecureStorageManager
import com.securesnap.util.SharedPreferenceManager

class BaseApplication : Application() {

    // Simple service locator for dependency injection
    lateinit var eventRepository: CaptureEventRepository
    lateinit var preferenceManager: SharedPreferenceManager

    override fun onCreate() {
        super.onCreate()

        // Initialize dependencies
        val db = AppDatabase.getDatabase(this)
        val secureStorage = SecureStorageManager(this)
        eventRepository = CaptureEventRepositoryImpl(db.captureEventDao(), secureStorage)
        preferenceManager = SharedPreferenceManager(this)
    }
}
