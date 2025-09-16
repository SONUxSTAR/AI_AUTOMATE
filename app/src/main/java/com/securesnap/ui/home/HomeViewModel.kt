package com.securesnap.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.securesnap.data.models.CaptureEvent
import com.securesnap.domain.CaptureEventRepository
import kotlinx.coroutines.launch

class HomeViewModel(private val repository: CaptureEventRepository) : ViewModel() {

    // Expose a LiveData stream of events from the repository's Flow
    val allEvents = repository.getAllEvents().asLiveData()

    fun deleteEvent(event: CaptureEvent) {
        viewModelScope.launch {
            repository.deleteEvent(event)
        }
    }
}
