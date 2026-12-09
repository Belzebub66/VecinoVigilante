package com.example.vecinovigilante.domain.usecase

import com.example.vecinovigilante.domain.model.UserPreferences
import com.example.vecinovigilante.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow

class GetUserPreferencesUseCase(
    private val preferencesRepository: PreferencesRepository
) {
    operator fun invoke(): Flow<UserPreferences> {
        return preferencesRepository.getUserPreferences()
    }
}
