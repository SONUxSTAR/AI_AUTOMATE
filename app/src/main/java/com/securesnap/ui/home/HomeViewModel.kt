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

package com.securesnap.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.securesnap.data.models.CaptureEvent
import com.securesnap.domain.CaptureEventRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class HomeViewModel(
    private val repository: CaptureEventRepository
) : ViewModel() {

    /**
     * A StateFlow that emits the current list of all captured events.
     * The list is collected from the repository and cached in the ViewModel scope,
     * ensuring it survives configuration changes and shares the same data stream
     * with all observers.
     */
    val events: StateFlow<List<CaptureEvent>> = repository.getAllEvents()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000), // Stop collecting after 5s of no subscribers
            initialValue = emptyList() // Initial value before the first emission from the repository
        )

    // In a more complex app, you might also have StateFlows for UI state like:
    // val isLoading = MutableStateFlow(false)
    // val errorMessage = MutableStateFlow<String?>(null)
}
