package com.example.vecinovigilante.presentation.detail

import com.example.vecinovigilante.domain.model.IncidentReport

data class IncidentDetailUiState(
    val incident: IncidentReport? = null,
    val currentUserId: String = "",
    val isAnonymous: Boolean = false,
    val isLoading: Boolean = false,
    val isDeleted: Boolean = false,
    val error: String? = null
)
