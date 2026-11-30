package com.smaran.core.domain.birthday

import com.smaran.core.model.Birthday
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.MonthDay
import java.time.temporal.ChronoUnit
import javax.inject.Inject

/** A birthday with when it next comes round. */
data class UpcomingBirthday(val birthday: Birthday, val nextDate: LocalDate, val daysAway: Long)

/** Saves a birthday, adds it to the phone calendar if allowed, and sets its yearly notification. */
class AddBirthdayUseCase @Inject constructor(
    private val writer: BirthdayWriter,
    private val calendar: BirthdayCalendar,
    private val scheduleNext: ScheduleNextBirthdayUseCase,
    private val clock: Clock,
) {
    suspend operator fun invoke(name: String, monthDay: MonthDay, year: Int?): Result {
        val cleaned = name.trim()
        if (cleaned.isEmpty()) return Result.EmptyName
        if (cleaned.length > MAX_NAME_LENGTH) return Result.NameTooLong(MAX_NAME_LENGTH)
        val today = LocalDate.now(clock)
        if (year != null && monthDay.inYear(year).isAfter(today)) return Result.InFuture

        val id = writer.add(cleaned, monthDay, year)
        val eventId = calendar.addYearly(name = cleaned, monthDay = monthDay, firstYear = today.year)
        if (eventId != null) writer.setCalendarEventId(id, eventId)
        scheduleNext(id)
        return Result.Added(id, addedToCalendar = eventId != null)
    }

    sealed interface Result {
        data class Added(val id: Long, val addedToCalendar: Boolean) : Result
        data object EmptyName : Result
        data class NameTooLong(val maxLength: Int) : Result
        data object InFuture : Result
    }

    companion object {
        const val MAX_NAME_LENGTH = 100
    }
}

/** Removes a birthday everywhere: the app, the phone calendar and its notification. */
class DeleteBirthdayUseCase @Inject constructor(
    private val reader: BirthdayReader,
    private val writer: BirthdayWriter,
    private val calendar: BirthdayCalendar,
    private val scheduler: BirthdayAlarmScheduler,
) {
    suspend operator fun invoke(id: Long) {
        val birthday = reader.get(id) ?: return
        scheduler.cancel(id)
        birthday.calendarEventId?.let { calendar.remove(it) }
        writer.delete(id)
    }
}

/** Sets the notification for the next time this birthday comes round, at [BIRTHDAY_NOTIFY_TIME]. */
class ScheduleNextBirthdayUseCase @Inject constructor(
    private val reader: BirthdayReader,
    private val scheduler: BirthdayAlarmScheduler,
    private val clock: Clock,
) {
    suspend operator fun invoke(id: Long) {
        val birthday = reader.get(id) ?: return
        scheduler.schedule(id, nextNotifyInstant(birthday.monthDay))
    }

    /** Sets every birthday's notification again, e.g. after the phone restarts. */
    suspend fun all(): Int {
        val birthdays = reader.getAll()
        birthdays.forEach { scheduler.schedule(it.id, nextNotifyInstant(it.monthDay)) }
        return birthdays.size
    }

    private fun nextNotifyInstant(monthDay: MonthDay): Instant {
        val now = LocalDateTime.now(clock)
        var date = monthDay.nextOnOrAfter(now.toLocalDate())
        if (!LocalDateTime.of(date, BIRTHDAY_NOTIFY_TIME).isAfter(now)) {
            date = monthDay.nextOnOrAfter(date.plusDays(1))
        }
        return LocalDateTime.of(date, BIRTHDAY_NOTIFY_TIME).atZone(clock.zone).toInstant()
    }
}

/** All birthdays, soonest first. */
class ObserveUpcomingBirthdaysUseCase @Inject constructor(
    private val reader: BirthdayReader,
    private val clock: Clock,
) {
    operator fun invoke(): Flow<List<UpcomingBirthday>> = reader.observeAll().map { list ->
        val today = LocalDate.now(clock)
        list.map { birthday ->
            val next = birthday.monthDay.nextOnOrAfter(today)
            UpcomingBirthday(birthday, next, ChronoUnit.DAYS.between(today, next))
        }.sortedWith(compareBy({ it.daysAway }, { it.birthday.name.lowercase() }))
    }
}

/** Birthdays celebrated today, including 29 February birthdays on 28 February in other years. */
class ObserveTodaysBirthdaysUseCase @Inject constructor(
    private val reader: BirthdayReader,
    private val clock: Clock,
) {
    operator fun invoke(): Flow<List<Birthday>> = reader.observeAll().map { list ->
        val today = LocalDate.now(clock)
        list.filter { it.monthDay.isCelebratedOn(today) }
    }
}
