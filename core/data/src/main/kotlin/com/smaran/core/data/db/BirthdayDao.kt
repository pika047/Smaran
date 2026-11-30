package com.smaran.core.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BirthdayDao {
    @Query("SELECT * FROM birthdays ORDER BY month ASC, day ASC, name COLLATE NOCASE ASC")
    fun observeAll(): Flow<List<BirthdayEntity>>

    @Query("SELECT * FROM birthdays WHERE month = :month AND day = :day ORDER BY name COLLATE NOCASE ASC")
    fun observeOn(month: Int, day: Int): Flow<List<BirthdayEntity>>

    @Query("SELECT * FROM birthdays")
    suspend fun getAll(): List<BirthdayEntity>

    @Query("SELECT * FROM birthdays WHERE id = :id")
    suspend fun getById(id: Long): BirthdayEntity?

    @Insert
    suspend fun insert(birthday: BirthdayEntity): Long

    @Query("UPDATE birthdays SET calendarEventId = :eventId WHERE id = :id")
    suspend fun setCalendarEventId(id: Long, eventId: Long?)

    @Query("DELETE FROM birthdays WHERE id = :id")
    suspend fun delete(id: Long)
}
