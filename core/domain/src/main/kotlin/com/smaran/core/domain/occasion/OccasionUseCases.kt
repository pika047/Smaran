package com.smaran.core.domain.occasion

import com.smaran.core.model.Occasion
import com.smaran.core.model.OccasionKind
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.MonthDay
import java.time.temporal.ChronoUnit
import javax.inject.Inject

/** An occasion with when it next comes round. */
data class UpcomingOccasion(val occasion: Occasion, val nextDate: LocalDate, val daysAway: Long)

/** Saves an occasion, adds it to the phone calendar if allowed, and sets its yearly notification. */
class AddOccasionUseCase @Inject constructor(
    private val writer: OccasionWriter,
    private val calendar: OccasionCalendar,
    private val scheduleNext: ScheduleNextOccasionUseCase,
    private val clock: Clock,
) {
    suspend operator fun invoke(kind: OccasionKind, name: String, monthDay: MonthDay, year: Int?): Result {
        val cleaned = name.trim()
        if (cleaned.isEmpty()) return Result.EmptyName
        if (cleaned.length > MAX_NAME_LENGTH) return Result.NameTooLong(MAX_NAME_LENGTH)
        val today = LocalDate.now(clock)
        if (year != null && monthDay.inYear(year).isAfter(today)) return Result.InFuture

        val id = writer.add(kind, cleaned, monthDay, year)
        val eventId = calendar.addYearly(kind = kind, name = cleaned, monthDay = monthDay, firstYear = today.year)
        if (eventId != null) writer.setCalendarEventId(id, eventId)
        scheduleNext(id, notifyTodayIfLate = true)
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

/** Removes an occasion everywhere: the app, the phone calendar and its notification. */
class DeleteOccasionUseCase @Inject constructor(
    private val reader: OccasionReader,
    private val writer: OccasionWriter,
    private val calendar: OccasionCalendar,
    private val scheduler: OccasionAlarmScheduler,
) {
    suspend operator fun invoke(id: Long) {
        val occasion = reader.get(id) ?: return
        scheduler.cancel(id)
        occasion.calendarEventId?.let { calendar.remove(it) }
        writer.delete(id)
    }
}

/** Sets the notification for the next time this occasion comes round, at [OCCASION_NOTIFY_TIME]. */
class ScheduleNextOccasionUseCase @Inject constructor(
    private val reader: OccasionReader,
    private val scheduler: OccasionAlarmScheduler,
    private val clock: Clock,
) {
    /**
     * With [notifyTodayIfLate], a day that is today but past [OCCASION_NOTIFY_TIME] is notified
     * straight away instead of next year. Used only when it is first added, so a restart later
     * that day does not notify twice.
     */
    suspend operator fun invoke(id: Long, notifyTodayIfLate: Boolean = false) {
        val occasion = reader.get(id) ?: return
        val now = clock.instant()
        val isTodayAndLate = notifyTodayIfLate &&
            occasion.monthDay.isCelebratedOn(LocalDate.now(clock)) &&
            !LocalDateTime.now(clock).toLocalTime().isBefore(OCCASION_NOTIFY_TIME)
        scheduler.schedule(id, if (isTodayAndLate) now else nextNotifyInstant(occasion.monthDay))
    }

    /** Sets every occasion's notification again, e.g. after the phone restarts. */
    suspend fun all(): Int {
        val occasions = reader.getAll()
        occasions.forEach { scheduler.schedule(it.id, nextNotifyInstant(it.monthDay)) }
        return occasions.size
    }

    private fun nextNotifyInstant(monthDay: MonthDay): Instant {
        val now = LocalDateTime.now(clock)
        var date = monthDay.nextOnOrAfter(now.toLocalDate())
        if (!LocalDateTime.of(date, OCCASION_NOTIFY_TIME).isAfter(now)) {
            date = monthDay.nextOnOrAfter(date.plusDays(1))
        }
        return LocalDateTime.of(date, OCCASION_NOTIFY_TIME).atZone(clock.zone).toInstant()
    }
}

/** All occasions, soonest first. */
class ObserveUpcomingOccasionsUseCase @Inject constructor(
    private val reader: OccasionReader,
    private val clock: Clock,
) {
    operator fun invoke(): Flow<List<UpcomingOccasion>> = reader.observeAll().map { list ->
        val today = LocalDate.now(clock)
        list.map { occasion ->
            val next = occasion.monthDay.nextOnOrAfter(today)
            UpcomingOccasion(occasion, next, ChronoUnit.DAYS.between(today, next))
        }.sortedWith(compareBy({ it.daysAway }, { it.occasion.name.lowercase() }))
    }
}

/** Occasions celebrated today, including 29 February occasions on 28 February in other years. */
class ObserveTodaysOccasionsUseCase @Inject constructor(
    private val reader: OccasionReader,
    private val clock: Clock,
) {
    operator fun invoke(): Flow<List<Occasion>> = reader.observeAll().map { list ->
        val today = LocalDate.now(clock)
        list.filter { it.monthDay.isCelebratedOn(today) }
    }
}
