package com.smaran.core.domain.usecase

import com.smaran.core.domain.reminder.ReminderScheduler
import com.smaran.core.domain.reminder.nextAlarmAfter
import com.smaran.core.domain.repository.NoteReader
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import javax.inject.Inject

/**
 * Re-creates every future reminder, including snoozes. Android forgets alarms on restart
 * and on Force stop, and times must be recalculated when the time zone changes.
 */
class RescheduleRemindersUseCase @Inject constructor(
    private val reader: NoteReader,
    private val scheduler: ReminderScheduler,
    private val clock: Clock,
) {
    /** Returns how many reminders were scheduled. */
    suspend operator fun invoke(): Int {
        val now = Instant.now(clock)
        var count = 0
        // From yesterday, so a late-evening reminder snoozed past midnight is not missed.
        reader.getOpenRemindersFrom(LocalDate.now(clock).minusDays(1)).forEach { note ->
            val fireAt = note.nextAlarmAfter(now, clock.zone) ?: return@forEach
            scheduler.schedule(note.id, fireAt)
            count++
        }
        return count
    }
}
