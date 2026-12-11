package com.example.vecinovigilante.domain.usecase

import com.example.vecinovigilante.domain.repository.IncidentRepository

class DeleteIncidentUseCase(
    private val incidentRepository: IncidentRepository
) {
    suspend operator fun invoke(incidentId: String): Result<Unit> {
        if (incidentId.isBlank()) return Result.failure(IllegalArgumentException("ID de incidencia inválido"))
        return incidentRepository.deleteIncident(incidentId)
    }
}
