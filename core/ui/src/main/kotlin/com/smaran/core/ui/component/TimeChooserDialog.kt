package com.smaran.core.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.smaran.core.ui.R
import com.smaran.core.ui.theme.Dimens
import java.time.LocalTime

/**
 * A time chooser made of large buttons instead of a clock dial:
 * hour and minute each have big up/down arrows, and AM / PM are two full-size buttons.
 * Minutes move in steps of 5. Follows the phone's 12/24-hour setting.
 */
@Composable
fun TimeChooserDialog(
    initial: LocalTime,
    is24Hour: Boolean,
    onConfirm: (LocalTime) -> Unit,
    onDismiss: () -> Unit,
) {
    var hour by rememberSaveable { mutableIntStateOf(initial.hour) }
    var minute by rememberSaveable { mutableIntStateOf(initial.minute / MINUTE_STEP * MINUTE_STEP) }
    val isPm = hour >= 12

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(Dimens.ItemSpacing),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(stringResource(R.string.ui_time_title), style = MaterialTheme.typography.headlineMedium)

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    val shownHour = if (is24Hour) hour else (hour % 12).let { if (it == 0) 12 else it }
                    Stepper(
                        value = if (is24Hour) "%02d".format(shownHour) else shownHour.toString(),
                        label = stringResource(R.string.ui_hour),
                        upDescription = stringResource(R.string.ui_later_hour),
                        downDescription = stringResource(R.string.ui_earlier_hour),
                        onUp = { hour = if (is24Hour) (hour + 1) % 24 else stepHour12(hour, +1) },
                        onDown = { hour = if (is24Hour) (hour + 23) % 24 else stepHour12(hour, -1) },
                    )
                    Text(":", style = MaterialTheme.typography.displayMedium)
                    Stepper(
                        value = "%02d".format(minute),
                        label = stringResource(R.string.ui_minute),
                        upDescription = stringResource(R.string.ui_later_minute),
                        downDescription = stringResource(R.string.ui_earlier_minute),
                        onUp = { minute = (minute + MINUTE_STEP) % 60 },
                        onDown = { minute = (minute + 60 - MINUTE_STEP) % 60 },
                    )
                }

                if (!is24Hour) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        PeriodButton(stringResource(R.string.ui_am), selected = !isPm, Modifier.weight(1f)) {
                            if (isPm) hour -= 12
                        }
                        PeriodButton(stringResource(R.string.ui_pm), selected = isPm, Modifier.weight(1f)) {
                            if (!isPm) hour += 12
                        }
                    }
                }

                BigButton(
                    text = stringResource(R.string.ui_ok),
                    onClick = { onConfirm(LocalTime.of(hour, minute)) },
                )
                BigButton(text = stringResource(R.string.ui_cancel), onClick = onDismiss, primary = false)
            }
        }
    }
}

@Composable
private fun Stepper(
    value: String,
    label: String,
    upDescription: String,
    downDescription: String,
    onUp: () -> Unit,
    onDown: () -> Unit,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        FilledTonalIconButton(onClick = onUp, modifier = Modifier.size(Dimens.MinTouchTarget)) {
            Icon(Icons.Filled.KeyboardArrowUp, contentDescription = upDescription, modifier = Modifier.size(40.dp))
        }
        Text(
            text = value,
            style = MaterialTheme.typography.displayMedium,
            modifier = Modifier
                .padding(vertical = 8.dp)
                .semantics { contentDescription = "$label $value" },
        )
        FilledTonalIconButton(onClick = onDown, modifier = Modifier.size(Dimens.MinTouchTarget)) {
            Icon(Icons.Filled.KeyboardArrowDown, contentDescription = downDescription, modifier = Modifier.size(40.dp))
        }
    }
}

@Composable
private fun PeriodButton(text: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val sized = modifier.heightIn(min = Dimens.MinTouchTarget)
    val label: @Composable () -> Unit = { Text(text, style = MaterialTheme.typography.labelLarge) }
    if (selected) Button(onClick = onClick, modifier = sized) { label() }
    else OutlinedButton(onClick = onClick, modifier = sized) { label() }
}

/** Moves the hour on a 12-hour face (… 11 → 12 → 1 …) without switching AM/PM. */
internal fun stepHour12(hour24: Int, delta: Int): Int {
    val pmOffset = if (hour24 >= 12) 12 else 0
    return ((hour24 % 12) + delta + 12) % 12 + pmOffset
}

private const val MINUTE_STEP = 5
