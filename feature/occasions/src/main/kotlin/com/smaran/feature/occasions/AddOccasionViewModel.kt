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
import java.time.MonthDay
import javax.inject.Inject

data class AddOccasionUiState(
    val kind: OccasionKind = OccasionKind.Birthday,
    val name: String = "",
    /** Only the day and month: special days are kept without a year. */
    val monthDay: MonthDay? = null,
    val error: AddOccasionError? = null,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
)

sealed interface AddOccasionError {
    data object EmptyName : AddOccasionError
    data class NameTooLong(val maxLength: Int) : AddOccasionError
    data object NoDate : AddOccasionError
}

@HiltViewModel
class AddOccasionViewModel @Inject constructor(
    private val addOccasion: AddOccasionUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddOccasionUiState())
    val uiState: StateFlow<AddOccasionUiState> = _uiState.asStateFlow()

    fun onNameChange(name: String) {
        _uiState.update { it.copy(name = name, error = null) }
    }

    fun onKindChange(kind: OccasionKind) {
        _uiState.update { it.copy(kind = kind) }
    }

    fun onDayChosen(monthDay: MonthDay) {
        _uiState.update { it.copy(monthDay = monthDay, error = null) }
    }

    /**
     * Checks what can be checked before asking for calendar permission, so the person is not
     * asked for permission and then shown an error.
     */
    fun validate(): Boolean {
        val state = _uiState.value
        val error = when {
            state.name.isBlank() -> AddOccasionError.EmptyName
            state.monthDay == null -> AddOccasionError.NoDate
            else -> null
        }
        if (error != null) _uiState.update { it.copy(error = error) }
        return error == null
    }

    fun save() {
        val state = _uiState.value
        val monthDay = state.monthDay ?: return
        if (state.isSaving || state.isSaved) return
        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            val error = when (val result = addOccasion(state.kind, state.name, monthDay)) {
                is AddOccasionUseCase.Result.Added -> null
                AddOccasionUseCase.Result.EmptyName -> AddOccasionError.EmptyName
                is AddOccasionUseCase.Result.NameTooLong -> AddOccasionError.NameTooLong(result.maxLength)
            }
            _uiState.update {
                if (error == null) it.copy(isSaving = false, isSaved = true) else it.copy(isSaving = false, error = error)
            }
        }
    }
}
