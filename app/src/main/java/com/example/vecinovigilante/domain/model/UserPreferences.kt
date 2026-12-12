package com.example.vecinovigilante.domain.model

data class UserPreferences(
    val searchRadiusKm: Double = 5.0,
    val selectedCategory: String? = null,
    val isDarkMode: Boolean = false,
    val mapStyleNumber: Int = 1
)
