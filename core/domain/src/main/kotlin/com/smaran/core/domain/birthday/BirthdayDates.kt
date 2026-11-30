package com.smaran.core.domain.birthday

import java.time.LocalDate
import java.time.LocalTime
import java.time.MonthDay

/** Birthday notifications arrive at this time on the day. */
val BIRTHDAY_NOTIFY_TIME: LocalTime = LocalTime.of(9, 0)

/**
 * The date this birthday is celebrated in [year]. A 29 February birthday falls on
 * 28 February in years that are not leap years.
 */
fun MonthDay.inYear(year: Int): LocalDate =
    if (isValidYear(year)) atYear(year) else LocalDate.of(year, month, 28)

/** The next time this birthday comes round, counting today. */
fun MonthDay.nextOnOrAfter(today: LocalDate): LocalDate {
    val thisYear = inYear(today.year)
    return if (thisYear.isBefore(today)) inYear(today.year + 1) else thisYear
}

/** True if this birthday is celebrated on [date] (so 29 Feb birthdays count on 28 Feb in other years). */
fun MonthDay.isCelebratedOn(date: LocalDate): Boolean = inYear(date.year) == date
