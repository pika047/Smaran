package com.smaran.feature.notebook

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smaran.core.domain.notebook.ObserveNotebookUseCase
import com.smaran.core.model.NotebookNote
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class NotebookUiState(
    val notes: List<NotebookNote> = emptyList(),
    val isLoading: Boolean = true,
)

@HiltViewModel
class NotebookViewModel @Inject constructor(
    observeNotebook: ObserveNotebookUseCase,
) : ViewModel() {
    val uiState: StateFlow<NotebookUiState> = observeNotebook()
        .map { NotebookUiState(notes = it, isLoading = false) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), NotebookUiState())
}
