package com.securesnap.ui

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.securesnap.R
import com.securesnap.SecureSnapApp
import com.securesnap.databinding.ActivityEventDetailBinding
import com.securesnap.ui.events.EventDetailViewModel
import java.text.SimpleDateFormat
import java.util.Locale

class EventDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEventDetailBinding
    private val viewModel: EventDetailViewModel by viewModels {
        ViewModelFactory((application as SecureSnapApp).eventRepository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEventDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val eventId = intent.getLongExtra("EVENT_ID", -1)
        if (eventId == -1L) {
            finish() // Invalid event ID
            return
        }

        viewModel.loadEvent(eventId)
        viewModel.event.observe(this) { event ->
            event?.let {
                val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                binding.timestampTextView.text = "Timestamp: ${dateFormat.format(it.timestamp)}"

                if (it.latitude != null && it.longitude != null) {
                    binding.locationTextView.text = "Location: ${it.latitude}, ${it.longitude}"
                    binding.mapButton.setOnClickListener { _ ->
                        val gmmIntentUri = Uri.parse("geo:${it.latitude},${it.longitude}?q=${it.latitude},${it.longitude}(Intruder Location)")
                        val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
                        mapIntent.setPackage("com.google.android.apps.maps")
                        if (mapIntent.resolveActivity(packageManager) != null) {
                            startActivity(mapIntent)
                        }
                    }
                } else {
                    binding.locationTextView.text = getString(R.string.not_available)
                    binding.mapButton.isEnabled = false
                }

                binding.batteryTextView.text = "Battery: ${it.batteryLevel ?: "N/A"}%"
                binding.networkTextView.text = "Network: ${it.networkStatus ?: "N/A"}"

                // Load photo
                val inputStream = viewModel.getPhotoInputStream(it.photoPath)
                val bitmap = BitmapFactory.decodeStream(inputStream)
                binding.photoImageView.setImageBitmap(bitmap)
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
