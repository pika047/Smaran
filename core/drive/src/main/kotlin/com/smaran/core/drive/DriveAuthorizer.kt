package com.smaran.core.drive

import android.content.Intent
import android.content.IntentSender
import com.smaran.core.domain.backup.BackupAccess

/** Asks the person's permission to keep Smaran's backup in their Google Drive. */
interface DriveAuthorizer {
    /**
     * Returns access straight away if the person already agreed, or a consent screen to show.
     * Never shows anything by itself, so it is safe to call when a page opens.
     */
    suspend fun authorize(): DriveAuthorization

    /** Reads the answer from the consent screen started from [DriveAuthorization.NeedsConsent]. */
    fun resultFromConsent(data: Intent?): DriveAuthorization
}

sealed interface DriveAuthorization {
    data class Granted(val access: BackupAccess) : DriveAuthorization

    /** Google's account chooser and consent screen; launch it and pass the result back. */
    class NeedsConsent(val intentSender: IntentSender) : DriveAuthorization

    /** The person closed the consent screen or said no. */
    data object Declined : DriveAuthorization

    /** Google Play services is missing or out of date, or something else went wrong. */
    data object Unavailable : DriveAuthorization
}
