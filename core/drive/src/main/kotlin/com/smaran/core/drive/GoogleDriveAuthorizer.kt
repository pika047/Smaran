package com.smaran.core.drive

import android.content.Context
import android.content.Intent
import com.google.android.gms.auth.api.identity.AuthorizationClient
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.AuthorizationResult
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.Scope
import com.google.android.gms.tasks.Task
import com.smaran.core.domain.backup.BackupAccess
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Uses Google Identity Services' authorization API, which picks the Google account and asks
 * for Drive access in one step. Only the app-data scope is requested: Smaran can see its own
 * hidden backup folder and nothing else in the person's Drive.
 */
@Singleton
internal class GoogleDriveAuthorizer @Inject constructor(
    @ApplicationContext context: Context,
) : DriveAuthorizer {

    private val client: AuthorizationClient = Identity.getAuthorizationClient(context)

    private val request = AuthorizationRequest.builder()
        .setRequestedScopes(listOf(Scope(DRIVE_APPDATA_SCOPE)))
        .build()

    override suspend fun authorize(): DriveAuthorization = try {
        client.authorize(request).await().toAuthorization()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        DriveAuthorization.Unavailable
    }

    override fun resultFromConsent(data: Intent?): DriveAuthorization = try {
        client.getAuthorizationResultFromIntent(data).toAuthorization()
    } catch (e: Exception) {
        // Thrown when the person backs out of the account chooser or the consent screen.
        DriveAuthorization.Declined
    }

    private fun AuthorizationResult.toAuthorization(): DriveAuthorization {
        val token = accessToken
        val consent = pendingIntent
        return when {
            hasResolution() && consent != null -> DriveAuthorization.NeedsConsent(consent.intentSender)
            token != null && DRIVE_APPDATA_SCOPE in grantedScopes -> DriveAuthorization.Granted(BackupAccess(token))
            else -> DriveAuthorization.Declined
        }
    }

    private suspend fun <T> Task<T>.await(): T = suspendCancellableCoroutine { cont ->
        addOnSuccessListener { cont.resume(it) }
        addOnFailureListener { cont.resumeWithException(it) }
        addOnCanceledListener { cont.cancel() }
    }

    private companion object {
        const val DRIVE_APPDATA_SCOPE = "https://www.googleapis.com/auth/drive.appdata"
    }
}
