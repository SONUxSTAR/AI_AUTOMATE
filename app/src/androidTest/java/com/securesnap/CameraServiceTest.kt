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

package com.securesnap

import android.Manifest
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.rule.GrantPermissionRule
import com.securesnap.domain.CameraService
import com.securesnap.services.CameraServiceImpl
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/**
 * Instrumentation test for the [CameraServiceImpl].
 * This test runs on a device or emulator to verify actual camera hardware interaction.
 */
@RunWith(AndroidJUnit4::class)
class CameraServiceTest {

    // Rule to grant camera permission before the test runs
    @get:Rule
    val permissionRule: GrantPermissionRule = GrantPermissionRule.grant(Manifest.permission.CAMERA)

    private lateinit var cameraService: CameraService
    private lateinit var context: Context
    private var createdFile: File? = null

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        cameraService = CameraServiceImpl(context)
    }

    @After
    fun tearDown() {
        // Clean up the created photo file after the test
        createdFile?.let {
            if (it.exists()) {
                it.delete()
            }
        }
    }

    @Test
    fun takePhoto_withFrontCamera_createsFile() = runBlocking {
        // When
        // We use runBlocking here because this is a test, and we need to wait for the suspend function to complete.
        createdFile = cameraService.takePhoto(CameraService.CameraSelector.FRONT)

        // Then
        assertNotNull("The created file should not be null", createdFile)
        assertTrue("The created file must exist", createdFile!!.exists())
        assertTrue("The created file should not be empty", createdFile!!.length() > 0)
    }
}
