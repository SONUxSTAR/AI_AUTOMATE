package com.securesnap.ui.events

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.securesnap.data.models.CaptureEvent
import com.securesnap.domain.CaptureEventRepository
import kotlinx.coroutines.launch
import java.io.InputStream

class EventDetailViewModel(private val repository: CaptureEventRepository) : ViewModel() {

    private val _event = MutableLiveData<CaptureEvent?>()
    val event: LiveData<CaptureEvent?> = _event

    fun loadEvent(eventId: Long) {
        viewModelScope.launch {
            _event.value = repository.getEventById(eventId)
        }
    }

    fun getPhotoInputStream(path: String): InputStream {
        return repository.getDecryptedPhotoStream(path)
    }
}
