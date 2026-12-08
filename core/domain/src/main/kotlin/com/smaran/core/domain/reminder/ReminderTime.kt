package com.smaran.core.domain.reminder

import com.smaran.core.model.Note
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

/** The moment a reminder for [date] at [time] fires in [zone]. */
fun reminderInstant(date: LocalDate, time: LocalTime, zone: ZoneId): Instant =
    LocalDateTime.of(date, time).atZone(zone).toInstant()

fun Note.reminderInstant(zone: ZoneId): Instant? =
    remindAt?.let { reminderInstant(date, it, zone) }

/**
 * When this note's alarm should next go off after [now]: the earlier of its reminder time and
 * its snooze, ignoring any that has passed. Null if done or nothing is ahead.
 */
fun Note.nextAlarmAfter(now: Instant, zone: ZoneId): Instant? {
    if (isDone) return null
    return listOfNotNull(reminderInstant(zone), snoozedUntil)
        .filter { it.isAfter(now) }
        .minOrNull()
}
