package com.smaran.core.domain.occasion

import com.smaran.core.model.OccasionKind
import java.time.MonthDay

/** The phone's own calendar app. */
interface OccasionCalendar {
    /**
     * Adds a yearly all-day event for [name]'s [kind], starting in [firstYear].
     * Returns its id, or null if there is no permission or no calendar to write to.
     */
    suspend fun addYearly(kind: OccasionKind, name: String, monthDay: MonthDay, firstYear: Int): Long?

    suspend fun remove(eventId: Long)
}
