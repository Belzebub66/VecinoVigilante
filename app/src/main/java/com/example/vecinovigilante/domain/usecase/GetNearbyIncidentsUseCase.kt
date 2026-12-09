package com.example.vecinovigilante.domain.usecase

import com.example.vecinovigilante.domain.model.IncidentReport
import com.example.vecinovigilante.domain.repository.IncidentRepository
import kotlinx.coroutines.flow.Flow

class GetNearbyIncidentsUseCase(
    private val incidentRepository: IncidentRepository
) {
    operator fun invoke(
        latitude: Double,
        longitude: Double,
        radiusKm: Double,
        categoryFilter: String? = null
    ): Flow<List<IncidentReport>> {
        return incidentRepository.getNearbyIncidents(latitude, longitude, radiusKm, categoryFilter)
    }
}
