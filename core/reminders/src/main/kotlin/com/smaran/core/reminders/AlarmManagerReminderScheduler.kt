package com.smaran.core.reminders

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.os.Build
import androidx.core.content.getSystemService
import com.smaran.core.domain.reminder.ReminderScheduler
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class AlarmManagerReminderScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val notifier: ReminderNotifier,
) : ReminderScheduler {

    private val alarmManager: AlarmManager = requireNotNull(context.getSystemService())

    override fun schedule(noteId: Long, at: Instant) {
        alarmManager.setReminderAlarm(at, ReminderIntents.alarm(context, noteId))
    }

    override fun cancel(noteId: Long) {
        alarmManager.cancel(ReminderIntents.alarm(context, noteId))
        notifier.dismiss(noteId)
    }
}

internal fun canScheduleExact(alarmManager: AlarmManager): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()

private const val INEXACT_WINDOW_MS = 10 * 60 * 1000L

/** Fires [operation] at [at], exactly if allowed, otherwise within a 10-minute window. */
internal fun AlarmManager.setReminderAlarm(at: Instant, operation: PendingIntent) {
    val triggerAt = at.toEpochMilli()
    if (canScheduleExact(this)) {
        try {
            setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, operation)
            return
        } catch (e: SecurityException) {
            // Permission was withdrawn between the check and the call; fall through.
        }
    }
    setWindow(AlarmManager.RTC_WAKEUP, triggerAt, INEXACT_WINDOW_MS, operation)
}
