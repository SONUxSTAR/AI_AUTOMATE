package com.securesnap.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.securesnap.R

/**
 * The main activity of the application.
 *
 * This activity serves as the main entry point and will host the primary UI
 * of the application.
 */
class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
    }
}
