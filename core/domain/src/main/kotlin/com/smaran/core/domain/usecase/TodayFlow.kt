package com.smaran.core.domain.usecase

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import java.time.Clock
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Today's date, and again just after each midnight, so screens left open overnight move on
 * to the new day. A screen that comes back from the background starts it again, so it also
 * picks up the right day after the phone has slept.
 */
fun Clock.todayFlow(): Flow<LocalDate> = flow {
    while (true) {
        val now = LocalDateTime.now(this@todayFlow)
        emit(now.toLocalDate())
        val nextMidnight = now.toLocalDate().plusDays(1).atStartOfDay()
        delay(Duration.between(now, nextMidnight).toMillis() + MIDNIGHT_MARGIN_MS)
    }
}.distinctUntilChanged()

private const val MIDNIGHT_MARGIN_MS = 1_000L
