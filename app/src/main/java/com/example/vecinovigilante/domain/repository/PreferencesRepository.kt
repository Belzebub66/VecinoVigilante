package com.example.vecinovigilante.domain.repository

import com.example.vecinovigilante.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow

interface PreferencesRepository {
    fun getUserPreferences(): Flow<UserPreferences>
    suspend fun saveSearchRadius(radiusKm: Double)
    suspend fun saveSelectedCategory(category: String?)
    suspend fun saveDarkMode(isDarkMode: Boolean)
    suspend fun saveMapStyleNumber(mapStyleNumber: Int)
}
