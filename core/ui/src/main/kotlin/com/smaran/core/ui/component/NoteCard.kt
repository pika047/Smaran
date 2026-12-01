package com.smaran.core.ui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.smaran.core.model.Note
import com.smaran.core.ui.R
import com.smaran.core.ui.theme.Dimens
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/** One note with its reminder time and a large Done / Undo button. Shared by every list screen. */
@Composable
fun NoteCard(
    note: Note,
    onDoneChange: (id: Long, done: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val doneState = stringResource(R.string.ui_note_done_state)
    Card(
        modifier = modifier
            .fillMaxWidth()
            .semantics { if (note.isDone) stateDescription = doneState },
    ) {
        Column(Modifier.padding(Dimens.ScreenPadding)) {
            Text(
                text = note.text,
                style = MaterialTheme.typography.bodyLarge,
                textDecoration = if (note.isDone) TextDecoration.LineThrough else null,
                color = if (note.isDone) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
            )
            note.remindAt?.let { time ->
                val timeText = time.format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT))
                Text(
                    stringResource(R.string.ui_remind_at, timeText),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Spacer(Modifier.height(12.dp))
            BigButton(
                text = stringResource(if (note.isDone) R.string.ui_undo_done else R.string.ui_mark_done),
                onClick = { onDoneChange(note.id, !note.isDone) },
                icon = if (note.isDone) Icons.Filled.Refresh else Icons.Filled.Check,
                primary = !note.isDone,
            )
        }
    }
}
