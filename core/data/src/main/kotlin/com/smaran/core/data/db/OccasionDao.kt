package com.smaran.core.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface OccasionDao {
    @Query("SELECT * FROM occasions ORDER BY month ASC, day ASC, name COLLATE NOCASE ASC")
    fun observeAll(): Flow<List<OccasionEntity>>

    @Query("SELECT * FROM occasions WHERE month = :month AND day = :day ORDER BY name COLLATE NOCASE ASC")
    fun observeOn(month: Int, day: Int): Flow<List<OccasionEntity>>

    @Query("SELECT * FROM occasions")
    suspend fun getAll(): List<OccasionEntity>

    @Query("SELECT * FROM occasions WHERE id = :id")
    suspend fun getById(id: Long): OccasionEntity?

    @Insert
    suspend fun insertAll(occasions: List<OccasionEntity>)

    @Query("DELETE FROM occasions")
    suspend fun deleteAll()

    @Insert
    suspend fun insert(occasion: OccasionEntity): Long

    @Query("UPDATE occasions SET calendarEventId = :eventId WHERE id = :id")
    suspend fun setCalendarEventId(id: Long, eventId: Long?)

    @Query("DELETE FROM occasions WHERE id = :id")
    suspend fun delete(id: Long)
}
