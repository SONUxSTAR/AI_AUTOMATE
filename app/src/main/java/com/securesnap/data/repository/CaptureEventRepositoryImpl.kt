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

package com.securesnap.data.repository

import com.securesnap.data.db.CaptureEventDao
import com.securesnap.data.models.CaptureEvent
import com.securesnap.domain.CaptureEventRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

/**
 * Concrete implementation of the [CaptureEventRepository].
 * This class is the single source of truth for all [CaptureEvent] data.
 *
 * @param captureEventDao The DAO for accessing the local Room database.
 */
class CaptureEventRepositoryImpl(
    private val captureEventDao: CaptureEventDao
) : CaptureEventRepository {

    override fun getAllEvents(): Flow<List<CaptureEvent>> {
        return captureEventDao.getAllEvents()
    }

    override fun getEventById(id: Long): Flow<CaptureEvent?> {
        return captureEventDao.getEventById(id)
    }

    override suspend fun insertEvent(event: CaptureEvent) {
        withContext(Dispatchers.IO) {
            captureEventDao.insert(event)
        }
    }

    override suspend fun deleteEvent(event: CaptureEvent) {
        withContext(Dispatchers.IO) {
            captureEventDao.delete(event)
        }
    }

    override suspend fun clearAllEvents() {
        withContext(Dispatchers.IO) {
            captureEventDao.clearAll()
        }
    }
}
