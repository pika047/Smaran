package com.smaran.feature.birthdays

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smaran.core.domain.birthday.DeleteBirthdayUseCase
import com.smaran.core.domain.birthday.ObserveUpcomingBirthdaysUseCase
import com.smaran.core.domain.birthday.UpcomingBirthday
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BirthdaysUiState(
    val birthdays: List<UpcomingBirthday> = emptyList(),
    val isLoading: Boolean = true,
)

@HiltViewModel
class BirthdaysViewModel @Inject constructor(
    observeUpcomingBirthdays: ObserveUpcomingBirthdaysUseCase,
    private val deleteBirthday: DeleteBirthdayUseCase,
) : ViewModel() {

    val uiState: StateFlow<BirthdaysUiState> = observeUpcomingBirthdays()
        .map { BirthdaysUiState(birthdays = it, isLoading = false) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BirthdaysUiState())

    fun delete(id: Long) {
        viewModelScope.launch { deleteBirthday(id) }
    }
}
