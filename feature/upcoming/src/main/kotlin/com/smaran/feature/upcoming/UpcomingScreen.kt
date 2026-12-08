package com.smaran.feature.upcoming

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smaran.core.ui.component.BigButton
import com.smaran.core.ui.component.MenuButton
import com.smaran.core.ui.component.NoteCard
import com.smaran.core.ui.theme.Dimens
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
internal fun UpcomingRoute(
    onOpenMenu: () -> Unit,
    onAddNote: () -> Unit,
    viewModel: UpcomingViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    UpcomingScreen(state, onOpenMenu, onAddNote, viewModel::setDone)
}

@Composable
internal fun UpcomingScreen(
    state: UpcomingUiState,
    onOpenMenu: () -> Unit,
    onAddNote: () -> Unit,
    onDoneChange: (id: Long, done: Boolean) -> Unit,
) {
    val dayFormat = DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL)
    Scaffold(
        bottomBar = {
            BigButton(
                text = stringResource(R.string.upcoming_add_note),
                onClick = onAddNote,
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
            Text(stringResource(R.string.upcoming_title), style = MaterialTheme.typography.headlineLarge)
            Text(stringResource(R.string.upcoming_subtitle), style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(Dimens.ItemSpacing))

            when {
                state.isLoading -> Unit
                state.days.isEmpty() -> Text(
                    stringResource(R.string.upcoming_empty),
                    style = MaterialTheme.typography.bodyLarge,
                )
                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(Dimens.ItemSpacing),
                    contentPadding = PaddingValues(bottom = Dimens.ItemSpacing),
                ) {
                    state.days.forEach { (day, notes) ->
                        item(key = "day-$day") {
                            Text(
                                day.format(dayFormat),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .padding(top = 8.dp)
                                    .semantics { heading() },
                            )
                        }
                        items(notes, key = { it.id }) { note ->
                            NoteCard(note = note, onDoneChange = onDoneChange)
                        }
                    }
                }
            }
        }
    }
}
