package com.smaran.core.domain.occasion

import java.time.Instant

/** Wakes the app on someone's occasion. Scheduling again for the same occasion replaces the earlier time. */
interface OccasionAlarmScheduler {
    fun schedule(occasionId: Long, at: Instant)

    fun cancel(occasionId: Long)
}
