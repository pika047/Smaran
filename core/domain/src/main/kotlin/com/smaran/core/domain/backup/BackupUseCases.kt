package com.smaran.core.domain.backup

import com.smaran.core.domain.occasion.OccasionAlarmScheduler
import com.smaran.core.domain.occasion.ScheduleNextOccasionUseCase
import com.smaran.core.domain.reminder.ReminderScheduler
import com.smaran.core.domain.usecase.RescheduleRemindersUseCase
import java.time.Clock
import java.time.Instant
import javax.inject.Inject

/** The lock used for new backups, and every lock this version can open. */
class BackupLocks(val current: BackupSealer, private val known: List<BackupSealer> = listOf(current)) {
    fun forMethod(method: Byte): BackupSealer? = known.firstOrNull { it.method == method }
}

/** What the backup page shows: which account, and the saved backup if there is one. */
data class BackupStatus(val accountName: String?, val backup: RemoteBackupInfo?, val phoneHasData: Boolean)

class GetBackupStatusUseCase @Inject constructor(
    private val store: RemoteBackupStore,
    private val local: LocalBackupData,
    private val clock: Clock,
) {
    suspend operator fun invoke(access: BackupAccess): Outcome<BackupStatus> = withStoreErrors {
        BackupStatus(
            accountName = store.accountName(access),
            backup = store.find(access),
            phoneHasData = !local.snapshot(clock.instant()).isEmpty,
        )
    }
}

/** Saves everything on this phone as the backup, replacing the earlier one. */
class BackUpNowUseCase @Inject constructor(
    private val local: LocalBackupData,
    private val store: RemoteBackupStore,
    private val locks: BackupLocks,
    private val clock: Clock,
) {
    suspend operator fun invoke(access: BackupAccess): Outcome<BackupDone> = withStoreErrors {
        val snapshot = local.snapshot(clock.instant())
        // An empty phone (for example a new one, before Restore) must never overwrite a real backup.
        if (snapshot.isEmpty) return@withStoreErrors null
        store.save(access, BackupFile.write(snapshot, locks.current))
        BackupDone(snapshot.takenAt, snapshot.summary)
    }
}

/**
 * Replaces everything on this phone with the saved backup, then sets every reminder and
 * special-day notification again for this phone.
 */
class RestoreBackupUseCase @Inject constructor(
    private val local: LocalBackupData,
    private val store: RemoteBackupStore,
    private val locks: BackupLocks,
    private val reminderScheduler: ReminderScheduler,
    private val occasionScheduler: OccasionAlarmScheduler,
    private val rescheduleReminders: RescheduleRemindersUseCase,
    private val scheduleOccasions: ScheduleNextOccasionUseCase,
    private val clock: Clock,
) {
    suspend operator fun invoke(access: BackupAccess): Outcome<BackupDone> = withStoreErrors {
        val bytes = store.load(access) ?: return@withStoreErrors null
        val snapshot = try {
            BackupFile.read(bytes, locks::forMethod)
        } catch (e: BackupFormatException) {
            return Outcome.Unreadable(e.problem)
        }

        // Alarms are keyed by id, so clear the ones belonging to what is about to be replaced.
        val before = local.snapshot(clock.instant())
        before.notes.forEach { reminderScheduler.cancel(it.id) }
        before.occasions.forEach { occasionScheduler.cancel(it.id) }

        local.replaceWith(snapshot)
        rescheduleReminders()
        scheduleOccasions.all()
        BackupDone(snapshot.takenAt, snapshot.summary)
    }
}

data class BackupDone(val takenAt: Instant, val summary: BackupSummary)

/** The result of a backup action, with every failure the screen needs to explain. */
sealed interface Outcome<out T> {
    data class Success<T>(val value: T) : Outcome<T>

    /** Back up: nothing on this phone to save. Restore: no backup saved yet. */
    data object Nothing : Outcome<kotlin.Nothing>

    data class StoreFailed(val reason: BackupStoreException.Reason) : Outcome<kotlin.Nothing>

    data class Unreadable(val problem: BackupFormatException.Problem) : Outcome<kotlin.Nothing>
}

private inline fun <T : Any> withStoreErrors(block: () -> T?): Outcome<T> = try {
    block()?.let { Outcome.Success(it) } ?: Outcome.Nothing
} catch (e: BackupStoreException) {
    Outcome.StoreFailed(e.reason)
}
