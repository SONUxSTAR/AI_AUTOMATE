package com.securesnap.domain

import android.location.Location

interface LocationService {
    /**
     * Gets the last known location of the device.
     * @return A Location object or null if not available or permission is denied.
     */
    suspend fun getLastKnownLocation(): Location?
}
