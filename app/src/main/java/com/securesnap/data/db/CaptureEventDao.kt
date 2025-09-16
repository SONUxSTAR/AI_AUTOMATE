package com.securesnap.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.securesnap.data.models.CaptureEvent
import kotlinx.coroutines.flow.Flow

@Dao
interface CaptureEventDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: CaptureEvent): Long

    @Query("SELECT * FROM capture_events ORDER BY timestamp DESC")
    fun getAllEvents(): Flow<List<CaptureEvent>>

    @Query("SELECT * FROM capture_events WHERE id = :id")
    suspend fun getEventById(id: Long): CaptureEvent?

    @Query("DELETE FROM capture_events WHERE id = :id")
    suspend fun deleteEventById(id: Long)

    @Query("DELETE FROM capture_events WHERE timestamp < :timestamp")
    suspend fun deleteEventsBefore(timestamp: Long)

    @Query("DELETE FROM capture_events")
    suspend fun clearAllEvents()
}
