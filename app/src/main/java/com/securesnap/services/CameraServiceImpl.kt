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

import android.annotation.SuppressLint
import android.content.Context
import android.util.Log
import androidx.camera.core.CameraSelector as CameraXSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import com.securesnap.domain.CameraService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.UUID
import java.util.concurrent.Executor
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * A concrete implementation of the [CameraService] using CameraX.
 * This service is designed for one-shot photo captures from a background context (e.g., a Worker).
 */
class CameraServiceImpl(private val context: Context) : CameraService {

    companion object {
        private const val TAG = "CameraService"
        private const val FILENAME_FORMAT = "yyyy-MM-dd-HH-mm-ss-SSS"
    }

    /**
     * A custom, minimal LifecycleOwner to which CameraX can bind.
     * This is necessary because this service operates in a background context
     * without a natural UI lifecycle (like an Activity or Fragment).
     */
    private class OneShotLifecycleOwner : LifecycleOwner {
        private val lifecycleRegistry = LifecycleRegistry(this)

        init {
            // Start the lifecycle
            lifecycleRegistry.currentState = Lifecycle.State.CREATED
            lifecycleRegistry.currentState = Lifecycle.State.STARTED
        }

        fun destroy() {
            lifecycleRegistry.currentState = Lifecycle.State.DESTROYED
        }

        override val lifecycle: Lifecycle
            get() = lifecycleRegistry
    }

    @SuppressLint("UnsafeOptInUsageError")
    override suspend fun takePhoto(cameraSelector: CameraService.CameraSelector): File? = withContext(Dispatchers.Main) {
        val cameraProvider = ProcessCameraProvider.getInstance(context).get()
        val imageCapture = ImageCapture.Builder().build()
        val lifecycleOwner = OneShotLifecycleOwner()
        val executor = ContextCompat.getMainExecutor(context)

        val selector = when (cameraSelector) {
            CameraService.CameraSelector.FRONT -> CameraXSelector.DEFAULT_FRONT_CAMERA
            CameraService.CameraSelector.BACK -> CameraXSelector.DEFAULT_BACK_CAMERA
        }

        try {
            cameraProvider.bindToLifecycle(lifecycleOwner, selector, imageCapture)
            Log.d(TAG, "Camera bound to lifecycle.")
            captureImage(imageCapture, executor)
        } finally {
            Log.d(TAG, "Unbinding camera and destroying lifecycle.")
            cameraProvider.unbindAll()
            lifecycleOwner.destroy()
        }
    }

    private suspend fun captureImage(imageCapture: ImageCapture, executor: Executor): File {
        return suspendCancellableCoroutine { continuation ->
            val photoFile = createPhotoFile()
            val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

            imageCapture.takePicture(
                outputOptions,
                executor,
                object : ImageCapture.OnImageSavedCallback {
                    override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                        Log.i(TAG, "Photo capture succeeded: ${output.savedUri}")
                        continuation.resume(photoFile)
                    }

                    override fun onError(exc: ImageCaptureException) {
                        Log.e(TAG, "Photo capture failed: ${exc.message}", exc)
                        continuation.resumeWithException(exc)
                    }
                }
            )

            continuation.invokeOnCancellation {
                // Clean up if the coroutine is cancelled
                photoFile.delete()
            }
        }
    }

    private fun createPhotoFile(): File {
        val outputDirectory = getOutputDirectory()
        val fileName = SimpleDateFormat(FILENAME_FORMAT, Locale.US).format(System.currentTimeMillis()) + ".jpg"
        return File(outputDirectory, fileName)
    }

    private fun getOutputDirectory(): File {
        val mediaDir = context.filesDir.let {
            File(it, "images").apply { mkdirs() }
        }
        return if (mediaDir.exists()) mediaDir else context.filesDir
    }
}
