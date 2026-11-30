package com.smaran.core.domain

import com.smaran.core.domain.birthday.BirthdayAlarmScheduler
import com.smaran.core.domain.birthday.BirthdayCalendar
import com.smaran.core.domain.birthday.BirthdayReader
import com.smaran.core.domain.birthday.BirthdayWriter
import com.smaran.core.model.Birthday
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.time.MonthDay

class FakeBirthdayRepository : BirthdayReader, BirthdayWriter {
    private val items = MutableStateFlow<List<Birthday>>(emptyList())
    private var nextId = 1L

    override fun observeAll(): Flow<List<Birthday>> = items

    override fun observeOn(monthDay: MonthDay): Flow<List<Birthday>> =
        items.map { list -> list.filter { it.monthDay == monthDay } }

    override suspend fun getAll(): List<Birthday> = items.value

    override suspend fun get(id: Long): Birthday? = items.value.firstOrNull { it.id == id }

    override suspend fun add(name: String, monthDay: MonthDay, year: Int?): Long {
        val id = nextId++
        items.value = items.value + Birthday(id, name, monthDay, year, calendarEventId = null)
        return id
    }

    override suspend fun setCalendarEventId(id: Long, eventId: Long?) {
        items.value = items.value.map { if (it.id == id) it.copy(calendarEventId = eventId) else it }
    }

    override suspend fun delete(id: Long) {
        items.value = items.value.filterNot { it.id == id }
    }
}

class FakeBirthdayCalendar(var allowed: Boolean = true) : BirthdayCalendar {
    val events = mutableMapOf<Long, String>()
    private var nextId = 100L

    override suspend fun addYearly(name: String, monthDay: MonthDay, firstYear: Int): Long? {
        if (!allowed) return null
        val id = nextId++
        events[id] = name
        return id
    }

    override suspend fun remove(eventId: Long) {
        events.remove(eventId)
    }
}

class FakeBirthdayAlarmScheduler : BirthdayAlarmScheduler {
    val scheduled = mutableMapOf<Long, Instant>()

    override fun schedule(birthdayId: Long, at: Instant) {
        scheduled[birthdayId] = at
    }

    override fun cancel(birthdayId: Long) {
        scheduled.remove(birthdayId)
    }
}
