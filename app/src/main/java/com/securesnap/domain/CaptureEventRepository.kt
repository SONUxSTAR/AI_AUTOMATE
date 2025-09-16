package com.securesnap.domain

import com.securesnap.data.models.CaptureEvent
import kotlinx.coroutines.flow.Flow
import java.io.InputStream

interface CaptureEventRepository {
    fun getAllEvents(): Flow<List<CaptureEvent>>
    suspend fun getEventById(id: Long): CaptureEvent?
    suspend fun addEvent(event: CaptureEvent): Long
    suspend fun deleteEvent(event: CaptureEvent)
    suspend fun clearAllEvents()
    suspend fun deleteOldEvents(days: Int)
    fun getDecryptedPhotoStream(path: String): InputStream
}
