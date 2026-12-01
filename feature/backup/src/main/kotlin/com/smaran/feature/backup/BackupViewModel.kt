package com.smaran.feature.backup

import android.content.Intent
import android.content.IntentSender
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smaran.core.domain.backup.BackUpNowUseCase
import com.smaran.core.domain.backup.BackupAccess
import com.smaran.core.domain.backup.BackupFormatException
import com.smaran.core.domain.backup.BackupStatus
import com.smaran.core.domain.backup.BackupStoreException
import com.smaran.core.domain.backup.BackupSummary
import com.smaran.core.domain.backup.GetBackupStatusUseCase
import com.smaran.core.domain.backup.Outcome
import com.smaran.core.domain.backup.RestoreBackupUseCase
import com.smaran.core.drive.DriveAuthorization
import com.smaran.core.drive.DriveAuthorizer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import javax.inject.Inject

enum class BackupAction { BackUp, Restore, RestoreConfirmed }

sealed interface BackupMessage {
    data class BackedUp(val summary: BackupSummary) : BackupMessage
    data class Restored(val summary: BackupSummary) : BackupMessage
    data object NothingToBackUp : BackupMessage
    data object NoBackupFound : BackupMessage
    data object NoInternet : BackupMessage
    data object StorageFull : BackupMessage
    data object Declined : BackupMessage
    data object Unavailable : BackupMessage
    data object NewerApp : BackupMessage
    data object Unreadable : BackupMessage
    data object Unknown : BackupMessage
}

data class BackupUiState(
    val isChecking: Boolean = true,
    val isConnected: Boolean = false,
    val accountName: String? = null,
    val lastBackupAt: Instant? = null,
    /** Set while backing up or restoring. */
    val working: BackupAction? = null,
    val message: BackupMessage? = null,
    /** Set when restoring would replace notes already on this phone; holds the backup's date. */
    val confirmRestoreOf: Instant? = null,
    /** Google's account chooser and consent screen, to be launched once by the screen. */
    val consentRequest: IntentSender? = null,
)

@HiltViewModel
class BackupViewModel @Inject constructor(
    private val authorizer: DriveAuthorizer,
    private val getStatus: GetBackupStatusUseCase,
    private val backUpNow: BackUpNowUseCase,
    private val restoreBackup: RestoreBackupUseCase,
    private val savedState: SavedStateHandle,
) : ViewModel() {

    private val _uiState = MutableStateFlow(BackupUiState())
    val uiState: StateFlow<BackupUiState> = _uiState.asStateFlow()

    /** The action to carry on with after the consent screen. Saved in case Android closes the app meanwhile. */
    private var pendingAction: BackupAction?
        get() = savedState.get<String>(PENDING_ACTION)?.let(BackupAction::valueOf)
        set(value) = savedState.set(PENDING_ACTION, value?.name)

    init {
        viewModelScope.launch {
            // Only checks: if the person never connected, this shows nothing and waits for a tap.
            when (val auth = authorizer.authorize()) {
                is DriveAuthorization.Granted -> refresh(auth.access)
                else -> _uiState.update { it.copy(isChecking = false, isConnected = false) }
            }
        }
    }

    fun onBackUp() = start(BackupAction.BackUp)

    fun onRestore() = start(BackupAction.Restore)

    fun onConfirmRestore() {
        _uiState.update { it.copy(confirmRestoreOf = null) }
        start(BackupAction.RestoreConfirmed)
    }

    fun onCancelRestore() = _uiState.update { it.copy(confirmRestoreOf = null) }

    fun onConsentLaunched() = _uiState.update { it.copy(consentRequest = null) }

    fun onConsentResult(data: Intent?) {
        val action = pendingAction
        pendingAction = null
        viewModelScope.launch { continueWith(authorizer.resultFromConsent(data), action) }
    }

    private fun start(action: BackupAction) {
        if (_uiState.value.working != null) return
        _uiState.update { it.copy(working = action, message = null) }
        viewModelScope.launch { continueWith(authorizer.authorize(), action) }
    }

    private suspend fun continueWith(auth: DriveAuthorization, action: BackupAction?) {
        when (auth) {
            is DriveAuthorization.Granted ->
                if (action == null) refresh(auth.access) else perform(action, auth.access)
            is DriveAuthorization.NeedsConsent -> {
                pendingAction = action
                _uiState.update { it.copy(consentRequest = auth.intentSender) }
            }
            DriveAuthorization.Declined -> finish(BackupMessage.Declined)
            DriveAuthorization.Unavailable -> finish(BackupMessage.Unavailable)
        }
    }

    private suspend fun perform(action: BackupAction, access: BackupAccess) {
        _uiState.update { it.copy(working = action, isConnected = true) }
        when (action) {
            BackupAction.BackUp -> when (val result = backUpNow(access)) {
                is Outcome.Success -> {
                    refresh(access)
                    finish(BackupMessage.BackedUp(result.value.summary))
                }
                Outcome.Nothing -> finish(BackupMessage.NothingToBackUp)
                else -> finish(result.toMessage())
            }

            BackupAction.Restore -> {
                val status = refresh(access) ?: return
                val backup = status.backup
                when {
                    backup == null -> finish(BackupMessage.NoBackupFound)
                    status.phoneHasData -> _uiState.update { it.copy(working = null, confirmRestoreOf = backup.savedAt) }
                    else -> perform(BackupAction.RestoreConfirmed, access)
                }
            }

            BackupAction.RestoreConfirmed -> when (val result = restoreBackup(access)) {
                is Outcome.Success -> {
                    refresh(access)
                    finish(BackupMessage.Restored(result.value.summary))
                }
                Outcome.Nothing -> finish(BackupMessage.NoBackupFound)
                else -> finish(result.toMessage())
            }
        }
    }

    /** Reloads the account and backup date. Returns null, after showing why, if it failed. */
    private suspend fun refresh(access: BackupAccess): BackupStatus? =
        when (val result = getStatus(access)) {
            is Outcome.Success -> result.value.also { status ->
                _uiState.update {
                    it.copy(
                        isChecking = false,
                        isConnected = true,
                        accountName = status.accountName,
                        lastBackupAt = status.backup?.savedAt,
                    )
                }
            }
            else -> {
                _uiState.update { it.copy(isChecking = false) }
                finish(result.toMessage())
                null
            }
        }

    private fun finish(message: BackupMessage) =
        _uiState.update { it.copy(working = null, isChecking = false, message = message) }

    private fun Outcome<*>.toMessage(): BackupMessage = when (this) {
        is Outcome.StoreFailed -> when (reason) {
            BackupStoreException.Reason.NoInternet -> BackupMessage.NoInternet
            BackupStoreException.Reason.StorageFull -> BackupMessage.StorageFull
            BackupStoreException.Reason.AccessExpired -> BackupMessage.Declined
            BackupStoreException.Reason.Unknown -> BackupMessage.Unknown
        }
        is Outcome.Unreadable ->
            if (problem == BackupFormatException.Problem.MadeByNewerApp) BackupMessage.NewerApp else BackupMessage.Unreadable
        else -> BackupMessage.Unknown
    }

    private companion object {
        const val PENDING_ACTION = "pendingBackupAction"
    }
}
