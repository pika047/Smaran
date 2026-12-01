package com.smaran.feature.occasions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.smaran.core.ui.component.BigButton
import com.smaran.core.ui.theme.Dimens
import java.time.Month
import java.time.MonthDay
import java.time.format.TextStyle
import java.util.Locale

/**
 * Picks a day and month only, in two big steps: first the month, then the day.
 * There is no year, because special days are kept without one.
 */
@Composable
internal fun MonthDayChooserDialog(
    initial: MonthDay?,
    onConfirm: (MonthDay) -> Unit,
    onDismiss: () -> Unit,
) {
    // Month number while choosing the day; null while choosing the month. Survives rotation.
    var month by rememberSaveable { mutableStateOf<Int?>(null) }
    val locale = Locale.getDefault()

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = Dimens.ScreenPadding),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(Dimens.ScreenPadding),
                verticalArrangement = Arrangement.spacedBy(Dimens.ItemSpacing),
            ) {
                val chosenMonth = month
                if (chosenMonth == null) {
                    Text(stringResource(R.string.month_day_pick_month), style = MaterialTheme.typography.headlineSmall)
                    Grid(items = Month.entries, columns = MONTH_COLUMNS) { m ->
                        ChoiceButton(
                            text = m.getDisplayName(TextStyle.FULL_STANDALONE, locale),
                            selected = initial?.month == m,
                            onClick = { month = m.value },
                        )
                    }
                    BigButton(stringResource(R.string.add_occasion_cancel), onDismiss, primary = false)
                } else {
                    val m = Month.of(chosenMonth)
                    Text(
                        stringResource(R.string.month_day_pick_day, m.getDisplayName(TextStyle.FULL_STANDALONE, locale)),
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    // maxLength() is 29 for February, so 29 February can be chosen.
                    Grid(items = (1..m.maxLength()).toList(), columns = DAY_COLUMNS) { day ->
                        ChoiceButton(
                            text = day.toString(),
                            selected = initial?.month == m && initial.dayOfMonth == day,
                            onClick = { onConfirm(MonthDay.of(m, day)) },
                        )
                    }
                    BigButton(
                        stringResource(R.string.month_day_back),
                        { month = null },
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        primary = false,
                    )
                }
            }
        }
    }
}

/** Lays [items] out in rows of [columns] equal-width cells. */
@Composable
private fun <T> Grid(items: List<T>, columns: Int, cell: @Composable (T) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items.chunked(columns).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                row.forEach { item ->
                    Column(Modifier.weight(1f)) { cell(item) }
                }
                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun ChoiceButton(text: String, selected: Boolean, onClick: () -> Unit) {
    val modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = Dimens.MinTouchTarget)
    val label: @Composable () -> Unit = {
        Text(text, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
    }
    if (selected) {
        Button(onClick = onClick, modifier = modifier, contentPadding = CELL_PADDING) { label() }
    } else {
        OutlinedButton(onClick = onClick, modifier = modifier, contentPadding = CELL_PADDING) { label() }
    }
}

private const val MONTH_COLUMNS = 2
private const val DAY_COLUMNS = 5
private val CELL_PADDING = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
