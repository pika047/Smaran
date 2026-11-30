package com.smaran.feature.notebook

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smaran.core.ui.component.BigButton
import com.smaran.core.ui.theme.Dimens

@Composable
internal fun NotebookEditRoute(
    onFinished: () -> Unit,
    viewModel: NotebookEditViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.isFinished) {
        if (state.isFinished) onFinished()
    }
    NotebookEditScreen(
        state = state,
        onTextChange = viewModel::onTextChange,
        onSave = viewModel::save,
        onDelete = viewModel::delete,
        onCancel = onFinished,
    )
}

@Composable
internal fun NotebookEditScreen(
    state: NotebookEditUiState,
    onTextChange: (String) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    onCancel: () -> Unit,
) {
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    BackHandler(onBack = onCancel)

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(Dimens.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(Dimens.ItemSpacing),
        ) {
            Text(
                stringResource(if (state.id == null) R.string.notebook_edit_new_title else R.string.notebook_edit_title),
                style = MaterialTheme.typography.headlineLarge,
            )
            OutlinedTextField(
                value = state.text,
                onValueChange = onTextChange,
                label = { Text(stringResource(R.string.notebook_edit_field_label)) },
                textStyle = MaterialTheme.typography.bodyLarge,
                minLines = 8,
                enabled = !state.isLoading,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                isError = state.error != null,
                supportingText = state.error?.let { error -> { Text(error.message()) } },
                modifier = Modifier.fillMaxWidth(),
            )
            BigButton(
                text = stringResource(R.string.notebook_edit_save),
                onClick = onSave,
                icon = Icons.Filled.Check,
                enabled = !state.isSaving && !state.isLoading,
            )
            BigButton(
                text = stringResource(R.string.notebook_edit_cancel),
                onClick = onCancel,
                icon = Icons.Filled.Close,
                primary = false,
            )
            if (state.id != null) {
                BigButton(
                    text = stringResource(R.string.notebook_edit_delete),
                    onClick = { confirmDelete = true },
                    icon = Icons.Filled.Delete,
                    primary = false,
                )
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(R.string.notebook_delete_title)) },
            text = { Text(stringResource(R.string.notebook_delete_text), style = MaterialTheme.typography.bodyLarge) },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    onDelete()
                }) { Text(stringResource(R.string.notebook_delete_confirm), style = MaterialTheme.typography.labelLarge) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) {
                    Text(stringResource(R.string.notebook_delete_keep), style = MaterialTheme.typography.labelLarge)
                }
            },
        )
    }
}

@Composable
private fun NotebookEditError.message(): String = when (this) {
    NotebookEditError.Empty -> stringResource(R.string.notebook_edit_error_empty)
    is NotebookEditError.TooLong -> stringResource(R.string.notebook_edit_error_too_long, maxLength)
}
