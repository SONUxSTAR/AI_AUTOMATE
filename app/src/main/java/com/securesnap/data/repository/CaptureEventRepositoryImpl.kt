package com.securesnap.data.repository

import com.securesnap.data.db.CaptureEventDao
import com.securesnap.data.models.CaptureEvent
import com.securesnap.domain.CaptureEventRepository
import com.securesnap.util.SecureStorageManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.InputStream
import java.util.Calendar

class CaptureEventRepositoryImpl(
    private val dao: CaptureEventDao,
    private val secureStorageManager: SecureStorageManager
) : CaptureEventRepository {

    override fun getAllEvents(): Flow<List<CaptureEvent>> {
        return dao.getAllEvents()
    }

    override suspend fun getEventById(id: Long): CaptureEvent? {
        return withContext(Dispatchers.IO) {
            dao.getEventById(id)
        }
    }

    override suspend fun addEvent(event: CaptureEvent): Long {
        return withContext(Dispatchers.IO) {
            dao.insertEvent(event)
        }
    }

    override suspend fun deleteEvent(event: CaptureEvent) {
        withContext(Dispatchers.IO) {
            secureStorageManager.deleteEncryptedFile(event.photoPath)
            dao.deleteEventById(event.id)
        }
    }

    override suspend fun clearAllEvents() {
        withContext(Dispatchers.IO) {
            // This is inefficient for a large number of files, but simple.
            // A better approach would be to store files in a dedicated directory and wipe it.
            dao.getAllEvents().collect { events ->
                events.forEach { secureStorageManager.deleteEncryptedFile(it.photoPath) }
            }
            dao.clearAllEvents()
        }
    }

    override suspend fun deleteOldEvents(days: Int) {
        withContext(Dispatchers.IO) {
            val calendar = Calendar.getInstance()
            calendar.add(Calendar.DAY_OF_YEAR, -days)
            val threshold = calendar.timeInMillis
            dao.deleteEventsBefore(threshold)
            // TODO: Also delete associated image files from storage
        }
    }

    override fun getDecryptedPhotoStream(path: String): InputStream {
        val encryptedFile = secureStorageManager.getEncryptedFile(path)
        return encryptedFile.openFileInput()
    }
}
