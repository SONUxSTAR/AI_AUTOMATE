package com.securesnap.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.securesnap.data.models.CaptureEvent

@Database(entities = [CaptureEvent::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun captureEventDao(): CaptureEventDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "securesnap_database"
                )
                .fallbackToDestructiveMigration() // Not ideal for production, but fine for this project
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
