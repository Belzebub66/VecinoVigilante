package com.example.vecinovigilante.domain.repository

import com.example.vecinovigilante.domain.model.IncidentReport
import com.example.vecinovigilante.domain.model.IncidentStatus
import kotlinx.coroutines.flow.Flow

interface IncidentRepository {
    fun getNearbyIncidents(latitude: Double, longitude: Double, radiusKm: Double, categoryFilter: String? = null): Flow<List<IncidentReport>>
    suspend fun createReport(
        title: String,
        description: String,
        category: String,
        latitude: Double,
        longitude: Double,
        imageBytes: ByteArray?
    ): Result<IncidentReport>
    suspend fun voteIncident(incidentId: String, userId: String): Result<IncidentReport>
    suspend fun updateIncidentStatus(incidentId: String, newStatus: IncidentStatus, userId: String? = null): Result<IncidentReport>
    suspend fun deleteIncident(incidentId: String): Result<Unit>
    suspend fun syncPendingReports(): Result<Unit>
}
