package com.example.vecinovigilante.presentation.newreport

data class NewReportUiState(
    val title: String = "",
    val description: String = "",
    val category: String = "Seguridad",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val imageBytes: ByteArray? = null,
    val isLoadingLocation: Boolean = false,
    val isSubmitting: Boolean = false,
    val isSuccess: Boolean = false,
    val isAnonymous: Boolean = false,
    val error: String? = null
)
