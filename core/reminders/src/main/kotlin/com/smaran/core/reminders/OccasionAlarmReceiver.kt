package com.smaran.core.reminders

import android.content.Context
import android.content.Intent
import com.smaran.core.domain.occasion.OccasionReader
import com.smaran.core.domain.occasion.ScheduleNextOccasionUseCase
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/** Fires on the morning of an occasion, shows it, and sets next year's notification. */
@AndroidEntryPoint
internal class OccasionAlarmReceiver : HiltBroadcastReceiver() {
    @Inject lateinit var reader: OccasionReader
    @Inject lateinit var notifier: ReminderNotifier
    @Inject lateinit var scheduleNext: ScheduleNextOccasionUseCase

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action != ReminderIntents.ACTION_OCCASION) return
        val occasionId = ReminderIntents.occasionId(intent) ?: return
        runAsync {
            val occasion = reader.get(occasionId) ?: return@runAsync
            notifier.showOccasion(occasion)
            scheduleNext(occasionId)
        }
    }
}
