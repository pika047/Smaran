package com.smaran.core.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.TimePickerLayoutType
import androidx.compose.material3.Typography
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.smaran.core.ui.R
import com.smaran.core.ui.theme.Dimens
import java.time.LocalTime

/**
 * The standard clock-dial time picker, given room to breathe:
 * - its own dialog (not squeezed into an AlertDialog's text slot),
 * - the vertical layout, so AM and PM sit side by side under the time with full-width spacing,
 * - Material's default text sizes inside the picker only, because the picker's parts have
 *   fixed sizes and the app's larger fonts crowded the AM/PM boxes,
 * - large OK / Cancel buttons and the app's colours.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimeChooserDialog(
    initial: LocalTime,
    is24Hour: Boolean,
    onConfirm: (LocalTime) -> Unit,
    onDismiss: () -> Unit,
) {
    val state = rememberTimePickerState(
        initialHour = initial.hour,
        initialMinute = initial.minute,
        is24Hour = is24Hour,
    )
    val colors = MaterialTheme.colorScheme

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = colors.surface,
            tonalElevation = 6.dp,
            modifier = Modifier.padding(horizontal = Dimens.ScreenPadding),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Dimens.ItemSpacing),
            ) {
                Text(
                    stringResource(R.string.ui_time_title),
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.fillMaxWidth(),
                )

                MaterialTheme(typography = Typography()) {
                    TimePicker(
                        state = state,
                        layoutType = TimePickerLayoutType.Vertical,
                        colors = TimePickerDefaults.colors(
                            clockDialColor = colors.surfaceVariant,
                            selectorColor = colors.primary,
                            periodSelectorBorderColor = colors.outline,
                            periodSelectorSelectedContainerColor = colors.primary,
                            periodSelectorSelectedContentColor = colors.onPrimary,
                            periodSelectorUnselectedContainerColor = colors.surface,
                            periodSelectorUnselectedContentColor = colors.onSurface,
                            timeSelectorSelectedContainerColor = colors.primaryContainer,
                            timeSelectorSelectedContentColor = colors.onPrimaryContainer,
                            timeSelectorUnselectedContainerColor = colors.surfaceVariant,
                            timeSelectorUnselectedContentColor = colors.onSurfaceVariant,
                        ),
                    )
                }

                BigButton(
                    text = stringResource(R.string.ui_ok),
                    onClick = { onConfirm(LocalTime.of(state.hour, state.minute)) },
                )
                BigButton(text = stringResource(R.string.ui_cancel), onClick = onDismiss, primary = false)
            }
        }
    }
}
