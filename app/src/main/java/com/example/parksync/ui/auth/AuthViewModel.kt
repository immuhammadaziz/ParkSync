package com.example.parksync.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.parksync.model.User
import com.example.parksync.model.UserRole
import com.example.parksync.repository.AuthRepository
import com.example.parksync.repository.AuthRepositoryImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class AuthState {
    object Unauthenticated : AuthState()
    object Loading : AuthState()
    data class Authenticated(val user: User) : AuthState()
    data class Error(val message: String) : AuthState()
}

class AuthViewModel(
    private val authRepository: AuthRepository = AuthRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthState>(AuthState.Unauthenticated)
    val uiState: StateFlow<AuthState> = _uiState.asStateFlow()

    init {
        authRepository.getCurrentUser()?.let { user ->
            _uiState.value = AuthState.Authenticated(user)
        }
    }

    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthState.Loading
            val result = authRepository.signIn(email, password)
            result.fold(
                onSuccess = { user ->
                    _uiState.value = AuthState.Authenticated(user)
                },
                onFailure = { error ->
                    _uiState.value = AuthState.Error(error.localizedMessage ?: "Sign in failed")
                }
            )
        }
    }

    fun signUp(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthState.Loading
            val result = authRepository.signUp(email, password)
            result.fold(
                onSuccess = { user ->
                    _uiState.value = AuthState.Authenticated(user)
                },
                onFailure = { error ->
                    _uiState.value = AuthState.Error(error.localizedMessage ?: "Sign up failed")
                }
            )
        }
    }

    fun sendPasswordReset(email: String, onComplete: (() -> Unit)? = null) {
        viewModelScope.launch {
            _uiState.value = AuthState.Loading
            val result = authRepository.sendPasswordReset(email)
            result.fold(
                onSuccess = {
                    _uiState.value = AuthState.Unauthenticated
                    onComplete?.invoke()
                },
                onFailure = { error ->
                    _uiState.value = AuthState.Error(error.localizedMessage ?: "Password reset failed")
                }
            )
        }
    }

    fun signOut() {
        viewModelScope.launch {
            authRepository.signOut()
            _uiState.value = AuthState.Unauthenticated
        }
    }

    fun switchRoleForTesting(role: UserRole) {
        val user = authRepository.switchRoleForTesting(role)
        _uiState.value = AuthState.Authenticated(user)
    }

    fun clearError() {
        if (_uiState.value is AuthState.Error) {
            _uiState.value = AuthState.Unauthenticated
        }
    }
}
