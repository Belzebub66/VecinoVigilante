package com.example.vecinovigilante.presentation.settings

import com.example.vecinovigilante.domain.model.UserPreferences
import com.example.vecinovigilante.domain.model.UserSession

data class SettingsUiState(
    val preferences: UserPreferences = UserPreferences(),
    val radiusKm: Float = 5f,
    val selectedCategory: String? = null,
    val isDarkMode: Boolean = false,
    val mapStyleNumber: Int = 1,
    val isLoading: Boolean = false,
    val session: UserSession? = null,
    val isAnonymous: Boolean = false
)
