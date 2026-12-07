package com.flora.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Plant::class, Reminder::class, GrowthEntry::class, JournalEntry::class],
    version = 1,
    exportSchema = false
)
abstract class FloraDatabase : RoomDatabase() {
    abstract fun dao(): FloraDao

    companion object {
        @Volatile private var INSTANCE: FloraDatabase? = null
        fun get(context: Context): FloraDatabase =
            INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(context.applicationContext, FloraDatabase::class.java, "flora.db")
                    .build().also { INSTANCE = it }
            }
    }
}
