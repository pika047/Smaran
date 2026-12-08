package com.smaran.feature.upcoming

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smaran.core.domain.usecase.ObserveUpcomingNotesUseCase
import com.smaran.core.domain.usecase.SetNoteDoneUseCase
import com.smaran.core.model.Note
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class UpcomingUiState(
    val days: Map<LocalDate, List<Note>> = emptyMap(),
    val isLoading: Boolean = true,
)

@HiltViewModel
class UpcomingViewModel @Inject constructor(
    observeUpcomingNotes: ObserveUpcomingNotesUseCase,
    private val setNoteDone: SetNoteDoneUseCase,
) : ViewModel() {

    val uiState: StateFlow<UpcomingUiState> = observeUpcomingNotes()
        .map { UpcomingUiState(days = it, isLoading = false) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UpcomingUiState())

    fun setDone(id: Long, done: Boolean) {
        viewModelScope.launch { setNoteDone(id, done) }
    }
}
