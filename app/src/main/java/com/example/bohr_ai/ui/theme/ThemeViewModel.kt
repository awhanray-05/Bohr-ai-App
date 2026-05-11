package com.example.bohr_ai.ui.theme

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bohr_ai.data.SettingsRepository
import com.example.bohr_ai.data.ThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine

@HiltViewModel
class ThemeViewModel @Inject constructor(
    settingsRepository: SettingsRepository
) : ViewModel() {
    val themeState: StateFlow<ThemeState> = combine(
        settingsRepository.themeMode,
        settingsRepository.dynamicColor
    ) { mode, dynamic ->
        ThemeState(mode, dynamic)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ThemeState(ThemeMode.SYSTEM, true)
    )
}

data class ThemeState(
    val mode: ThemeMode,
    val dynamicColor: Boolean
)