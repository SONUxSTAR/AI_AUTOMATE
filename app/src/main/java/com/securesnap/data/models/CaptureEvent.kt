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

package com.securesnap.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

/**
 * Represents a single intruder capture event.
 * This class is a Room entity that defines the "capture_events" table.
 *
 * @property id The unique identifier for the event.
 * @property timestamp The exact date and time the event was captured.
 * @property photoPath The absolute file path to the captured photo in the app's private storage.
 * @property latitude The geographical latitude of the device at the time of capture. Can be null if permission is denied or location is unavailable.
 * @property longitude The geographical longitude of the device at the time of capture. Can be null.
 * @property batteryLevel The device's battery percentage at the time of capture.
 * @property networkType A string describing the network connection type (e.g., "WIFI", "MOBILE", "NONE").
 */
@Entity(tableName = "capture_events")
data class CaptureEvent(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val timestamp: Date,
    val photoPath: String,
    val latitude: Double?,
    val longitude: Double?,
    val batteryLevel: Int,
    val networkType: String
)
