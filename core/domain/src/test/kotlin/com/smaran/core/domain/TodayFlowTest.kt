package com.smaran.core.domain

import com.smaran.core.domain.usecase.todayFlow
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class TodayFlowTest {
    private val india = ZoneId.of("Asia/Kolkata")

    /** A clock that moves with the test's virtual time, starting at [start]. */
    private fun TestScope.movingClock(start: Instant) = object : Clock() {
        override fun getZone(): ZoneId = india
        override fun withZone(zone: ZoneId?): Clock = this
        override fun instant(): Instant = start.plusMillis(testScheduler.currentTime)
    }

    @Test
    fun `moves on to the new day just after midnight`() = runTest {
        // 23:50 on 30 Nov in India.
        val clock = movingClock(Instant.parse("2026-11-30T18:20:00Z"))

        val days = clock.todayFlow().take(2).toList()

        assertEquals(listOf(LocalDate.of(2026, 11, 30), LocalDate.of(2026, 12, 1)), days)
    }
}
