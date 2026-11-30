package com.smaran.feature.occasions

import android.text.format.DateFormat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smaran.core.domain.occasion.UpcomingOccasion
import com.smaran.core.model.OccasionKind
import com.smaran.core.ui.component.BigButton
import com.smaran.core.ui.component.MenuButton
import com.smaran.core.ui.theme.Dimens
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
internal fun OccasionsRoute(
    onOpenMenu: () -> Unit,
    onAddOccasion: () -> Unit,
    viewModel: OccasionsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    OccasionsScreen(state, onOpenMenu, onAddOccasion, viewModel::delete)
}

@Composable
internal fun OccasionsScreen(
    state: OccasionsUiState,
    onOpenMenu: () -> Unit,
    onAddOccasion: () -> Unit,
    onDelete: (id: Long) -> Unit,
) {
    // Id of the occasion waiting for "Are you sure?"; survives rotation.
    var confirmDeleteId by rememberSaveable { mutableStateOf<Long?>(null) }

    Scaffold(
        bottomBar = {
            BigButton(
                text = stringResource(R.string.occasions_add),
                onClick = onAddOccasion,
                icon = Icons.Filled.Add,
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(Dimens.ScreenPadding),
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = Dimens.ScreenPadding),
        ) {
            Spacer(Modifier.height(Dimens.ItemSpacing))
            MenuButton(onClick = onOpenMenu)
            Spacer(Modifier.height(Dimens.ItemSpacing))
            Text(stringResource(R.string.occasions_title), style = MaterialTheme.typography.headlineLarge)
            Text(stringResource(R.string.occasions_subtitle), style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(Dimens.ItemSpacing))

            when {
                state.isLoading -> Unit
                state.occasions.isEmpty() -> Text(
                    stringResource(R.string.occasions_empty),
                    style = MaterialTheme.typography.bodyLarge,
                )
                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(Dimens.ItemSpacing),
                    contentPadding = PaddingValues(bottom = Dimens.ItemSpacing),
                ) {
                    items(state.occasions, key = { it.occasion.id }) { upcoming ->
                        OccasionCard(upcoming, onDelete = { confirmDeleteId = upcoming.occasion.id })
                    }
                }
            }
        }
    }

    val pending = state.occasions.firstOrNull { it.occasion.id == confirmDeleteId }
    if (pending != null) {
        AlertDialog(
            onDismissRequest = { confirmDeleteId = null },
            title = { Text(stringResource(R.string.occasions_delete_title, occasionTitle(pending.occasion.kind, pending.occasion.name))) },
            text = { Text(stringResource(R.string.occasions_delete_text), style = MaterialTheme.typography.bodyLarge) },
            confirmButton = {
                TextButton(onClick = {
                    onDelete(pending.occasion.id)
                    confirmDeleteId = null
                }) { Text(stringResource(R.string.occasions_delete_confirm), style = MaterialTheme.typography.labelLarge) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDeleteId = null }) {
                    Text(stringResource(R.string.occasions_delete_keep), style = MaterialTheme.typography.labelLarge)
                }
            },
        )
    }
}

@Composable
private fun OccasionCard(upcoming: UpcomingOccasion, onDelete: () -> Unit) {
    val occasion = upcoming.occasion
    val isToday = upcoming.daysAway == 0L
    // "3 December", in the order and language the phone uses.
    val locale = Locale.getDefault()
    val dateText = upcoming.nextDate.format(
        DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, "dMMMM"), locale),
    )
    val whenText = when (upcoming.daysAway) {
        0L -> stringResource(R.string.occasions_today)
        1L -> stringResource(R.string.occasions_tomorrow)
        else -> pluralStringResource(R.plurals.occasions_in_days, upcoming.daysAway.toInt(), upcoming.daysAway.toInt())
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = if (isToday) {
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        } else {
            CardDefaults.cardColors()
        },
    ) {
        Column(Modifier.padding(Dimens.ScreenPadding)) {
            Text(occasionTitle(occasion.kind, occasion.name), style = MaterialTheme.typography.titleLarge)
            Text(stringResource(R.string.occasions_date_line, dateText, whenText), style = MaterialTheme.typography.bodyLarge)
            occasion.year?.let { firstYear ->
                val years = upcoming.nextDate.year - firstYear
                Text(
                    when (occasion.kind) {
                        OccasionKind.Birthday -> stringResource(R.string.occasions_turns, years)
                        OccasionKind.Anniversary -> pluralStringResource(R.plurals.occasions_years_together, years, years)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            if (occasion.calendarEventId == null) {
                Text(
                    stringResource(R.string.occasions_not_in_calendar),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Spacer(Modifier.height(12.dp))
            BigButton(
                text = stringResource(R.string.occasions_delete),
                onClick = onDelete,
                icon = Icons.Filled.Delete,
                primary = false,
            )
        }
    }
}

/** "Ravi's birthday" or "Ravi and Sita's anniversary". */
@Composable
internal fun occasionTitle(kind: OccasionKind, name: String): String = when (kind) {
    OccasionKind.Birthday -> stringResource(R.string.occasion_title_birthday, name)
    OccasionKind.Anniversary -> stringResource(R.string.occasion_title_anniversary, name)
}
