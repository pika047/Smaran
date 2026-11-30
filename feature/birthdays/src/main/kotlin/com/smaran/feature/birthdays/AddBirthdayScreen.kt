package com.smaran.feature.birthdays

import android.Manifest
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
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smaran.core.ui.component.BigButton
import com.smaran.core.ui.theme.Dimens
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

@Composable
internal fun AddBirthdayRoute(
    onFinished: () -> Unit,
    viewModel: AddBirthdayViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.isSaved) {
        if (state.isSaved) onFinished()
    }

    // Calendar permission is asked on the first save. Whatever the answer, the birthday is saved
    // in the app; if the answer is no, the Birthdays page says it is not in the phone calendar.
    val calendarPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { viewModel.save() }
    val onSave: () -> Unit = {
        if (viewModel.validate()) {
            calendarPermission.launch(arrayOf(Manifest.permission.READ_CALENDAR, Manifest.permission.WRITE_CALENDAR))
        }
    }

    AddBirthdayScreen(
        state = state,
        today = viewModel.today,
        onNameChange = viewModel::onNameChange,
        onDateChosen = viewModel::onDateChosen,
        onYearUnknownChange = viewModel::onYearUnknownChange,
        onSave = onSave,
        onCancel = onFinished,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AddBirthdayScreen(
    state: AddBirthdayUiState,
    today: LocalDate,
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
            Text(stringResource(R.string.add_birthday_title), style = MaterialTheme.typography.headlineLarge)

            OutlinedTextField(
                value = state.name,
                onValueChange = onNameChange,
                label = { Text(stringResource(R.string.add_birthday_name_label)) },
                textStyle = MaterialTheme.typography.bodyLarge,
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                isError = state.error is AddBirthdayError.EmptyName || state.error is AddBirthdayError.NameTooLong,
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
                text = dateLabel?.let { stringResource(R.string.add_birthday_date_chosen, it) }
                    ?: stringResource(R.string.add_birthday_pick_date),
                onClick = { showDatePicker = true },
                icon = Icons.Filled.DateRange,
                primary = state.date == null,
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
                    stringResource(R.string.add_birthday_year_unknown),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(start = 12.dp),
                )
            }

            state.error?.let {
                Text(it.message(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyLarge)
            }

            BigButton(
                text = stringResource(R.string.add_birthday_save),
                onClick = onSave,
                icon = Icons.Filled.Check,
                enabled = !state.isSaving,
            )
            BigButton(
                text = stringResource(R.string.add_birthday_cancel),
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
                }) { Text(stringResource(R.string.add_birthday_ok)) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text(stringResource(R.string.add_birthday_cancel)) }
            },
        ) {
            DatePicker(state = pickerState)
        }
    }
}

private const val MAX_AGE_YEARS = 120

private fun bestPattern(skeleton: String): String =
    DateFormat.getBestDateTimePattern(Locale.getDefault(), skeleton)

@Composable
private fun AddBirthdayError.message(): String = when (this) {
    AddBirthdayError.EmptyName -> stringResource(R.string.add_birthday_error_name)
    is AddBirthdayError.NameTooLong -> stringResource(R.string.add_birthday_error_name_long, maxLength)
    AddBirthdayError.NoDate -> stringResource(R.string.add_birthday_error_date)
    AddBirthdayError.InFuture -> stringResource(R.string.add_birthday_error_future)
}
