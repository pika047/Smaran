package com.smaran.core.calendar

import android.Manifest
import android.annotation.SuppressLint
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.provider.CalendarContract.Calendars
import android.provider.CalendarContract.Events
import androidx.core.content.ContextCompat
import com.smaran.core.domain.occasion.OccasionCalendar
import com.smaran.core.domain.occasion.inYear
import com.smaran.core.model.OccasionKind
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.MonthDay
import java.time.ZoneOffset
import javax.inject.Inject

/**
 * Adds occasions to the phone's own calendar as yearly all-day events.
 * Only touches events this app created (by the ids it saved).
 */
internal class AndroidOccasionCalendar @Inject constructor(
    @ApplicationContext private val context: Context,
) : OccasionCalendar {

    @SuppressLint("MissingPermission") // Checked by hasPermission() first.
    override suspend fun addYearly(kind: OccasionKind, name: String, monthDay: MonthDay, firstYear: Int): Long? =
        withContext(Dispatchers.IO) {
            if (!hasPermission()) return@withContext null
            try {
                val calendarId = findWritableCalendar() ?: return@withContext null
                // All-day events must start at midnight UTC and use the UTC time zone.
                val start = monthDay.inYear(firstYear).atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()
                val values = ContentValues().apply {
                    put(Events.CALENDAR_ID, calendarId)
                    put(Events.TITLE, context.getString(titleFor(kind), name))
                    put(Events.DTSTART, start)
                    put(Events.DURATION, "P1D")
                    put(Events.ALL_DAY, 1)
                    put(Events.EVENT_TIMEZONE, "UTC")
                    put(Events.RRULE, yearlyRule(monthDay))
                    put(Events.AVAILABILITY, Events.AVAILABILITY_FREE)
                }
                context.contentResolver.insert(Events.CONTENT_URI, values)?.let(ContentUris::parseId)
            } catch (e: SecurityException) {
                null
            } catch (e: IllegalArgumentException) {
                null
            }
        }

    @SuppressLint("MissingPermission") // Checked by hasPermission() first.
    override suspend fun remove(eventId: Long) {
        withContext(Dispatchers.IO) {
            if (!hasPermission()) return@withContext
            try {
                context.contentResolver.delete(ContentUris.withAppendedId(Events.CONTENT_URI, eventId), null, null)
            } catch (e: SecurityException) {
                // Permission withdrawn; the event stays in the calendar, which is harmless.
            } catch (e: IllegalArgumentException) {
                // The event was already removed in the calendar app.
            }
        }
    }

    /** The phone's main calendar if it can be written to, otherwise any visible one that can. */
    @SuppressLint("MissingPermission") // Only called after hasPermission().
    private fun findWritableCalendar(): Long? {
        val projection = arrayOf(Calendars._ID)
        val selection = "${Calendars.VISIBLE} = 1 AND ${Calendars.CALENDAR_ACCESS_LEVEL} >= ?"
        val args = arrayOf(Calendars.CAL_ACCESS_CONTRIBUTOR.toString())
        val order = "${Calendars.IS_PRIMARY} DESC, ${Calendars._ID} ASC"
        context.contentResolver.query(Calendars.CONTENT_URI, projection, selection, args, order)?.use { cursor ->
            if (cursor.moveToFirst()) return cursor.getLong(0)
        }
        return null
    }

    private fun hasPermission(): Boolean =
        listOf(Manifest.permission.READ_CALENDAR, Manifest.permission.WRITE_CALENDAR).all {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }

    private companion object {
        fun titleFor(kind: OccasionKind): Int = when (kind) {
            OccasionKind.Birthday -> R.string.calendar_birthday_title
            OccasionKind.Anniversary -> R.string.calendar_anniversary_title
        }

        /** 29 February becomes the last day of February, so it still shows up in other years. */
        fun yearlyRule(monthDay: MonthDay): String =
            if (monthDay == MonthDay.of(2, 29)) "FREQ=YEARLY;BYMONTH=2;BYMONTHDAY=-1" else "FREQ=YEARLY"
    }
}
