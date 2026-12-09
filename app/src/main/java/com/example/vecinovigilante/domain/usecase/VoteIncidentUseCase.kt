package com.example.vecinovigilante.domain.usecase

import com.example.vecinovigilante.domain.model.IncidentReport
import com.example.vecinovigilante.domain.repository.IncidentRepository

class VoteIncidentUseCase(
    private val incidentRepository: IncidentRepository
) {
    suspend operator fun invoke(incidentId: String, userId: String): Result<IncidentReport> {
        if (incidentId.isBlank()) return Result.failure(IllegalArgumentException("ID de incidencia inválido"))
        if (userId.isBlank()) return Result.failure(IllegalArgumentException("Usuario no autenticado"))

        return incidentRepository.voteIncident(incidentId, userId)
    }
}
