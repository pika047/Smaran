package com.smaran.core.domain

import com.smaran.core.domain.birthday.AddBirthdayUseCase
import com.smaran.core.domain.birthday.DeleteBirthdayUseCase
import com.smaran.core.domain.birthday.ObserveTodaysBirthdaysUseCase
import com.smaran.core.domain.birthday.ObserveUpcomingBirthdaysUseCase
import com.smaran.core.domain.birthday.ScheduleNextBirthdayUseCase
import com.smaran.core.domain.birthday.inYear
import com.smaran.core.domain.birthday.nextOnOrAfter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.MonthDay
import java.time.ZoneId

class BirthdayUseCasesTest {
    private val zone = ZoneId.of("Asia/Kolkata")
    private fun clockAt(instant: String) = Clock.fixed(Instant.parse(instant), zone)

    // 26 Nov 2026, 15:30 in India
    private val clock = clockAt("2026-11-26T10:00:00Z")
    private val repo = FakeBirthdayRepository()
    private val calendar = FakeBirthdayCalendar()
    private val alarms = FakeBirthdayAlarmScheduler()

    private fun scheduleNext(c: Clock = clock) = ScheduleNextBirthdayUseCase(repo, alarms, c)
    private fun addBirthday(c: Clock = clock) = AddBirthdayUseCase(repo, calendar, scheduleNext(c), c)

    @Test
    fun `29 February is kept on 28 February in other years`() {
        val leapDay = MonthDay.of(2, 29)
        assertEquals(LocalDate.of(2027, 2, 28), leapDay.inYear(2027))
        assertEquals(LocalDate.of(2028, 2, 29), leapDay.inYear(2028))
        assertEquals(LocalDate.of(2027, 2, 28), leapDay.nextOnOrAfter(LocalDate.of(2026, 11, 26)))
    }

    @Test
    fun `adding saves it, adds it to the calendar and sets a 9 AM notification`() = runTest {
        val result = addBirthday()("  Ravi  ", MonthDay.of(12, 3), 1950)

        val added = result as AddBirthdayUseCase.Result.Added
        assertTrue(added.addedToCalendar)
        val saved = repo.get(added.id)!!
        assertEquals("Ravi", saved.name)
        assertEquals("Ravi", calendar.events[saved.calendarEventId])
        // 3 Dec 2026, 09:00 in India
        assertEquals(Instant.parse("2026-12-03T03:30:00Z"), alarms.scheduled[added.id])
    }

    @Test
    fun `without calendar permission the birthday is still saved and notified`() = runTest {
        calendar.allowed = false

        val added = addBirthday()("Ravi", MonthDay.of(12, 3), null) as AddBirthdayUseCase.Result.Added

        assertEquals(false, added.addedToCalendar)
        assertNull(repo.get(added.id)!!.calendarEventId)
        assertTrue(alarms.scheduled.containsKey(added.id))
    }

    @Test
    fun `empty names, long names and future years are refused`() = runTest {
        val add = addBirthday()
        assertEquals(AddBirthdayUseCase.Result.EmptyName, add("   ", MonthDay.of(1, 1), null))
        assertEquals(AddBirthdayUseCase.Result.NameTooLong(100), add("a".repeat(101), MonthDay.of(1, 1), null))
        assertEquals(AddBirthdayUseCase.Result.InFuture, add("Baby", MonthDay.of(12, 25), 2026))
        assertTrue(repo.getAll().isEmpty())
    }

    @Test
    fun `a birthday today before 9 AM is notified today, after 9 AM next year`() = runTest {
        val early = clockAt("2026-11-26T02:00:00Z") // 07:30 in India
        val id = (addBirthday(early)("Asha", MonthDay.of(11, 26), null) as AddBirthdayUseCase.Result.Added).id
        assertEquals(Instant.parse("2026-11-26T03:30:00Z"), alarms.scheduled[id])

        scheduleNext(clock)(id) // 15:30, so today's notification has passed
        assertEquals(Instant.parse("2027-11-26T03:30:00Z"), alarms.scheduled[id])
    }

    @Test
    fun `deleting removes the calendar event and the notification`() = runTest {
        val id = (addBirthday()("Ravi", MonthDay.of(12, 3), null) as AddBirthdayUseCase.Result.Added).id

        DeleteBirthdayUseCase(repo, repo, calendar, alarms)(id)

        assertNull(repo.get(id))
        assertTrue(calendar.events.isEmpty())
        assertTrue(alarms.scheduled.isEmpty())
    }

    @Test
    fun `rescheduling sets every birthday again`() = runTest {
        repo.add("A", MonthDay.of(1, 5), null)
        repo.add("B", MonthDay.of(6, 7), null)

        assertEquals(2, scheduleNext().all())
        assertEquals(2, alarms.scheduled.size)
    }

    @Test
    fun `upcoming is soonest first and today shows 29 February on 28 February`() = runTest {
        repo.add("Later", MonthDay.of(3, 1), null)
        repo.add("Leap", MonthDay.of(2, 29), null)
        repo.add("Soon", MonthDay.of(12, 1), null)
        val feb28 = clockAt("2027-02-28T05:00:00Z")

        val upcoming = ObserveUpcomingBirthdaysUseCase(repo, clock)().first()
        assertEquals(listOf("Soon", "Leap", "Later"), upcoming.map { it.birthday.name })
        assertEquals(5L, upcoming.first().daysAway)

        val todays = ObserveTodaysBirthdaysUseCase(repo, feb28)().first()
        assertEquals(listOf("Leap"), todays.map { it.name })
    }
}
