package com.example.bohr_ai.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bohr_ai.data.model.CareerReadiness
import com.example.bohr_ai.data.model.Profile
import com.example.bohr_ai.data.model.XpEvent
import com.example.bohr_ai.data.repository.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.realtime.RealtimeChannel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface DashboardUiState {
    data object Loading : DashboardUiState
    data class Success(
        val profile: Profile,
        val recentXp: List<XpEvent>,
        val readiness: CareerReadiness
    ) : DashboardUiState
    data class Error(val message: String) : DashboardUiState
}

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val repository: ProfileRepository,
    private val supabase: SupabaseClient
) : ViewModel() {
    private val _uiState = MutableStateFlow<DashboardUiState>(DashboardUiState.Loading)
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()
    private var realtimeChannel: RealtimeChannel? = null

    init {
        loadDashboard()
    }

    fun loadDashboard() {
        viewModelScope.launch {
            _uiState.value = DashboardUiState.Loading

            val uid = supabase.auth.currentUserOrNull()?.id
            if (uid == null) {
                _uiState.value = DashboardUiState.Error("Session expired. Please log in again.")
                return@launch
            }

            val profileResult = async { repository.getProfile() }
            val readinessResult = async { repository.getCareerReadiness() }
            val xpResult = async { repository.getRecentXpEvents() }

            val profile = profileResult.await().getOrElse {
                _uiState.value = DashboardUiState.Error(it.message ?: "Failed to load profile")
                return@launch
            }
            val readiness = readinessResult.await().getOrElse {
                CareerReadiness(score = 0, components = emptyList())
            }
            val recentXp = xpResult.await().getOrElse { emptyList() }

            _uiState.value = DashboardUiState.Success(
                profile = profile,
                recentXp = recentXp,
                readiness = readiness
            )
        }
    }

    fun refreshDashboard() {
        loadDashboard()
    }

    override fun onCleared() {
        super.onCleared()
        viewModelScope.launch {
            realtimeChannel?.unsubscribe()
        }
    }
}
