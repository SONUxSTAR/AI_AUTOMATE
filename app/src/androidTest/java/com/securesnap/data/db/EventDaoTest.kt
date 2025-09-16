package com.securesnap.data.db

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.securesnap.data.models.CaptureEvent
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException
import java.util.Date

@RunWith(AndroidJUnit4::class)
class EventDaoTest {

    private lateinit var eventDao: CaptureEventDao
    private lateinit var db: AppDatabase

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        eventDao = db.captureEventDao()
    }

    @After
    @Throws(IOException::class)
    fun closeDb() {
        db.close()
    }

    @Test
    @Throws(Exception::class)
    fun insertAndGetEvent() = runBlocking {
        // Given
        val event = CaptureEvent(id = 1, timestamp = Date(), photoPath = "test.jpg", null, null, 80, "WIFI")

        // When
        eventDao.insertEvent(event)
        val allEvents = eventDao.getAllEvents().first()

        // Then
        assertEquals(allEvents[0], event)
    }

    @Test
    @Throws(Exception::class)
    fun clearAllEvents() = runBlocking {
        // Given
        val event1 = CaptureEvent(id = 1, timestamp = Date(), photoPath = "test1.jpg", null, null, 80, "WIFI")
        val event2 = CaptureEvent(id = 2, timestamp = Date(), photoPath = "test2.jpg", null, null, 80, "WIFI")
        eventDao.insertEvent(event1)
        eventDao.insertEvent(event2)

        // When
        eventDao.clearAllEvents()
        val allEvents = eventDao.getAllEvents().first()

        // Then
        assertTrue(allEvents.isEmpty())
    }
}
