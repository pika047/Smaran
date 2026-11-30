package com.smaran.core.domain.occasion

import com.smaran.core.model.Occasion
import com.smaran.core.model.OccasionKind
import kotlinx.coroutines.flow.Flow
import java.time.MonthDay

interface OccasionReader {
    fun observeAll(): Flow<List<Occasion>>

    fun observeOn(monthDay: MonthDay): Flow<List<Occasion>>

    suspend fun getAll(): List<Occasion>

    suspend fun get(id: Long): Occasion?
}

interface OccasionWriter {
    /** Saves a new occasion and returns its id. */
    suspend fun add(kind: OccasionKind, name: String, monthDay: MonthDay, year: Int?): Long

    suspend fun setCalendarEventId(id: Long, eventId: Long?)

    suspend fun delete(id: Long)
}
