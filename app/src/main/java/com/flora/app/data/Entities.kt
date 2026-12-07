package com.flora.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "plants")
data class Plant(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String,
    val plantingDate: Long,
    val notes: String = "",
    val photoUri: String? = null
)

@Entity(tableName = "reminders")
data class Reminder(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val plantId: Long,
    val plantName: String,
    val type: String,
    val frequencyDays: Int,      // 0 = une seule fois
    val nextTime: Long,
    val active: Boolean = true,
    val done: Boolean = false
)

@Entity(tableName = "growth_entries")
data class GrowthEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val plantId: Long,
    val date: Long,
    val heightCm: Float,
    val photoUri: String? = null,
    val observation: String = ""
)

@Entity(tableName = "journal")
data class JournalEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val plantId: Long,
    val plantName: String,
    val date: Long,
    val activity: String,
    val details: String = ""
)
