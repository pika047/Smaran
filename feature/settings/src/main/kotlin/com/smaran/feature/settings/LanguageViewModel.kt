package com.smaran.feature.settings

import androidx.lifecycle.ViewModel
import com.smaran.core.domain.settings.AppLanguageSettings
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

/** Null [selected] means Smaran follows the phone's language. */
internal data class LanguageUiState(val selected: AppLanguage?)

@HiltViewModel
internal class LanguageViewModel @Inject constructor(
    private val settings: AppLanguageSettings,
) : ViewModel() {
    private val _uiState = MutableStateFlow(LanguageUiState(AppLanguage.fromTag(settings.current())))
    val uiState: StateFlow<LanguageUiState> = _uiState.asStateFlow()

    /** Returns true when the caller must rebuild the screen to show the new language. */
    fun choose(language: AppLanguage?): Boolean {
        if (language == _uiState.value.selected) return false
        _uiState.value = LanguageUiState(language)
        return settings.choose(language?.tag)
    }
}
