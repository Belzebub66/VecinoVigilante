package com.example.vecinovigilante.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.vecinovigilante.domain.repository.AuthRepository
import com.example.vecinovigilante.domain.usecase.SignInAnonymouslyUseCase
import com.example.vecinovigilante.domain.usecase.SignInUseCase
import com.example.vecinovigilante.domain.usecase.SignUpUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val signInUseCase: SignInUseCase,
    private val signUpUseCase: SignUpUseCase,
    private val signInAnonymouslyUseCase: SignInAnonymouslyUseCase,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        checkExistingSession()
    }

    private fun checkExistingSession() {
        val existingSession = authRepository.getCurrentUserSession()
        if (existingSession != null) {
            _uiState.update { it.copy(session = existingSession) }
        }
        viewModelScope.launch {
            authRepository.getCurrentSession().collect { session ->
                if (session != null) {
                    _uiState.update { it.copy(session = session) }
                }
            }
        }
    }

    fun onEmailChanged(email: String) {
        _uiState.update { it.copy(email = email, error = null) }
    }

    fun onPasswordChanged(pass: String) {
        _uiState.update { it.copy(pass = pass, error = null) }
    }

    fun toggleMode() {
        _uiState.update { it.copy(isSignUpMode = !it.isSignUpMode, error = null) }
    }

    fun submitAuth() {
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = if (state.isSignUpMode) {
                signUpUseCase(state.email, state.pass)
            } else {
                signInUseCase(state.email, state.pass)
            }
            result.onSuccess { session ->
                _uiState.update { it.copy(isLoading = false, session = session) }
            }.onFailure { err ->
                _uiState.update { it.copy(isLoading = false, error = err.message ?: "Error de autenticación") }
            }
        }
    }

    fun submitAnonymous() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            signInAnonymouslyUseCase().onSuccess { session ->
                _uiState.update { it.copy(isLoading = false, session = session) }
            }.onFailure { err ->
                _uiState.update { it.copy(isLoading = false, error = err.message ?: "Error en acceso como invitado") }
            }
        }
    }
}
