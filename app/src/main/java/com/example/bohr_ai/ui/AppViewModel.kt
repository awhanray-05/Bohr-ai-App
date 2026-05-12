package com.example.bohr_ai.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.gotrue.SessionStatus
import io.github.jan.supabase.gotrue.auth
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
@OptIn(FlowPreview::class)
class AppViewModel @Inject constructor(
    private val supabase: SupabaseClient
) : ViewModel() {
    sealed class AuthState {
        data object Loading : AuthState()
        data object Authenticated : AuthState()
        data object Unauthenticated : AuthState()
    }

    val authState: StateFlow<AuthState> = supabase.auth.sessionStatus
        .map { status ->
            Log.d("BohrAI", "SessionStatus changed: $status")
            when (status) {
                is SessionStatus.Authenticated -> AuthState.Authenticated
                is SessionStatus.NotAuthenticated -> AuthState.Unauthenticated
                is SessionStatus.LoadingFromStorage -> AuthState.Loading
                is SessionStatus.NetworkError -> AuthState.Loading
            }
        }
        .debounce(300)
        .distinctUntilChanged()
        .stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            AuthState.Loading
        )
}
