package com.securesnap.ui.home

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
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

    // This rule swaps the background executor used by the Architecture Components with a different one which executes each task synchronously.
    @get:Rule
    var instantExecutorRule = InstantTaskExecutorRule()

    private lateinit var viewModel: HomeViewModel
    private lateinit var fakeRepository: FakeCaptureEventRepository

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        fakeRepository = FakeCaptureEventRepository()
        viewModel = HomeViewModel(fakeRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `deleteEvent calls repository`() = runTest {
        // Given
        val event = CaptureEvent(1, Date(), "path", null, null, null, null)
        fakeRepository.addEvent(event)
        assertEquals(1, fakeRepository.getAllEvents().value.size)

        // When
        viewModel.deleteEvent(event)

        // Then
        // We need to advance the dispatcher to allow the coroutine in the ViewModel to complete
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(0, fakeRepository.getAllEvents().value.size)
    }
}
