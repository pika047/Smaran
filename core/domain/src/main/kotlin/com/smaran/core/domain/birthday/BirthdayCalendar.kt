package com.smaran.core.domain.birthday

import java.time.MonthDay

/** The phone's own calendar app. */
interface BirthdayCalendar {
    /**
     * Adds a yearly all-day event for [name]'s birthday, starting in [firstYear].
     * Returns its id, or null if there is no permission or no calendar to write to.
     */
    suspend fun addYearly(name: String, monthDay: MonthDay, firstYear: Int): Long?

    suspend fun remove(eventId: Long)
}
