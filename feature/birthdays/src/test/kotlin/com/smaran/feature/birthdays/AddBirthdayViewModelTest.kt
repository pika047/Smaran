package com.smaran.feature.birthdays

import com.smaran.core.domain.birthday.AddBirthdayUseCase
import com.smaran.core.domain.birthday.BirthdayAlarmScheduler
import com.smaran.core.domain.birthday.BirthdayCalendar
import com.smaran.core.domain.birthday.BirthdayReader
import com.smaran.core.domain.birthday.BirthdayWriter
import com.smaran.core.domain.birthday.ScheduleNextBirthdayUseCase
import com.smaran.core.model.Birthday
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.MonthDay
import java.time.ZoneOffset

@OptIn(ExperimentalCoroutinesApi::class)
class AddBirthdayViewModelTest {
    private val saved = mutableListOf<Birthday>()
    private val repo = object : BirthdayReader, BirthdayWriter {
        override fun observeAll(): Flow<List<Birthday>> = MutableStateFlow(saved.toList())
        override fun observeOn(monthDay: MonthDay): Flow<List<Birthday>> = observeAll()
        override suspend fun getAll(): List<Birthday> = saved
        override suspend fun get(id: Long): Birthday? = saved.firstOrNull { it.id == id }
        override suspend fun add(name: String, monthDay: MonthDay, year: Int?): Long {
            saved += Birthday(saved.size + 1L, name, monthDay, year, null)
            return saved.size.toLong()
        }
        override suspend fun setCalendarEventId(id: Long, eventId: Long?) = Unit
        override suspend fun delete(id: Long) = Unit
    }
    private val calendar = object : BirthdayCalendar {
        override suspend fun addYearly(name: String, monthDay: MonthDay, firstYear: Int): Long? = null
        override suspend fun remove(eventId: Long) = Unit
    }
    private val alarms = object : BirthdayAlarmScheduler {
        override fun schedule(birthdayId: Long, at: Instant) = Unit
        override fun cancel(birthdayId: Long) = Unit
    }
    private val clock = Clock.fixed(Instant.parse("2026-11-26T10:00:00Z"), ZoneOffset.UTC)
    private lateinit var viewModel: AddBirthdayViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        val scheduleNext = ScheduleNextBirthdayUseCase(repo, alarms, clock)
        viewModel = AddBirthdayViewModel(AddBirthdayUseCase(repo, calendar, scheduleNext, clock), clock)
    }

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `a missing name or date is caught before asking for calendar permission`() {
        assertFalse(viewModel.validate())
        assertEquals(AddBirthdayError.EmptyName, viewModel.uiState.value.error)

        viewModel.onNameChange("Ravi")
        assertFalse(viewModel.validate())
        assertEquals(AddBirthdayError.NoDate, viewModel.uiState.value.error)
    }

    @Test
    fun `saving keeps the year unless it is marked unknown`() {
        viewModel.onNameChange("Ravi")
        viewModel.onDateChosen(LocalDate.of(1950, 12, 3))
        assertTrue(viewModel.validate())
        viewModel.save()

        assertTrue(viewModel.uiState.value.isSaved)
        assertEquals(1950, saved.single().year)
        assertEquals(MonthDay.of(12, 3), saved.single().monthDay)
    }

    @Test
    fun `year unknown saves only the day and month`() {
        viewModel.onNameChange("Asha")
        viewModel.onDateChosen(LocalDate.of(2000, 2, 29))
        viewModel.onYearUnknownChange(true)
        viewModel.save()

        assertNull(saved.single().year)
        assertEquals(MonthDay.of(2, 29), saved.single().monthDay)
    }
}
