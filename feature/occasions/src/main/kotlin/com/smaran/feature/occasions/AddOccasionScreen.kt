package com.smaran.feature.occasions

import android.Manifest
import android.os.Build
import android.text.format.DateFormat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smaran.core.model.OccasionKind
import com.smaran.core.ui.component.BigButton
import com.smaran.core.ui.theme.Dimens
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

@Composable
internal fun AddOccasionRoute(
    onFinished: () -> Unit,
    viewModel: AddOccasionViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.isSaved) {
        if (state.isSaved) onFinished()
    }

    // Calendar (and, on Android 13+, notification) permission is asked on the first save.
    // Whatever the answers, the day is saved in the app; without calendar permission its card
    // says it is not in the phone calendar, and without notifications Today shows a banner.
    val permissions = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { viewModel.save() }
    val onSave: () -> Unit = {
        if (viewModel.validate()) permissions.launch(SAVE_PERMISSIONS)
    }

    AddOccasionScreen(
        state = state,
        today = viewModel.today,
        onKindChange = viewModel::onKindChange,
        onNameChange = viewModel::onNameChange,
        onDateChosen = viewModel::onDateChosen,
        onYearUnknownChange = viewModel::onYearUnknownChange,
        onSave = onSave,
        onCancel = onFinished,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AddOccasionScreen(
    state: AddOccasionUiState,
    today: LocalDate,
    onKindChange: (OccasionKind) -> Unit,
    onNameChange: (String) -> Unit,
    onDateChosen: (LocalDate) -> Unit,
    onYearUnknownChange: (Boolean) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
) {
    var showDatePicker by rememberSaveable { mutableStateOf(false) }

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
            Text(stringResource(R.string.add_occasion_title), style = MaterialTheme.typography.headlineLarge)

            Text(stringResource(R.string.add_occasion_kind_question), style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                OccasionKind.entries.forEach { kind ->
                    val selected = state.kind == kind
                    BigButton(
                        text = stringResource(kind.label()),
                        onClick = { onKindChange(kind) },
                        icon = if (selected) Icons.Filled.Check else null,
                        primary = selected,
                        modifier = Modifier
                            .weight(1f)
                            .semantics { this.selected = selected },
                    )
                }
            }

            OutlinedTextField(
                value = state.name,
                onValueChange = onNameChange,
                label = { Text(stringResource(state.kind.nameLabel())) },
                textStyle = MaterialTheme.typography.bodyLarge,
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                isError = state.error is AddOccasionError.EmptyName || state.error is AddOccasionError.NameTooLong,
                modifier = Modifier.fillMaxWidth(),
            )

            val dateLabel = state.date?.let { date ->
                if (state.yearUnknown) {
                    date.format(DateTimeFormatter.ofPattern(bestPattern("dMMMM")))
                } else {
                    date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG))
                }
            }
            BigButton(
                text = dateLabel?.let { stringResource(R.string.add_occasion_date_chosen, it) }
                    ?: stringResource(R.string.add_occasion_pick_date),
                onClick = { showDatePicker = true },
                icon = Icons.Filled.DateRange,
                primary = false,
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = Dimens.MinTouchTarget)
                    .toggleable(
                        value = state.yearUnknown,
                        role = Role.Checkbox,
                        onValueChange = onYearUnknownChange,
                    ),
            ) {
                Checkbox(checked = state.yearUnknown, onCheckedChange = null)
                Text(
                    stringResource(R.string.add_occasion_year_unknown),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(start = 12.dp),
                )
            }

            state.error?.let {
                Text(it.message(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyLarge)
            }

            BigButton(
                text = stringResource(R.string.add_occasion_save),
                onClick = onSave,
                icon = Icons.Filled.Check,
                enabled = !state.isSaving,
            )
            BigButton(
                text = stringResource(R.string.add_occasion_cancel),
                onClick = onCancel,
                icon = Icons.Filled.Close,
                primary = false,
            )
        }
    }

    if (showDatePicker) {
        val todayUtcMillis = today.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val initialMillis = state.date?.atStartOfDay(ZoneOffset.UTC)?.toInstant()?.toEpochMilli()
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialMillis,
            initialDisplayedMonthMillis = initialMillis ?: todayUtcMillis,
            yearRange = (today.year - MAX_AGE_YEARS)..today.year,
            selectableDates = remember(todayUtcMillis) {
                object : SelectableDates {
                    override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis <= todayUtcMillis
                    override fun isSelectableYear(year: Int) = year <= today.year
                }
            },
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    showDatePicker = false
                    pickerState.selectedDateMillis?.let { millis ->
                        // The picker reports midnight UTC for the chosen day.
                        onDateChosen(Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate())
                    }
                }) { Text(stringResource(R.string.add_occasion_ok)) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text(stringResource(R.string.add_occasion_cancel)) }
            },
        ) {
            DatePicker(state = pickerState)
        }
    }
}

private const val MAX_AGE_YEARS = 120

private val SAVE_PERMISSIONS: Array<String> = buildList {
    add(Manifest.permission.READ_CALENDAR)
    add(Manifest.permission.WRITE_CALENDAR)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) add(Manifest.permission.POST_NOTIFICATIONS)
}.toTypedArray()

private fun OccasionKind.label(): Int = when (this) {
    OccasionKind.Birthday -> R.string.add_occasion_kind_birthday
    OccasionKind.Anniversary -> R.string.add_occasion_kind_anniversary
}

private fun OccasionKind.nameLabel(): Int = when (this) {
    OccasionKind.Birthday -> R.string.add_occasion_name_birthday
    OccasionKind.Anniversary -> R.string.add_occasion_name_anniversary
}

private fun bestPattern(skeleton: String): String =
    DateFormat.getBestDateTimePattern(Locale.getDefault(), skeleton)

@Composable
private fun AddOccasionError.message(): String = when (this) {
    AddOccasionError.EmptyName -> stringResource(R.string.add_occasion_error_name)
    is AddOccasionError.NameTooLong -> stringResource(R.string.add_occasion_error_name_long, maxLength)
    AddOccasionError.NoDate -> stringResource(R.string.add_occasion_error_date)
    AddOccasionError.InFuture -> stringResource(R.string.add_occasion_error_future)
}
