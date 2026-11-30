package com.smaran.core.domain

import com.smaran.core.domain.occasion.OccasionAlarmScheduler
import com.smaran.core.domain.occasion.OccasionCalendar
import com.smaran.core.domain.occasion.OccasionReader
import com.smaran.core.domain.occasion.OccasionWriter
import com.smaran.core.model.Occasion
import com.smaran.core.model.OccasionKind
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.time.MonthDay

class FakeOccasionRepository : OccasionReader, OccasionWriter {
    private val items = MutableStateFlow<List<Occasion>>(emptyList())
    private var nextId = 1L

    override fun observeAll(): Flow<List<Occasion>> = items

    override fun observeOn(monthDay: MonthDay): Flow<List<Occasion>> =
        items.map { list -> list.filter { it.monthDay == monthDay } }

    override suspend fun getAll(): List<Occasion> = items.value

    override suspend fun get(id: Long): Occasion? = items.value.firstOrNull { it.id == id }

    override suspend fun add(kind: OccasionKind, name: String, monthDay: MonthDay, year: Int?): Long {
        val id = nextId++
        items.value = items.value + Occasion(id, kind, name, monthDay, year, calendarEventId = null)
        return id
    }

    override suspend fun setCalendarEventId(id: Long, eventId: Long?) {
        items.value = items.value.map { if (it.id == id) it.copy(calendarEventId = eventId) else it }
    }

    override suspend fun delete(id: Long) {
        items.value = items.value.filterNot { it.id == id }
    }
}

class FakeOccasionCalendar(var allowed: Boolean = true) : OccasionCalendar {
    val events = mutableMapOf<Long, String>()
    private var nextId = 100L

    override suspend fun addYearly(kind: OccasionKind, name: String, monthDay: MonthDay, firstYear: Int): Long? {
        if (!allowed) return null
        val id = nextId++
        events[id] = name
        return id
    }

    override suspend fun remove(eventId: Long) {
        events.remove(eventId)
    }
}

class FakeOccasionAlarmScheduler : OccasionAlarmScheduler {
    val scheduled = mutableMapOf<Long, Instant>()

    override fun schedule(occasionId: Long, at: Instant) {
        scheduled[occasionId] = at
    }

    override fun cancel(occasionId: Long) {
        scheduled.remove(occasionId)
    }
}
