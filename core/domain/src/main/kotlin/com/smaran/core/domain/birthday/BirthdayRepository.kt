package com.smaran.core.domain.birthday

import com.smaran.core.model.Birthday
import kotlinx.coroutines.flow.Flow
import java.time.MonthDay

interface BirthdayReader {
    fun observeAll(): Flow<List<Birthday>>

    fun observeOn(monthDay: MonthDay): Flow<List<Birthday>>

    suspend fun getAll(): List<Birthday>

    suspend fun get(id: Long): Birthday?
}

interface BirthdayWriter {
    /** Saves a new birthday and returns its id. */
    suspend fun add(name: String, monthDay: MonthDay, year: Int?): Long

    suspend fun setCalendarEventId(id: Long, eventId: Long?)

    suspend fun delete(id: Long)
}
