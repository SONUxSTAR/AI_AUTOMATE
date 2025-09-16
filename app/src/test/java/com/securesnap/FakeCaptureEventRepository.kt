package com.securesnap

import com.securesnap.data.models.CaptureEvent
import com.securesnap.domain.CaptureEventRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import java.io.InputStream

class FakeCaptureEventRepository : CaptureEventRepository {

    private val events = mutableListOf<CaptureEvent>()
    private val eventsFlow = MutableStateFlow<List<CaptureEvent>>(emptyList())

    override fun getAllEvents(): Flow<List<CaptureEvent>> {
        return eventsFlow
    }

    override suspend fun getEventById(id: Long): CaptureEvent? {
        return events.find { it.id == id }
    }

    override suspend fun addEvent(event: CaptureEvent): Long {
        events.add(event)
        refreshFlow()
        return event.id
    }

    override suspend fun deleteEvent(event: CaptureEvent) {
        events.remove(event)
        refreshFlow()
    }

    override suspend fun clearAllEvents() {
        events.clear()
        refreshFlow()
    }

    override suspend fun deleteOldEvents(days: Int) {
        // Not implemented for this fake
    }

    override fun getDecryptedPhotoStream(path: String): InputStream {
        // Not implemented for this fake
        return InputStream.nullInputStream()
    }

    private fun refreshFlow() {
        eventsFlow.value = events.toList()
    }
}
