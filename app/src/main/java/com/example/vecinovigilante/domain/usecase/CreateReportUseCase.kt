package com.example.vecinovigilante.domain.usecase

import com.example.vecinovigilante.domain.model.IncidentReport
import com.example.vecinovigilante.domain.repository.IncidentRepository

class CreateReportUseCase(
    private val incidentRepository: IncidentRepository
) {
    suspend operator fun invoke(
        title: String,
        description: String,
        category: String,
        latitude: Double,
        longitude: Double,
        imageBytes: ByteArray? = null
    ): Result<IncidentReport> {
        if (title.isBlank()) return Result.failure(IllegalArgumentException("El título no puede estar vacío"))
        if (description.isBlank()) return Result.failure(IllegalArgumentException("La descripción no puede estar vacía"))
        if (category.isBlank()) return Result.failure(IllegalArgumentException("Debe seleccionar una categoría"))

        return incidentRepository.createReport(
            title = title.trim(),
            description = description.trim(),
            category = category.trim(),
            latitude = latitude,
            longitude = longitude,
            imageBytes = imageBytes
        )
    }
}
