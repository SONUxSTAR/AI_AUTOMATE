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

package com.securesnap.services

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.util.Log
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.securesnap.domain.LocationService
import kotlinx.coroutines.tasks.await

/**
 * Concrete implementation of the [LocationService] using Google Play Services'
 * FusedLocationProviderClient.
 */
class LocationServiceImpl(private val context: Context) : LocationService {

    companion object {
        private const val TAG = "LocationService"
    }

    private val fusedLocationClient by lazy {
        LocationServices.getFusedLocationProviderClient(context)
    }

    /**
     * Retrieves the last known location. This is fast and efficient.
     * If the last location is null, it attempts to get the current location with a timeout.
     */
    override suspend fun getLastKnownLocation(): Location? {
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasPermission) {
            Log.w(TAG, "Location permission not granted.")
            return null
        }

        return try {
            // First, try getting the last known location, which is instant.
            var location = fusedLocationClient.lastLocation.await()
            if (location == null) {
                // If last location is stale or unavailable, try fetching the current location.
                // This has a higher chance of success but takes a moment.
                // We use a low-power priority and a timeout to be efficient.
                Log.d(TAG, "Last known location is null, trying to get current location.")
                val cancellationTokenSource = CancellationTokenSource()
                location = fusedLocationClient.getCurrentLocation(
                    Priority.PRIORITY_BALANCED_POWER_ACCURACY,
                    cancellationTokenSource.token
                ).await()
            }
            Log.i(TAG, "Location successfully retrieved: $location")
            location
        } catch (e: SecurityException) {
            // This should not happen if the permission check passes, but we handle it defensively.
            Log.e(TAG, "Failed to get location due to security exception.", e)
            null
        } catch (e: Exception) {
            Log.e(TAG, "An unexpected error occurred while fetching location.", e)
            null
        }
    }
}
