package com.smaran.feature.notebook

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smaran.core.domain.notebook.DeleteNotebookNoteUseCase
import com.smaran.core.domain.notebook.GetNotebookNoteUseCase
import com.smaran.core.domain.notebook.SaveNotebookNoteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NotebookEditUiState(
    /** Null while writing a new note. */
    val id: Long? = null,
    val text: String = "",
    val isLoading: Boolean = false,
    val error: NotebookEditError? = null,
    val isSaving: Boolean = false,
    val isFinished: Boolean = false,
)

sealed interface NotebookEditError {
    data object Empty : NotebookEditError
    data class TooLong(val maxLength: Int) : NotebookEditError
}

@HiltViewModel
class NotebookEditViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getNote: GetNotebookNoteUseCase,
    private val saveNote: SaveNotebookNoteUseCase,
    private val deleteNote: DeleteNotebookNoteUseCase,
) : ViewModel() {

    private val noteId: Long? = savedStateHandle.get<Long>(NOTE_ID_ARG)?.asNoteIdOrNull()

    private val _uiState = MutableStateFlow(NotebookEditUiState(id = noteId, isLoading = noteId != null))
    val uiState: StateFlow<NotebookEditUiState> = _uiState.asStateFlow()

    init {
        if (noteId != null) {
            viewModelScope.launch {
                val note = getNote(noteId)
                _uiState.update {
                    if (note == null) it.copy(isLoading = false, isFinished = true)
                    else it.copy(text = note.text, isLoading = false)
                }
            }
        }
    }

    fun onTextChange(text: String) {
        _uiState.update { it.copy(text = text, error = null) }
    }

    fun save() {
        val state = _uiState.value
        if (state.isSaving || state.isLoading) return
        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            val error = when (val result = saveNote(state.id, state.text)) {
                is SaveNotebookNoteUseCase.Result.Saved -> null
                SaveNotebookNoteUseCase.Result.Empty -> NotebookEditError.Empty
                is SaveNotebookNoteUseCase.Result.TooLong -> NotebookEditError.TooLong(result.maxLength)
            }
            _uiState.update {
                if (error == null) it.copy(isSaving = false, isFinished = true) else it.copy(isSaving = false, error = error)
            }
        }
    }

    fun delete() {
        val id = _uiState.value.id ?: return
        viewModelScope.launch {
            deleteNote(id)
            _uiState.update { it.copy(isFinished = true) }
        }
    }
}
