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

package com.securesnap

import com.securesnap.data.models.CaptureEvent
import com.securesnap.domain.CaptureEventRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf

/**
 * A fake implementation of [CaptureEventRepository] for use in tests.
 * This allows for controlled testing of ViewModels without depending on a real database.
 */
class FakeCaptureEventRepository : CaptureEventRepository {

    private val events = mutableListOf<CaptureEvent>()
    private val eventsFlow = MutableStateFlow<List<CaptureEvent>>(emptyList())

    override fun getAllEvents(): Flow<List<CaptureEvent>> {
        return eventsFlow.asStateFlow()
    }

    override fun getEventById(id: Long): Flow<CaptureEvent?> {
        return flowOf(events.find { it.id == id })
    }

    override suspend fun insertEvent(event: CaptureEvent) {
        events.add(event)
        refreshFlow()
    }

    override suspend fun deleteEvent(event: CaptureEvent) {
        events.remove(event)
        refreshFlow()
    }

    override suspend fun clearAllEvents() {
        events.clear()
        refreshFlow()
    }

    private fun refreshFlow() {
        eventsFlow.value = events.toList()
    }
}
