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

package com.securesnap.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.securesnap.data.models.CaptureEvent
import kotlinx.coroutines.flow.Flow
import java.util.Date

/**
 * Data Access Object (DAO) for the [CaptureEvent] entity.
 * This interface defines all the database operations for capture events.
 */
@Dao
interface CaptureEventDao {

    /**
     * Inserts a new capture event into the database. If there's a conflict, it will be ignored.
     * @param event The [CaptureEvent] to insert.
     * @return The row ID of the newly inserted event.
     */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(event: CaptureEvent): Long

    /**
     * Retrieves all capture events from the database, ordered by the most recent first.
     * @return A [Flow] emitting a list of all [CaptureEvent]s. The Flow will automatically
     *         emit a new list whenever the data changes.
     */
    @Query("SELECT * FROM capture_events ORDER BY timestamp DESC")
    fun getAllEvents(): Flow<List<CaptureEvent>>

    /**
     * Retrieves a single capture event by its unique ID.
     * @param id The ID of the event to retrieve.
     * @return A [Flow] emitting the [CaptureEvent], or null if not found.
     */
    @Query("SELECT * FROM capture_events WHERE id = :id")
    fun getEventById(id: Long): Flow<CaptureEvent?>

    /**
     * Deletes a specific capture event from the database.
     * @param event The [CaptureEvent] to delete.
     */
    @Delete
    suspend fun delete(event: CaptureEvent)

    /**
     * Deletes all events from the capture_events table.
     */
    @Query("DELETE FROM capture_events")
    suspend fun clearAll()

    /**
     * Deletes all events that were captured before a specified date.
     * This is useful for implementing an auto-delete policy.
     * @param cutoffDate The date before which all events should be deleted.
     */
    @Query("DELETE FROM capture_events WHERE timestamp < :cutoffTimestamp")
    suspend fun deleteOlderThan(cutoffTimestamp: Long)
}
