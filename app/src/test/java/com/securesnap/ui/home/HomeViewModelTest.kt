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

package com.securesnap.ui.home

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import app.cash.turbine.test
import com.securesnap.FakeCaptureEventRepository
import com.securesnap.data.models.CaptureEvent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.util.Date

@ExperimentalCoroutinesApi
class HomeViewModelTest {

    // This rule swaps the background executor used by the Architecture Components with a
    // different one which executes each task synchronously.
    @get:Rule
    var instantTaskExecutorRule = InstantTaskExecutorRule()

    // Test dispatcher for coroutines
    private val testDispatcher = StandardTestDispatcher()

    private lateinit var viewModel: HomeViewModel
    private lateinit var repository: FakeCaptureEventRepository

    @Before
    fun setup() {
        // Sets the main dispatcher to our test dispatcher
        Dispatchers.setMain(testDispatcher)
        repository = FakeCaptureEventRepository()
        viewModel = HomeViewModel(repository)
    }

    @After
    fun tearDown() {
        // Resets the main dispatcher to the original one
        Dispatchers.resetMain()
    }

    @Test
    fun `events StateFlow emits events from repository`() = runTest {
        // Given
        val event1 = CaptureEvent(1, Date(), "/path/1", 1.0, 1.0, 100, "WIFI")
        val event2 = CaptureEvent(2, Date(), "/path/2", 2.0, 2.0, 90, "MOBILE")
        val testEvents = listOf(event1, event2)

        // When
        repository.insertEvent(event1)
        repository.insertEvent(event2)

        // Then
        viewModel.events.test {
            // The initial value is an empty list, then the repository emits the full list.
            assertEquals(emptyList<CaptureEvent>(), awaitItem())
            assertEquals(testEvents, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `events StateFlow is initially empty`() = runTest {
        // Then
        viewModel.events.test {
            assertEquals(emptyList<CaptureEvent>(), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }
}
