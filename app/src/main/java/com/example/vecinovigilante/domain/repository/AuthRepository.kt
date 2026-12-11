package com.example.vecinovigilante.domain.repository

import com.example.vecinovigilante.domain.model.UserSession
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    fun getCurrentSession(): Flow<UserSession?>
    fun getCurrentUserSession(): UserSession?
    suspend fun signIn(email: String, password: String): Result<UserSession>
    suspend fun signUp(email: String, password: String): Result<UserSession>
    suspend fun signInAnonymously(): Result<UserSession>
    suspend fun signOut(): Result<Unit>
}
