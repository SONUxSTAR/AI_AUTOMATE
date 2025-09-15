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

package com.securesnap.domain

import java.io.File

/**
 * Interface for a service that handles camera operations.
 * This contract allows for the implementation details (e.g., CameraX)
 * to be abstracted away from the caller.
 */
interface CameraService {

    /**
     * Asynchronously captures a photo using the specified camera.
     *
     * @param cameraSelector A selector indicating which camera to use (e.g., front or back).
     * @return A [File] object pointing to the saved image, or null if the capture failed.
     */
    suspend fun takePhoto(cameraSelector: CameraSelector): File?

    /**
     * Enum to specify which camera to use.
     */
    enum class CameraSelector {
        FRONT,
        BACK
    }
}
