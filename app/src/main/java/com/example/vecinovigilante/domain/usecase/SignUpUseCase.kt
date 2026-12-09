package com.example.vecinovigilante.domain.usecase

import com.example.vecinovigilante.domain.model.UserSession
import com.example.vecinovigilante.domain.repository.AuthRepository

class SignUpUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String): Result<UserSession> {
        if (email.isBlank()) return Result.failure(IllegalArgumentException("El correo es requerido"))
        if (password.length < 6) return Result.failure(IllegalArgumentException("La contraseña debe tener al menos 6 caracteres"))
        return authRepository.signUp(email.trim(), password)
    }
}
