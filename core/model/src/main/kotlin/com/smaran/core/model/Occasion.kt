package com.smaran.core.model

import java.time.MonthDay

/** What kind of yearly day it is. Add a value here (and its words in each screen's strings) to add a kind. */
enum class OccasionKind { Birthday, Anniversary }

/**
 * A day that comes round every year, such as a birthday or a wedding anniversary.
 * [name] is whose day it is, for example "Ravi" or "Ravi and Sita".
 * [year] is optional because people often know the day but not the year.
 * [calendarEventId] is set when it was also added to the phone's calendar.
 */
data class Occasion(
    val id: Long,
    val kind: OccasionKind,
    val name: String,
    val monthDay: MonthDay,
    val year: Int?,
    val calendarEventId: Long?,
)
