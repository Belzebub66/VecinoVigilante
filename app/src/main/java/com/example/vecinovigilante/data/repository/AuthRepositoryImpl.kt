package com.example.vecinovigilante.data.repository

import com.example.vecinovigilante.data.remote.SupabaseRemoteDataSource
import com.example.vecinovigilante.domain.model.UserSession
import com.example.vecinovigilante.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow

class AuthRepositoryImpl(
    private val remoteDataSource: SupabaseRemoteDataSource
) : AuthRepository {

    override fun getCurrentSession(): Flow<UserSession?> {
        return remoteDataSource.currentSessionFlow()
    }

    override fun getCurrentUserSession(): UserSession? {
        return remoteDataSource.getCurrentUserSession()
    }

    override suspend fun signIn(email: String, password: String): Result<UserSession> {
        return try {
            val session = remoteDataSource.signIn(email, password)
            Result.success(session)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun signUp(email: String, password: String): Result<UserSession> {
        return try {
            val session = remoteDataSource.signUp(email, password)
            Result.success(session)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun signInAnonymously(): Result<UserSession> {
        return try {
            val session = remoteDataSource.signInAnonymously()
            Result.success(session)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun signOut(): Result<Unit> {
        return try {
            remoteDataSource.signOut()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
