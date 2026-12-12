package com.example.vecinovigilante.domain.usecase

import com.example.vecinovigilante.domain.model.IncidentReport
import com.example.vecinovigilante.domain.model.IncidentStatus
import com.example.vecinovigilante.domain.repository.IncidentRepository

class UpdateIncidentStatusUseCase(
    private val incidentRepository: IncidentRepository
) {
    suspend operator fun invoke(incidentId: String, newStatus: IncidentStatus, userId: String? = null): Result<IncidentReport> {
        if (incidentId.isBlank()) return Result.failure(IllegalArgumentException("ID de incidencia inválido"))
        return incidentRepository.updateIncidentStatus(incidentId, newStatus, userId)
    }
}
