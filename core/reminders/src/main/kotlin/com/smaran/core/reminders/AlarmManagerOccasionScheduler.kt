package com.smaran.core.reminders

import android.app.AlarmManager
import android.content.Context
import androidx.core.content.getSystemService
import com.smaran.core.domain.occasion.OccasionAlarmScheduler
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class AlarmManagerOccasionScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val notifier: ReminderNotifier,
) : OccasionAlarmScheduler {

    private val alarmManager: AlarmManager = requireNotNull(context.getSystemService())

    override fun schedule(occasionId: Long, at: Instant) {
        alarmManager.setReminderAlarm(at, ReminderIntents.occasionAlarm(context, occasionId))
    }

    override fun cancel(occasionId: Long) {
        alarmManager.cancel(ReminderIntents.occasionAlarm(context, occasionId))
        notifier.dismissOccasion(occasionId)
    }
}
