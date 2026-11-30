package com.smaran.feature.notebook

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
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smaran.core.model.NotebookNote
import com.smaran.core.ui.component.BigButton
import com.smaran.core.ui.component.MenuButton
import com.smaran.core.ui.theme.Dimens
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
internal fun NotebookRoute(
    onOpenMenu: () -> Unit,
    onOpenNote: (id: Long?) -> Unit,
    viewModel: NotebookViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    NotebookScreen(state, onOpenMenu, onOpenNote)
}

@Composable
internal fun NotebookScreen(
    state: NotebookUiState,
    onOpenMenu: () -> Unit,
    onOpenNote: (id: Long?) -> Unit,
) {
    Scaffold(
        bottomBar = {
            BigButton(
                text = stringResource(R.string.notebook_new),
                onClick = { onOpenNote(null) },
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
            Text(stringResource(R.string.notebook_title), style = MaterialTheme.typography.headlineLarge)
            Text(stringResource(R.string.notebook_subtitle), style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(Dimens.ItemSpacing))

            when {
                state.isLoading -> Unit
                state.notes.isEmpty() -> Text(
                    stringResource(R.string.notebook_empty),
                    style = MaterialTheme.typography.bodyLarge,
                )
                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(Dimens.ItemSpacing),
                    contentPadding = PaddingValues(bottom = Dimens.ItemSpacing),
                ) {
                    items(state.notes, key = { it.id }) { note ->
                        NotebookCard(note, onClick = { onOpenNote(note.id) })
                    }
                }
            }
        }
    }
}

/** The first few lines of a note and when it was last changed. Tap to open it. */
@Composable
private fun NotebookCard(note: NotebookNote, onClick: () -> Unit) {
    val locale = Locale.getDefault()
    val dateText = note.updatedAt.atZone(ZoneId.systemDefault()).format(
        DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, "dMMMMyyyy"), locale),
    )
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(Dimens.ScreenPadding)) {
            Text(
                note.text,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = PREVIEW_LINES,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(R.string.notebook_changed_on, dateText),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private const val PREVIEW_LINES = 4
