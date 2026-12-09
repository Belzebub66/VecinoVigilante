package com.example.vecinovigilante.domain.usecase

import com.example.vecinovigilante.domain.model.UserSession
import com.example.vecinovigilante.domain.repository.AuthRepository

class SignInAnonymouslyUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(): Result<UserSession> {
        return authRepository.signInAnonymously()
    }
}
