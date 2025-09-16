package com.securesnap.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "capture_events")
data class CaptureEvent(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val timestamp: Date,
    val photoPath: String, // Encrypted file path
    val latitude: Double?,
    val longitude: Double?,
    val batteryLevel: Int?,
    val networkStatus: String?
)
