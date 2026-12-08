package com.smaran.app

import android.app.Application
import com.smaran.core.domain.occasion.ScheduleNextOccasionUseCase
import com.smaran.core.domain.usecase.RescheduleRemindersUseCase
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class SmaranApplication : Application() {
    @Inject lateinit var rescheduleReminders: RescheduleRemindersUseCase
    @Inject lateinit var scheduleOccasions: ScheduleNextOccasionUseCase

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        // Android clears all alarms when the app is Force stopped, and sends no broadcast
        // about it. Setting every alarm again whenever the app starts brings them back the
        // next time it is opened. Setting an alarm that already exists just replaces it.
        appScope.launch {
            rescheduleReminders()
            scheduleOccasions.all()
        }
    }
}
