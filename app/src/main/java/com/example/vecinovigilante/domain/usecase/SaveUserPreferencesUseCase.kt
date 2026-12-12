package com.example.vecinovigilante.domain.usecase

import com.example.vecinovigilante.domain.repository.PreferencesRepository

class SaveUserPreferencesUseCase(
    private val preferencesRepository: PreferencesRepository
) {
    suspend fun setRadius(radiusKm: Double) {
        preferencesRepository.saveSearchRadius(radiusKm)
    }

    suspend fun setCategory(category: String?) {
        preferencesRepository.saveSelectedCategory(category)
    }

    suspend fun setDarkMode(isDarkMode: Boolean) {
        preferencesRepository.saveDarkMode(isDarkMode)
    }

    suspend fun setMapStyleNumber(mapStyleNumber: Int) {
        preferencesRepository.saveMapStyleNumber(mapStyleNumber)
    }
}
