package com.smaran.core.reminders

import android.content.Context
import android.content.Intent
import com.smaran.core.domain.birthday.BirthdayReader
import com.smaran.core.domain.birthday.ScheduleNextBirthdayUseCase
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/** Fires on the morning of a birthday, shows it, and sets next year's notification. */
@AndroidEntryPoint
internal class BirthdayAlarmReceiver : HiltBroadcastReceiver() {
    @Inject lateinit var reader: BirthdayReader
    @Inject lateinit var notifier: ReminderNotifier
    @Inject lateinit var scheduleNext: ScheduleNextBirthdayUseCase

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action != ReminderIntents.ACTION_BIRTHDAY) return
        val birthdayId = ReminderIntents.birthdayId(intent) ?: return
        runAsync {
            val birthday = reader.get(birthdayId) ?: return@runAsync
            notifier.showBirthday(birthday)
            scheduleNext(birthdayId)
        }
    }
}
