package com.securesnap.domain

import android.net.Uri
import java.io.OutputStream

interface CameraService {
    /**
     * Captures a photo using the specified camera and saves it to the given output stream.
     * @param cameraFacing The desired camera (front or back).
     * @param outputStream The stream to write the captured image data to.
     * @return A boolean indicating success or failure.
     */
    suspend fun takePhoto(cameraFacing: CameraFacing, outputStream: OutputStream): Boolean
}

enum class CameraFacing {
    FRONT,
    BACK
}
