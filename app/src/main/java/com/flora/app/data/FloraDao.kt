package com.flora.app.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FloraDao {
    // Plantes
    @Query("SELECT * FROM plants ORDER BY name")
    fun allPlants(): Flow<List<Plant>>
    @Query("SELECT * FROM plants WHERE id = :id")
    suspend fun getPlant(id: Long): Plant?
    @Insert suspend fun insertPlant(p: Plant): Long
    @Delete suspend fun deletePlant(p: Plant)

    // Rappels
    @Query("SELECT * FROM reminders ORDER BY nextTime")
    fun allReminders(): Flow<List<Reminder>>
    @Query("SELECT * FROM reminders WHERE id = :id")
    suspend fun getReminder(id: Long): Reminder?
    @Query("SELECT * FROM reminders WHERE plantId = :plantId")
    suspend fun remindersOfPlant(plantId: Long): List<Reminder>
    @Query("DELETE FROM reminders WHERE plantId = :plantId")
    suspend fun deleteRemindersOfPlant(plantId: Long)
    @Insert suspend fun insertReminder(r: Reminder): Long
    @Update suspend fun updateReminder(r: Reminder)
    @Delete suspend fun deleteReminder(r: Reminder)

    // Croissance
    @Query("SELECT * FROM growth_entries WHERE plantId = :id ORDER BY date")
    fun growthFor(id: Long): Flow<List<GrowthEntry>>
    @Insert suspend fun insertGrowth(g: GrowthEntry)
    @Query("DELETE FROM growth_entries WHERE plantId = :plantId")
    suspend fun deleteGrowthOfPlant(plantId: Long)

    // Journal
    @Query("SELECT * FROM journal ORDER BY date DESC")
    fun allJournal(): Flow<List<JournalEntry>>
    @Insert suspend fun insertJournal(j: JournalEntry)
    @Query("DELETE FROM journal WHERE plantId = :plantId")
    suspend fun deleteJournalOfPlant(plantId: Long)
}
