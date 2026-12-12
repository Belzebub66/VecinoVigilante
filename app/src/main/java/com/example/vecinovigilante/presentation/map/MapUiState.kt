package com.example.vecinovigilante.presentation.map

import com.example.vecinovigilante.domain.model.IncidentReport
import com.example.vecinovigilante.domain.model.UserPreferences

data class MapUiState(
    val incidents: List<IncidentReport> = emptyList(),
    val isLoading: Boolean = false,
    val userLocation: Pair<Double, Double> = Pair(-12.046374, -77.042793),
    val preferences: UserPreferences = UserPreferences(),
    val selectedCategory: String? = null,
    val searchRadiusKm: Double = 5.0,
    val mapStyleNumber: Int = 1,
    val error: String? = null
)
