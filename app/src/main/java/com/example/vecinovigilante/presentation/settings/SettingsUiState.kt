package com.example.vecinovigilante.presentation.settings

import com.example.vecinovigilante.domain.model.UserPreferences

data class SettingsUiState(
    val preferences: UserPreferences = UserPreferences(),
    val radiusKm: Float = 5f,
    val selectedCategory: String? = null,
    val isDarkMode: Boolean = false,
    val isLoading: Boolean = false
)
