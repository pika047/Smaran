package com.smaran.feature.today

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
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smaran.core.ui.component.BigButton
import com.smaran.core.ui.component.MenuButton
import com.smaran.core.ui.component.NoteCard
import com.smaran.core.ui.theme.Dimens
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
internal fun TodayRoute(
    onOpenMenu: () -> Unit,
    onAddNote: () -> Unit,
    viewModel: TodayViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LifecycleResumeEffect(Unit) {
        viewModel.refreshPermissions()
        onPauseOrDispose { }
    }
    TodayScreen(state = state, onOpenMenu = onOpenMenu, onAddNote = onAddNote, onDoneChange = viewModel::setDone)
}

@Composable
internal fun TodayScreen(
    state: TodayUiState,
    onOpenMenu: () -> Unit,
    onAddNote: () -> Unit,
    onDoneChange: (id: Long, done: Boolean) -> Unit,
) {
    // Locale-aware, so the date reads naturally once more languages are added.
    val dateText = state.date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL))

    Scaffold(
        bottomBar = {
            BigButton(
                text = stringResource(R.string.today_add_note),
                onClick = onAddNote,
                icon = Icons.Filled.Add,
                // Scaffold's bottom bar slot does not avoid the system navigation bar by itself.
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
            Text(stringResource(R.string.today_title), style = MaterialTheme.typography.headlineLarge)
            Text(dateText, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(Dimens.ItemSpacing))

            state.warning?.let { warning ->
                ReminderWarningBanner(warning)
                Spacer(Modifier.height(Dimens.ItemSpacing))
            }

            if (state.birthdays.isNotEmpty()) {
                TodaysBirthdaysCard(state.birthdays.map { it.name })
                Spacer(Modifier.height(Dimens.ItemSpacing))
            }

            when {
                state.isLoading -> Unit
                state.notes.isEmpty() && state.birthdays.isEmpty() -> Text(
                    stringResource(R.string.today_empty),
                    style = MaterialTheme.typography.bodyLarge,
                )
                state.notes.isEmpty() -> Unit
                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(Dimens.ItemSpacing),
                    contentPadding = PaddingValues(bottom = Dimens.ItemSpacing),
                ) {
                    items(state.notes, key = { it.id }) { note ->
                        NoteCard(note = note, onDoneChange = onDoneChange)
                    }
                }
            }
        }
    }
}
