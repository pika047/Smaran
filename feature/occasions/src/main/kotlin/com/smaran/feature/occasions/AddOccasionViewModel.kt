package com.smaran.feature.occasions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smaran.core.domain.occasion.AddOccasionUseCase
import com.smaran.core.model.OccasionKind
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate
import java.time.MonthDay
import javax.inject.Inject

data class AddOccasionUiState(
    val kind: OccasionKind = OccasionKind.Birthday,
    val name: String = "",
    val date: LocalDate? = null,
    /** Many people know the day but not the year; then no age is shown. */
    val yearUnknown: Boolean = false,
    val error: AddOccasionError? = null,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
)

sealed interface AddOccasionError {
    data object EmptyName : AddOccasionError
    data class NameTooLong(val maxLength: Int) : AddOccasionError
    data object NoDate : AddOccasionError
    data object InFuture : AddOccasionError
}

@HiltViewModel
class AddOccasionViewModel @Inject constructor(
    private val addOccasion: AddOccasionUseCase,
    private val clock: Clock,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddOccasionUiState())
    val uiState: StateFlow<AddOccasionUiState> = _uiState.asStateFlow()

    val today: LocalDate get() = LocalDate.now(clock)

    fun onNameChange(name: String) {
        _uiState.update { it.copy(name = name, error = null) }
    }

    fun onKindChange(kind: OccasionKind) {
        _uiState.update { it.copy(kind = kind) }
    }

    fun onDateChosen(date: LocalDate) {
        _uiState.update { it.copy(date = date, error = null) }
    }

    fun onYearUnknownChange(unknown: Boolean) {
        _uiState.update { it.copy(yearUnknown = unknown) }
    }

    /**
     * Checks what can be checked before asking for calendar permission, so the person is not
     * asked for permission and then shown an error.
     */
    fun validate(): Boolean {
        val state = _uiState.value
        val error = when {
            state.name.isBlank() -> AddOccasionError.EmptyName
            state.date == null -> AddOccasionError.NoDate
            else -> null
        }
        if (error != null) _uiState.update { it.copy(error = error) }
        return error == null
    }

    fun save() {
        val state = _uiState.value
        val date = state.date ?: return
        if (state.isSaving || state.isSaved) return
        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            val year = if (state.yearUnknown) null else date.year
            val error = when (val result = addOccasion(state.kind, state.name, MonthDay.from(date), year)) {
                is AddOccasionUseCase.Result.Added -> null
                AddOccasionUseCase.Result.EmptyName -> AddOccasionError.EmptyName
                is AddOccasionUseCase.Result.NameTooLong -> AddOccasionError.NameTooLong(result.maxLength)
                AddOccasionUseCase.Result.InFuture -> AddOccasionError.InFuture
            }
            _uiState.update {
                if (error == null) it.copy(isSaving = false, isSaved = true) else it.copy(isSaving = false, error = error)
            }
        }
    }
}
