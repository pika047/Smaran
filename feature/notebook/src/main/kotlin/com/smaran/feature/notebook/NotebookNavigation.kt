package com.smaran.feature.notebook

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument

const val NOTEBOOK_ROUTE = "notebook"
internal const val NOTE_ID_ARG = "noteId"
private const val NEW_NOTE = -1L

/** The editor route pattern, so the app can tell when the editor is open. */
const val NOTEBOOK_EDIT_ROUTE = "notebook/edit?$NOTE_ID_ARG={$NOTE_ID_ARG}"

/** Route to write a new note, or to open [id] for reading and changing. */
fun notebookEditRoute(id: Long? = null): String = "notebook/edit?$NOTE_ID_ARG=${id ?: NEW_NOTE}"

internal fun Long.asNoteIdOrNull(): Long? = takeIf { it != NEW_NOTE }

fun NavGraphBuilder.notebookScreen(onOpenMenu: () -> Unit, onOpenNote: (id: Long?) -> Unit) {
    composable(NOTEBOOK_ROUTE) {
        NotebookRoute(onOpenMenu = onOpenMenu, onOpenNote = onOpenNote)
    }
}

fun NavGraphBuilder.notebookEditScreen(onFinished: () -> Unit) {
    composable(
        NOTEBOOK_EDIT_ROUTE,
        arguments = listOf(navArgument(NOTE_ID_ARG) { type = NavType.LongType; defaultValue = NEW_NOTE }),
    ) {
        NotebookEditRoute(onFinished = onFinished)
    }
}
