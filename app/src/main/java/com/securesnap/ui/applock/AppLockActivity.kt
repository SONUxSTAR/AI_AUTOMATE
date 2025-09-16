package com.securesnap.ui.applock

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.securesnap.databinding.ActivityAppLockBinding
import com.securesnap.workers.CaptureWorker

class AppLockActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAppLockBinding
    private var failedAttempts = 0
    private val correctPin = "1234" // Hardcoded for this example

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAppLockBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.unlockButton.setOnClickListener {
            val enteredPin = binding.pinEditText.text.toString()
            if (enteredPin == correctPin) {
                // Correct PIN, just close the lock screen
                finish()
            } else {
                handleFailedAttempt()
            }
        }
    }

    private fun handleFailedAttempt() {
        failedAttempts++
        Toast.makeText(this, "Wrong PIN. Attempt $failedAttempts.", Toast.LENGTH_SHORT).show()
        binding.pinEditText.text = null

        // Trigger capture worker after 1 failed attempt
        if (failedAttempts >= 1) {
            val captureWorkRequest = OneTimeWorkRequestBuilder<CaptureWorker>().build()
            WorkManager.getInstance(this).enqueue(captureWorkRequest)

            // Close the lock screen after capture is triggered to not block the user
            Toast.makeText(this, "Intruder detected. Event logged.", Toast.LENGTH_LONG).show()
            finish()
        }
    }
}
