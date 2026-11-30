package com.smaran.core.domain.birthday

import java.time.Instant

/** Wakes the app on someone's birthday. Scheduling again for the same birthday replaces the earlier time. */
interface BirthdayAlarmScheduler {
    fun schedule(birthdayId: Long, at: Instant)

    fun cancel(birthdayId: Long)
}
