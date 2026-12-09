package com.example.vecinovigilante.data.repository

import com.example.vecinovigilante.data.local.room.IncidentDao
import com.example.vecinovigilante.data.mapper.calculateDistanceKm
import com.example.vecinovigilante.data.mapper.toDomain
import com.example.vecinovigilante.data.mapper.toDto
import com.example.vecinovigilante.data.mapper.toEntity
import com.example.vecinovigilante.data.remote.SupabaseRemoteDataSource
import com.example.vecinovigilante.domain.model.IncidentReport
import com.example.vecinovigilante.domain.model.IncidentStatus
import com.example.vecinovigilante.domain.repository.IncidentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class IncidentRepositoryImpl(
    private val incidentDao: IncidentDao,
    private val remoteDataSource: SupabaseRemoteDataSource
) : IncidentRepository {

    override fun getNearbyIncidents(
        latitude: Double,
        longitude: Double,
        radiusKm: Double,
        categoryFilter: String?
    ): Flow<List<IncidentReport>> {
        return incidentDao.getAllIncidents().map { entities ->
            entities.map { it.toDomain() }
                .filter { incident ->
                    val distance = calculateDistanceKm(latitude, longitude, incident.latitude, incident.longitude)
                    val matchRadius = distance <= radiusKm
                    val matchCategory = categoryFilter.isNullOrBlank() || incident.category.equals(categoryFilter, ignoreCase = true)
                    matchRadius && matchCategory
                }
        }
    }

    override suspend fun createReport(
        title: String,
        description: String,
        category: String,
        latitude: Double,
        longitude: Double,
        imageBytes: ByteArray?
    ): Result<IncidentReport> {
        return try {
            val authorId = remoteDataSource.getCurrentUserId()
            var imageUrl: String? = null

            if (imageBytes != null && imageBytes.isNotEmpty()) {
                try {
                    imageUrl = remoteDataSource.uploadImageBytes(imageBytes)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            val localId = "incident_${UUID.randomUUID()}"
            val newReport = IncidentReport(
                id = localId,
                title = title,
                description = description,
                category = category,
                status = IncidentStatus.PENDING,
                latitude = latitude,
                longitude = longitude,
                imageUrl = imageUrl,
                authorId = authorId,
                upvotesCount = 0,
                userVotedIds = emptyList(),
                timestamp = System.currentTimeMillis()
            )

            try {
                val dto = remoteDataSource.insertIncident(newReport.toDto())
                val remoteReport = dto.toDomain()
                incidentDao.insertIncident(remoteReport.toEntity(isPendingSync = false))
                Result.success(remoteReport)
            } catch (networkError: Exception) {
                incidentDao.insertIncident(newReport.toEntity(isPendingSync = true))
                Result.success(newReport)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun voteIncident(
        incidentId: String,
        userId: String
    ): Result<IncidentReport> {
        return try {
            val remoteList = try { remoteDataSource.getIncidents() } catch (_: Exception) { emptyList() }
            val dto = remoteList.find { it.id == incidentId }
            if (dto != null) {
                val currentVotes = dto.userVotedIds.toMutableList()
                if (!currentVotes.contains(userId)) {
                    currentVotes.add(userId)
                    val updatedDto = dto.copy(
                        userVotedIds = currentVotes,
                        upvotesCount = currentVotes.size
                    )
                    val saved = remoteDataSource.updateIncident(updatedDto)
                    val domainReport = saved.toDomain()
                    incidentDao.insertIncident(domainReport.toEntity(isPendingSync = false))
                    Result.success(domainReport)
                } else {
                    Result.failure(IllegalStateException("El usuario ya votó en este reporte"))
                }
            } else {
                Result.failure(IllegalArgumentException("Incidencia no encontrada"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateIncidentStatus(
        incidentId: String,
        newStatus: IncidentStatus
    ): Result<IncidentReport> {
        return try {
            val remoteList = remoteDataSource.getIncidents()
            val dto = remoteList.find { it.id == incidentId }
                ?: return Result.failure(IllegalArgumentException("Incidencia no encontrada"))

            val updatedDto = dto.copy(status = newStatus.name)
            val saved = remoteDataSource.updateIncident(updatedDto)
            val domainReport = saved.toDomain()
            incidentDao.insertIncident(domainReport.toEntity(isPendingSync = false))
            Result.success(domainReport)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun syncPendingReports(): Result<Unit> {
        return try {
            val pendingEntities = incidentDao.getPendingSyncIncidents()
            for (entity in pendingEntities) {
                try {
                    val dto = entity.toDomain().toDto()
                    val savedDto = remoteDataSource.insertIncident(dto)
                    incidentDao.deleteIncident(entity.id)
                    incidentDao.insertIncident(savedDto.toDomain().toEntity(isPendingSync = false))
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
