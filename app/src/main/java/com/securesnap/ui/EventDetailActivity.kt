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

package com.securesnap.ui

import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.securesnap.SecureSnapApp
import com.securesnap.data.models.CaptureEvent
import com.securesnap.databinding.ActivityEventDetailBinding
import com.securesnap.ui.events.EventDetailViewModel
import com.securesnap.ui.events.EventDetailViewModelFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale

class EventDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEventDetailBinding
    private val eventId by lazy { intent.getLongExtra(EXTRA_EVENT_ID, -1) }

    private val viewModel: EventDetailViewModel by viewModels {
        EventDetailViewModelFactory((application as SecureSnapApp).repository, eventId)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEventDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        title = "Event Details"

        if (eventId == -1L) {
            // Handle error case where ID is not passed
            finish()
            return
        }

        observeEvent()
    }

    private fun observeEvent() {
        lifecycleScope.launch {
            viewModel.event.collectLatest { event ->
                event?.let { bindEventData(it) }
            }
        }
    }

    private fun bindEventData(event: CaptureEvent) {
        val dateFormat = SimpleDateFormat("MMMM dd, yyyy 'at' hh:mm:ss a", Locale.getDefault())
        binding.timestampValue.text = dateFormat.format(event.timestamp)

        if (event.latitude != null && event.longitude != null) {
            binding.locationValue.text = "Lat: ${event.latitude}, Lon: ${event.longitude}"
        } else {
            binding.locationValue.text = "Location not available"
        }

        binding.batteryValue.text = "Battery: ${event.batteryLevel}%"
        binding.networkValue.text = "Network: ${event.networkType}"

        // Load image from file path off the main thread
        lifecycleScope.launch {
            val bitmap = loadImageFromFile(event.photoPath)
            binding.eventPhoto.setImageBitmap(bitmap)
        }
    }

    private suspend fun loadImageFromFile(path: String) = withContext(Dispatchers.IO) {
        try {
            val file = File(path)
            if (file.exists()) {
                BitmapFactory.decodeFile(file.absolutePath)
            } else {
                null
            }
        } catch (e: Exception) {
            // Log error
            null
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    companion object {
        const val EXTRA_EVENT_ID = "extra_event_id"
    }
}
