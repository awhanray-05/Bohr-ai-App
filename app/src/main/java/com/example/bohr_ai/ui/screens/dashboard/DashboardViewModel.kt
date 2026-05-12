package com.example.bohr_ai.ui.screens.dashboard

import android.util.Log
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
import kotlinx.coroutines.delay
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
    private var hasLoaded = false

    fun loadDashboard() {
        if (hasLoaded) return
        hasLoaded = true

        viewModelScope.launch {
            _uiState.value = DashboardUiState.Loading

            delay(500)

            val uid = supabase.auth.currentUserOrNull()?.id
            if (uid == null) {
                Log.e("BohrAI", "loadDashboard: no authenticated user found")
                _uiState.value = DashboardUiState.Error("Session expired. Please log in again.")
                hasLoaded = false
                return@launch
            }

            Log.d("BohrAI", "Loading dashboard for user: $uid")

            val profileResult = async { repository.getProfile() }
            val readinessResult = async { repository.getCareerReadiness() }
            val xpResult = async { repository.getRecentXpEvents() }

            val profile = profileResult.await().getOrElse {
                Log.e("BohrAI", "Profile load failed: ${it.message}")
                _uiState.value = DashboardUiState.Error(it.message ?: "Failed to load profile")
                hasLoaded = false
                return@launch
            }
            val readiness = readinessResult.await().getOrElse {
                Log.w("BohrAI", "Readiness load failed (non-fatal): ${it.message}")
                CareerReadiness(score = 0, components = emptyList())
            }
            val recentXp = xpResult.await().getOrElse { emptyList() }

            Log.d("BohrAI", "Dashboard loaded: ${profile.displayName}, XP: ${profile.xp}")
            _uiState.value = DashboardUiState.Success(
                profile = profile,
                recentXp = recentXp,
                readiness = readiness
            )
        }
    }

    fun refreshDashboard() {
        hasLoaded = false
        loadDashboard()
    }

    override fun onCleared() {
        super.onCleared()
        viewModelScope.launch {
            realtimeChannel?.unsubscribe()
        }
    }
}
