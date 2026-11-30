package com.smaran.core.reminders

import android.app.AlarmManager
import android.content.Context
import androidx.core.content.getSystemService
import com.smaran.core.domain.birthday.BirthdayAlarmScheduler
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class AlarmManagerBirthdayScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val notifier: ReminderNotifier,
) : BirthdayAlarmScheduler {

    private val alarmManager: AlarmManager = requireNotNull(context.getSystemService())

    override fun schedule(birthdayId: Long, at: Instant) {
        alarmManager.setReminderAlarm(at, ReminderIntents.birthdayAlarm(context, birthdayId))
    }

    override fun cancel(birthdayId: Long) {
        alarmManager.cancel(ReminderIntents.birthdayAlarm(context, birthdayId))
        notifier.dismissBirthday(birthdayId)
    }
}
