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

package com.securesnap.domain

import com.securesnap.data.models.CaptureEvent
import kotlinx.coroutines.flow.Flow

/**
 * Interface for the repository that manages [CaptureEvent] data.
 * This acts as a contract for the data layer, abstracting the data source
 * from the UI/ViewModel layer.
 */
interface CaptureEventRepository {

    /**
     * Retrieves all capture events as a reactive stream.
     */
    fun getAllEvents(): Flow<List<CaptureEvent>>

    /**
     * Retrieves a single capture event by its ID.
     * @param id The ID of the event.
     */
    fun getEventById(id: Long): Flow<CaptureEvent?>

    /**
     * Inserts a new capture event.
     * @param event The [CaptureEvent] to insert.
     */
    suspend fun insertEvent(event: CaptureEvent)

    /**
     * Deletes a specific capture event.
     * @param event The [CaptureEvent] to delete.
     */
    suspend fun deleteEvent(event: CaptureEvent)

    /**
     * Deletes all capture events from the data source.
     */
    suspend fun clearAllEvents()
}
