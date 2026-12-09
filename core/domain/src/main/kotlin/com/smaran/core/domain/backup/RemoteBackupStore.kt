package com.smaran.core.domain.backup

import java.time.Instant

/**
 * Permission to use the person's backup storage for a short while (an access token).
 * Kept out of [toString] so it never lands in a log.
 */
class BackupAccess(val token: String) {
    override fun toString(): String = "BackupAccess(****)"
}

/** The one backup kept for this person, without its contents. */
data class RemoteBackupInfo(val savedAt: Instant, val sizeBytes: Long)

/** Where backups are kept, such as the person's Google Drive. There is only ever one backup. */
interface RemoteBackupStore {
    /** The saved backup, or null if there is none yet. */
    suspend fun find(access: BackupAccess): RemoteBackupInfo?

    /** Saves [bytes] as the backup, replacing any earlier one. */
    suspend fun save(access: BackupAccess, bytes: ByteArray)

    /** The saved backup's bytes, or null if there is none. */
    suspend fun load(access: BackupAccess): ByteArray?

    /** Which account the backup belongs to, such as an email address, or null if unknown. */
    suspend fun accountName(access: BackupAccess): String?
}

/** Why talking to the backup store failed, in terms the screen can explain. */
class BackupStoreException(val reason: Reason, cause: Throwable? = null) : Exception(reason.name, cause) {
    enum class Reason { NoInternet, AccessExpired, StorageFull, Unknown }
}
