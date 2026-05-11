package com.example.bohr_ai.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bohr_ai.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface AuthUiState {
    data object Idle : AuthUiState
    data object Loading : AuthUiState
    data object Success : AuthUiState
    data class Error(val message: String) : AuthUiState
}

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repository: AuthRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _oauthUrl = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val oauthUrl: SharedFlow<String> = _oauthUrl.asSharedFlow()

    fun onSignIn(email: String, password: String) {
        submitAuthAction { repository.signInWithEmail(email.trim(), password) }
    }

    fun onSignUp(email: String, password: String) {
        submitAuthAction { repository.signUpWithEmail(email.trim(), password) }
    }

    fun onGoogleSignIn() {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            repository.getGoogleOAuthUrl()
                .onSuccess { url ->
                    _uiState.value = AuthUiState.Idle
                    _oauthUrl.emit(url)
                }
                .onFailure { e ->
                    _uiState.value = AuthUiState.Error(e.message ?: "OAuth failed")
                }
        }
    }

    fun onSignOut() {
        submitAuthAction { repository.signOut() }
    }

    fun resetState() {
        _uiState.value = AuthUiState.Idle
    }

    fun isLoggedIn(): Boolean = repository.isLoggedIn()

    private fun submitAuthAction(action: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            val result = action()
            _uiState.value = result.fold(
                onSuccess = { AuthUiState.Success },
                onFailure = { AuthUiState.Error(it.message ?: "Authentication failed") }
            )
        }
    }
}
