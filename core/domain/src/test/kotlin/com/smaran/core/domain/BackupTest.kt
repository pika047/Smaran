package com.smaran.core.domain

import com.smaran.core.domain.backup.AccountProtectedSealer
import com.smaran.core.domain.backup.BackUpNowUseCase
import com.smaran.core.domain.backup.BackupAccess
import com.smaran.core.domain.backup.BackupFile
import com.smaran.core.domain.backup.BackupFormatException
import com.smaran.core.domain.backup.BackupLocks
import com.smaran.core.domain.backup.BackupSnapshot
import com.smaran.core.domain.backup.BackupStoreException
import com.smaran.core.domain.backup.BackupSummary
import com.smaran.core.domain.backup.LocalBackupData
import com.smaran.core.domain.backup.Outcome
import com.smaran.core.domain.backup.RemoteBackupInfo
import com.smaran.core.domain.backup.RemoteBackupStore
import com.smaran.core.domain.backup.RestoreBackupUseCase
import com.smaran.core.domain.occasion.OccasionReader
import com.smaran.core.domain.occasion.ScheduleNextOccasionUseCase
import com.smaran.core.domain.repository.NoteReader
import com.smaran.core.domain.usecase.RescheduleRemindersUseCase
import com.smaran.core.model.Note
import com.smaran.core.model.NotebookNote
import com.smaran.core.model.Occasion
import com.smaran.core.model.OccasionKind
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.MonthDay
import java.time.ZoneId

class BackupTest {
    // 1 Dec 2026, 10:30 in India
    private val clock = Clock.fixed(Instant.parse("2026-12-01T05:00:00Z"), ZoneId.of("Asia/Kolkata"))
    private val access = BackupAccess("token")
    private val locks = BackupLocks(AccountProtectedSealer())

    private val sample = BackupSnapshot(
        takenAt = Instant.parse("2026-11-30T12:00:00Z"),
        notes = listOf(
            Note(1, "Take BP tablet", LocalDate.of(2026, 12, 2), LocalTime.of(9, 0), false, Instant.parse("2026-11-29T03:00:00Z")),
            Note(2, "Call Ravi — रवि को फ़ोन", LocalDate.of(2026, 11, 28), null, true, Instant.parse("2026-11-28T03:00:00Z"), Instant.parse("2026-11-28T05:00:00Z")),
        ),
        notebook = listOf(NotebookNote(7, "Gas agency number\n1800-xxx", Instant.EPOCH, Instant.parse("2026-11-01T00:00:00Z"))),
        occasions = listOf(Occasion(3, OccasionKind.Birthday, "Sita", MonthDay.of(2, 29), calendarEventId = 55)),
    )

    @Test
    fun `a backup reads back exactly, without phone calendar ids`() {
        val read = BackupFile.read(BackupFile.write(sample, locks.current), locks::forMethod)
        assertEquals(sample.copy(occasions = sample.occasions.map { it.copy(calendarEventId = null) }), read)
    }

    @Test
    fun `files that are not backups, are damaged, or come from a newer app are refused`() {
        val good = BackupFile.write(sample, locks.current)
        assertProblem(BackupFormatException.Problem.NotABackup, "hello world".toByteArray())
        assertProblem(BackupFormatException.Problem.Damaged, good.copyOf(good.size - 10))
        assertProblem(BackupFormatException.Problem.MadeByNewerApp, good.copyOf().also { it[6] = 9 })
        assertProblem(BackupFormatException.Problem.UnknownLock, good.copyOf().also { it[7] = 5 })
    }

    @Test
    fun `backing up saves everything on the phone`() = runTest {
        val local = FakeLocalData(sample)
        val store = FakeStore()
        val result = BackUpNowUseCase(local, store, locks, clock)(access)

        assertEquals(BackupSummary(reminders = 2, notes = 1, specialDays = 1), (result as Outcome.Success).value.summary)
        assertEquals(sample.notes, BackupFile.read(store.bytes!!, locks::forMethod).notes)
    }

    @Test
    fun `an empty phone never overwrites a saved backup`() = runTest {
        val store = FakeStore().apply { bytes = byteArrayOf(1, 2, 3) }
        val result = BackUpNowUseCase(FakeLocalData(empty()), store, locks, clock)(access)

        assertEquals(Outcome.Nothing, result)
        assertArrayEquals(byteArrayOf(1, 2, 3), store.bytes)
    }

    @Test
    fun `store problems are reported, not thrown`() = runTest {
        val store = FakeStore().apply { failWith = BackupStoreException.Reason.NoInternet }
        val result = BackUpNowUseCase(FakeLocalData(sample), store, locks, clock)(access)
        assertEquals(Outcome.StoreFailed(BackupStoreException.Reason.NoInternet), result)
    }

    @Test
    fun `restore replaces the phone's data and sets alarms for it`() = runTest {
        val store = FakeStore().apply { bytes = BackupFile.write(sample, locks.current) }
        val oldNote = Note(40, "Old", LocalDate.of(2026, 12, 5), LocalTime.of(8, 0), false, Instant.EPOCH)
        val local = FakeLocalData(empty().copy(notes = listOf(oldNote)))
        val reminders = FakeReminderScheduler().apply { schedule(40, Instant.EPOCH) }
        val occasionAlarms = FakeOccasionAlarmScheduler()

        val result = restore(local, store, reminders, occasionAlarms)(access)

        assertTrue(result is Outcome.Success)
        assertEquals(sample.notes, local.data.notes)
        assertNull(local.data.occasions.single().calendarEventId)
        // The old note's alarm is gone; only the open future reminder is set.
        assertEquals(setOf(1L), reminders.scheduled.keys)
        assertNotNull(occasionAlarms.scheduled[3L])
    }

    @Test
    fun `restore with no saved backup changes nothing`() = runTest {
        val local = FakeLocalData(sample)
        val result = restore(local, FakeStore(), FakeReminderScheduler(), FakeOccasionAlarmScheduler())(access)
        assertEquals(Outcome.Nothing, result)
        assertEquals(sample, local.data)
    }

    @Test
    fun `a damaged backup leaves the phone's data alone`() = runTest {
        val local = FakeLocalData(sample)
        val store = FakeStore().apply { bytes = "SMARAN".toByteArray() + byteArrayOf(1, 0, 9, 9, 9) }
        val result = restore(local, store, FakeReminderScheduler(), FakeOccasionAlarmScheduler())(access)
        assertEquals(Outcome.Unreadable(BackupFormatException.Problem.Damaged), result)
        assertEquals(sample, local.data)
    }

    @Test
    fun `the access token never appears in logs`() {
        assertFalse(BackupAccess("secret-token").toString().contains("secret"))
    }

    private fun restore(
        local: FakeLocalData,
        store: FakeStore,
        reminders: FakeReminderScheduler,
        occasionAlarms: FakeOccasionAlarmScheduler,
    ) = RestoreBackupUseCase(
        local = local,
        store = store,
        locks = locks,
        reminderScheduler = reminders,
        occasionScheduler = occasionAlarms,
        rescheduleReminders = RescheduleRemindersUseCase(local, reminders, clock),
        scheduleOccasions = ScheduleNextOccasionUseCase(local, occasionAlarms, clock),
        clock = clock,
    )

    private fun assertProblem(expected: BackupFormatException.Problem, bytes: ByteArray) {
        try {
            BackupFile.read(bytes, locks::forMethod)
            fail("Expected $expected")
        } catch (e: BackupFormatException) {
            assertEquals(expected, e.problem)
        }
    }

    private fun empty() = BackupSnapshot(Instant.EPOCH, emptyList(), emptyList(), emptyList())
}

/** The phone's data, readable by the reminder and special-day use cases that run after a restore. */
private class FakeLocalData(var data: BackupSnapshot) : LocalBackupData, NoteReader, OccasionReader {
    override suspend fun snapshot(at: Instant) = data.copy(takenAt = at)
    override suspend fun replaceWith(snapshot: BackupSnapshot) { data = snapshot }

    override fun observeNotesOn(date: LocalDate): Flow<List<Note>> = flowOf(data.notes.filter { it.date == date })
    override fun observeNotesFrom(from: LocalDate): Flow<List<Note>> = flowOf(data.notes.filter { !it.date.isBefore(from) })
    override suspend fun getNote(id: Long) = data.notes.firstOrNull { it.id == id }
    override suspend fun getOpenRemindersFrom(from: LocalDate) =
        data.notes.filter { !it.isDone && it.remindAt != null && !it.date.isBefore(from) }

    override fun observeAll(): Flow<List<Occasion>> = flowOf(data.occasions)
    override fun observeOn(monthDay: MonthDay): Flow<List<Occasion>> = flowOf(data.occasions.filter { it.monthDay == monthDay })
    override suspend fun getAll() = data.occasions
    override suspend fun get(id: Long) = data.occasions.firstOrNull { it.id == id }
}

private class FakeStore : RemoteBackupStore {
    var bytes: ByteArray? = null
    var failWith: BackupStoreException.Reason? = null

    private fun check() { failWith?.let { throw BackupStoreException(it) } }

    override suspend fun find(access: BackupAccess) = bytes?.let { RemoteBackupInfo(Instant.EPOCH, it.size.toLong()) }.also { check() }
    override suspend fun save(access: BackupAccess, bytes: ByteArray) { check(); this.bytes = bytes }
    override suspend fun load(access: BackupAccess) = bytes.also { check() }
    override suspend fun accountName(access: BackupAccess) = "someone@example.com"
}
