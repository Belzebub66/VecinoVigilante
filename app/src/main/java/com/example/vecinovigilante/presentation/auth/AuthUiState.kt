package com.example.vecinovigilante.presentation.auth

import com.example.vecinovigilante.domain.model.UserSession

data class AuthUiState(
    val email: String = "",
    val pass: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSignUpMode: Boolean = false,
    val session: UserSession? = null
)
