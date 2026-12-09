package com.example.vecinovigilante.domain.usecase

import com.example.vecinovigilante.domain.model.UserSession
import com.example.vecinovigilante.domain.repository.AuthRepository

class SignInUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String): Result<UserSession> {
        if (email.isBlank()) return Result.failure(IllegalArgumentException("El correo es requerido"))
        if (password.isBlank()) return Result.failure(IllegalArgumentException("La contraseña es requerida"))
        return authRepository.signIn(email.trim(), password)
    }
}
