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

package com.securesnap.ui.events

import androidx.lifecycle.ViewModel
import com.securesnap.data.models.CaptureEvent
import com.securesnap.domain.CaptureEventRepository
import kotlinx.coroutines.flow.Flow

class EventDetailViewModel(
    private val repository: CaptureEventRepository,
    private val eventId: Long
) : ViewModel() {

    /**
     * A Flow that emits the specific [CaptureEvent] for the given eventId.
     */
    val event: Flow<CaptureEvent?> = repository.getEventById(eventId)
}
