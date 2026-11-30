package com.smaran.feature.occasions

import com.smaran.core.domain.occasion.AddOccasionUseCase
import com.smaran.core.domain.occasion.OccasionAlarmScheduler
import com.smaran.core.domain.occasion.OccasionCalendar
import com.smaran.core.domain.occasion.OccasionReader
import com.smaran.core.domain.occasion.OccasionWriter
import com.smaran.core.domain.occasion.ScheduleNextOccasionUseCase
import com.smaran.core.model.Occasion
import com.smaran.core.model.OccasionKind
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
class AddOccasionViewModelTest {
    private val saved = mutableListOf<Occasion>()
    private val repo = object : OccasionReader, OccasionWriter {
        override fun observeAll(): Flow<List<Occasion>> = MutableStateFlow(saved.toList())
        override fun observeOn(monthDay: MonthDay): Flow<List<Occasion>> = observeAll()
        override suspend fun getAll(): List<Occasion> = saved
        override suspend fun get(id: Long): Occasion? = saved.firstOrNull { it.id == id }
        override suspend fun add(kind: OccasionKind, name: String, monthDay: MonthDay, year: Int?): Long {
            saved += Occasion(saved.size + 1L, kind, name, monthDay, year, null)
            return saved.size.toLong()
        }
        override suspend fun setCalendarEventId(id: Long, eventId: Long?) = Unit
        override suspend fun delete(id: Long) = Unit
    }
    private val calendar = object : OccasionCalendar {
        override suspend fun addYearly(kind: OccasionKind, name: String, monthDay: MonthDay, firstYear: Int): Long? = null
        override suspend fun remove(eventId: Long) = Unit
    }
    private val alarms = object : OccasionAlarmScheduler {
        override fun schedule(occasionId: Long, at: Instant) = Unit
        override fun cancel(occasionId: Long) = Unit
    }
    private val clock = Clock.fixed(Instant.parse("2026-11-26T10:00:00Z"), ZoneOffset.UTC)
    private lateinit var viewModel: AddOccasionViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        val scheduleNext = ScheduleNextOccasionUseCase(repo, alarms, clock)
        viewModel = AddOccasionViewModel(AddOccasionUseCase(repo, calendar, scheduleNext, clock), clock)
    }

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `a missing name or date is caught before asking for calendar permission`() {
        assertFalse(viewModel.validate())
        assertEquals(AddOccasionError.EmptyName, viewModel.uiState.value.error)

        viewModel.onNameChange("Ravi")
        assertFalse(viewModel.validate())
        assertEquals(AddOccasionError.NoDate, viewModel.uiState.value.error)
    }

    @Test
    fun `saving keeps the year unless it is marked unknown`() {
        viewModel.onNameChange("Ravi")
        viewModel.onDateChosen(LocalDate.of(1950, 12, 3))
        assertTrue(viewModel.validate())
        viewModel.save()

        assertTrue(viewModel.uiState.value.isSaved)
        assertEquals(1950, saved.single().year)
        assertEquals(OccasionKind.Birthday, saved.single().kind)
        assertEquals(MonthDay.of(12, 3), saved.single().monthDay)
    }

    @Test
    fun `year unknown saves only the day and month`() {
        viewModel.onKindChange(OccasionKind.Anniversary)
        viewModel.onNameChange("Asha and Vikram")
        viewModel.onDateChosen(LocalDate.of(2000, 2, 29))
        viewModel.onYearUnknownChange(true)
        viewModel.save()

        assertNull(saved.single().year)
        assertEquals(OccasionKind.Anniversary, saved.single().kind)
        assertEquals(MonthDay.of(2, 29), saved.single().monthDay)
    }
}
