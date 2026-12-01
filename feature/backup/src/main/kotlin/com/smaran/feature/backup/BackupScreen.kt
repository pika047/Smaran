package com.smaran.feature.backup

import android.app.Activity
import android.text.format.DateFormat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smaran.core.ui.component.BigButton
import com.smaran.core.ui.component.MenuButton
import com.smaran.core.ui.theme.Dimens
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
internal fun BackupRoute(
    onOpenMenu: () -> Unit,
    viewModel: BackupViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val consentLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
        viewModel.onConsentResult(if (result.resultCode == Activity.RESULT_OK) result.data else null)
    }
    LaunchedEffect(state.consentRequest) {
        state.consentRequest?.let {
            viewModel.onConsentLaunched()
            consentLauncher.launch(IntentSenderRequest.Builder(it).build())
        }
    }

    BackupScreen(
        state = state,
        onOpenMenu = onOpenMenu,
        onBackUp = viewModel::onBackUp,
        onRestore = viewModel::onRestore,
    )

    state.confirmRestoreOf?.let { backupDate ->
        AlertDialog(
            onDismissRequest = viewModel::onCancelRestore,
            title = { Text(stringResource(R.string.backup_confirm_title), style = MaterialTheme.typography.headlineSmall) },
            text = {
                Text(
                    stringResource(R.string.backup_confirm_text, formatDateTime(backupDate)),
                    style = MaterialTheme.typography.bodyLarge,
                )
            },
            confirmButton = {
                TextButton(onClick = viewModel::onConfirmRestore) {
                    Text(stringResource(R.string.backup_confirm_yes), style = MaterialTheme.typography.labelLarge)
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::onCancelRestore) {
                    Text(stringResource(R.string.backup_confirm_no), style = MaterialTheme.typography.labelLarge)
                }
            },
        )
    }
}

@Composable
internal fun BackupScreen(
    state: BackupUiState,
    onOpenMenu: () -> Unit,
    onBackUp: () -> Unit,
    onRestore: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Dimens.ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(Dimens.ItemSpacing),
    ) {
        Spacer(Modifier.height(0.dp))
        MenuButton(onClick = onOpenMenu)
        Column {
            Text(stringResource(R.string.backup_title), style = MaterialTheme.typography.headlineLarge)
            Text(stringResource(R.string.backup_subtitle), style = MaterialTheme.typography.titleMedium)
        }

        StatusCard(state)
        state.message?.let { MessageCard(it) }

        val busy = state.working != null || state.isChecking
        if (state.working != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(modifier = Modifier.size(Dimens.IconSize))
                Spacer(Modifier.width(12.dp))
                Text(
                    stringResource(
                        if (state.working == BackupAction.BackUp) R.string.backup_working_backup else R.string.backup_working_restore,
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
        BigButton(text = stringResource(R.string.backup_now), onClick = onBackUp, enabled = !busy)
        BigButton(text = stringResource(R.string.backup_restore), onClick = onRestore, enabled = !busy, primary = false)

        Text(
            stringResource(R.string.backup_privacy),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Dimens.ItemSpacing))
    }
}

@Composable
private fun StatusCard(state: BackupUiState) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(Dimens.ScreenPadding), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            when {
                state.isChecking -> Text(stringResource(R.string.backup_checking), style = MaterialTheme.typography.bodyLarge)
                !state.isConnected -> Text(stringResource(R.string.backup_not_connected), style = MaterialTheme.typography.bodyLarge)
                else -> {
                    Text(
                        state.accountName?.let { stringResource(R.string.backup_account, it) }
                            ?: stringResource(R.string.backup_account_unknown),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Text(
                        state.lastBackupAt?.let { stringResource(R.string.backup_last, formatDateTime(it)) }
                            ?: stringResource(R.string.backup_none_yet),
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }
        }
    }
}

@Composable
private fun MessageCard(message: BackupMessage) {
    val isGood = message is BackupMessage.BackedUp || message is BackupMessage.Restored
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isGood) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer,
            contentColor = if (isGood) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer,
        ),
    ) {
        Text(messageText(message), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(Dimens.ScreenPadding))
    }
}

@Composable
private fun messageText(message: BackupMessage): String = when (message) {
    is BackupMessage.BackedUp -> with(message.summary) { stringResource(R.string.backup_done, reminders, notes, specialDays) }
    is BackupMessage.Restored -> with(message.summary) { stringResource(R.string.backup_restored, reminders, notes, specialDays) }
    BackupMessage.NothingToBackUp -> stringResource(R.string.backup_nothing_to_back_up)
    BackupMessage.NoBackupFound -> stringResource(R.string.backup_no_backup_found)
    BackupMessage.NoInternet -> stringResource(R.string.backup_error_no_internet)
    BackupMessage.StorageFull -> stringResource(R.string.backup_error_storage_full)
    BackupMessage.Declined -> stringResource(R.string.backup_error_declined)
    BackupMessage.Unavailable -> stringResource(R.string.backup_error_unavailable)
    BackupMessage.NewerApp -> stringResource(R.string.backup_error_newer_app)
    BackupMessage.Unreadable -> stringResource(R.string.backup_error_unreadable)
    BackupMessage.Unknown -> stringResource(R.string.backup_error_unknown)
}

private fun formatDateTime(instant: Instant): String {
    val locale = Locale.getDefault()
    return instant.atZone(ZoneId.systemDefault()).format(
        DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, "dMMMMyyyyjmm"), locale),
    )
}
