package com.smaran.core.data.repository

import com.smaran.core.data.db.OccasionDao
import com.smaran.core.data.db.OccasionEntity
import com.smaran.core.data.db.toModel
import com.smaran.core.domain.occasion.OccasionReader
import com.smaran.core.domain.occasion.OccasionWriter
import com.smaran.core.model.Occasion
import com.smaran.core.model.OccasionKind
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.MonthDay
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class OfflineOccasionRepository @Inject constructor(
    private val dao: OccasionDao,
) : OccasionReader, OccasionWriter {
    override fun observeAll(): Flow<List<Occasion>> =
        dao.observeAll().map { list -> list.map { it.toModel() } }

    override fun observeOn(monthDay: MonthDay): Flow<List<Occasion>> =
        dao.observeOn(monthDay.monthValue, monthDay.dayOfMonth).map { list -> list.map { it.toModel() } }

    override suspend fun getAll(): List<Occasion> = dao.getAll().map { it.toModel() }

    override suspend fun get(id: Long): Occasion? = dao.getById(id)?.toModel()

    override suspend fun add(kind: OccasionKind, name: String, monthDay: MonthDay, year: Int?): Long =
        dao.insert(
            OccasionEntity(
                kind = kind,
                name = name,
                month = monthDay.monthValue,
                day = monthDay.dayOfMonth,
                year = year,
                calendarEventId = null,
            ),
        )

    override suspend fun setCalendarEventId(id: Long, eventId: Long?) = dao.setCalendarEventId(id, eventId)

    override suspend fun delete(id: Long) = dao.delete(id)
}
