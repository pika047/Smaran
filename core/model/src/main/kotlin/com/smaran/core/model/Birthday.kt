package com.smaran.core.model

import java.time.MonthDay

/**
 * Someone's birthday. [year] is optional because people often know the day but not the year.
 * [calendarEventId] is set when the birthday was also added to the phone's calendar.
 */
data class Birthday(
    val id: Long,
    val name: String,
    val monthDay: MonthDay,
    val year: Int?,
    val calendarEventId: Long?,
)
