package com.example.vecinovigilante.data.repository

import com.example.vecinovigilante.data.local.datastore.PreferencesDataStore
import com.example.vecinovigilante.domain.model.UserPreferences
import com.example.vecinovigilante.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow

class PreferencesRepositoryImpl(
    private val preferencesDataStore: PreferencesDataStore
) : PreferencesRepository {

    override fun getUserPreferences(): Flow<UserPreferences> {
        return preferencesDataStore.userPreferences
    }

    override suspend fun saveSearchRadius(radiusKm: Double) {
        preferencesDataStore.saveSearchRadius(radiusKm)
    }

    override suspend fun saveSelectedCategory(category: String?) {
        preferencesDataStore.saveSelectedCategory(category)
    }

    override suspend fun saveDarkMode(isDarkMode: Boolean) {
        preferencesDataStore.saveDarkMode(isDarkMode)
    }

    override suspend fun saveMapStyleNumber(mapStyleNumber: Int) {
        preferencesDataStore.saveMapStyleNumber(mapStyleNumber)
    }
}
