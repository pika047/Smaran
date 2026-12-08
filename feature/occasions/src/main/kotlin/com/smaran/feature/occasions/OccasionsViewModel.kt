package com.smaran.feature.occasions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smaran.core.domain.occasion.DeleteOccasionUseCase
import com.smaran.core.domain.occasion.ObserveUpcomingOccasionsUseCase
import com.smaran.core.domain.occasion.UpcomingOccasion
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OccasionsUiState(
    val occasions: List<UpcomingOccasion> = emptyList(),
    val isLoading: Boolean = true,
)

@HiltViewModel
class OccasionsViewModel @Inject constructor(
    observeUpcomingOccasions: ObserveUpcomingOccasionsUseCase,
    private val deleteOccasion: DeleteOccasionUseCase,
) : ViewModel() {

    val uiState: StateFlow<OccasionsUiState> = observeUpcomingOccasions()
        .map { OccasionsUiState(occasions = it, isLoading = false) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), OccasionsUiState())

    fun delete(id: Long) {
        viewModelScope.launch { deleteOccasion(id) }
    }
}
