package com.smaran.core.data.repository

import com.smaran.core.data.db.BirthdayDao
import com.smaran.core.data.db.BirthdayEntity
import com.smaran.core.data.db.toModel
import com.smaran.core.domain.birthday.BirthdayReader
import com.smaran.core.domain.birthday.BirthdayWriter
import com.smaran.core.model.Birthday
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.MonthDay
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class OfflineBirthdayRepository @Inject constructor(
    private val dao: BirthdayDao,
) : BirthdayReader, BirthdayWriter {
    override fun observeAll(): Flow<List<Birthday>> =
        dao.observeAll().map { list -> list.map { it.toModel() } }

    override fun observeOn(monthDay: MonthDay): Flow<List<Birthday>> =
        dao.observeOn(monthDay.monthValue, monthDay.dayOfMonth).map { list -> list.map { it.toModel() } }

    override suspend fun getAll(): List<Birthday> = dao.getAll().map { it.toModel() }

    override suspend fun get(id: Long): Birthday? = dao.getById(id)?.toModel()

    override suspend fun add(name: String, monthDay: MonthDay, year: Int?): Long =
        dao.insert(
            BirthdayEntity(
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
