package com.smaran.core.domain.backup

/**
 * Adds or removes this app's own lock on a backup before it leaves the phone.
 * The backup store's own protection (the person's Google account) always applies as well.
 */
interface BackupSealer {
    /** Written into the backup so a later version knows how to open it. */
    val method: Byte

    fun seal(plain: ByteArray): ByteArray

    fun open(sealed: ByteArray): ByteArray
}

/**
 * No extra lock: the backup is protected by the person's Google account alone, so a new phone
 * only needs the same Google sign-in. Chosen so nobody can lose their notes by forgetting a PIN.
 */
class AccountProtectedSealer : BackupSealer {
    override val method: Byte = METHOD

    override fun seal(plain: ByteArray): ByteArray = plain

    override fun open(sealed: ByteArray): ByteArray = sealed

    companion object {
        const val METHOD: Byte = 0
    }
}
