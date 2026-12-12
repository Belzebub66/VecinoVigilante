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
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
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
    ): Flow<List<IncidentReport>> = flow {
        try {
            val remoteDtos = remoteDataSource.getIncidents()
            val remoteEntities = remoteDtos.map { it.toDomain().toEntity(isPendingSync = false) }
            incidentDao.insertIncidents(remoteEntities)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        emitAll(
            incidentDao.getAllIncidents().map { entities ->
                entities.map { it.toDomain() }
                    .filter { incident ->
                        val distance = calculateDistanceKm(latitude, longitude, incident.latitude, incident.longitude)
                        val matchRadius = radiusKm <= 0.0 || distance <= radiusKm
                        val matchCategory = categoryFilter.isNullOrBlank() || incident.category.equals(categoryFilter, ignoreCase = true)
                        matchRadius && matchCategory
                    }
            }
        )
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
            val session = remoteDataSource.getCurrentUserSession()
            val authorId = remoteDataSource.getCurrentUserId()
            val isAnonymous = session?.isAnonymous == true || session == null || authorId.startsWith("anon_")
            if (isAnonymous) {
                return Result.failure(IllegalStateException("Aviso: Los usuarios anónimos no pueden crear nuevas incidencias ni votar en las que creen otros usuarios. Debe de crear sesión para poder participar."))
            }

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
            val session = remoteDataSource.getCurrentUserSession()
            val isAnonymous = session?.isAnonymous == true || session == null || userId.startsWith("anon_")

            val localEntity = incidentDao.getIncidentById(incidentId)
            var reportToUpdate = localEntity?.toDomain()

            if (reportToUpdate == null) {
                val remoteDto = try { remoteDataSource.getIncidentById(incidentId) } catch (_: Exception) { null }
                if (remoteDto != null) {
                    reportToUpdate = remoteDto.toDomain()
                }
            }

            if (reportToUpdate == null) {
                return Result.failure(IllegalArgumentException("Incidencia no encontrada"))
            }

            if (isAnonymous && reportToUpdate.authorId != userId) {
                return Result.failure(IllegalStateException("Aviso: Los usuarios anónimos no pueden votar en incidencias creadas por otros usuarios. Debe de crear sesión para poder participar."))
            }

            val currentVotes = reportToUpdate.userVotedIds.toMutableList()
            if (currentVotes.contains(userId)) {
                return Result.failure(IllegalStateException("El usuario ya votó en este reporte"))
            }

            currentVotes.add(userId)
            val updatedReport = reportToUpdate.copy(
                userVotedIds = currentVotes,
                upvotesCount = currentVotes.size
            )

            var isPendingSync = localEntity?.isPendingSync ?: true
            if (!incidentId.startsWith("local_") && !incidentId.startsWith("incident_")) {
                try {
                    val savedDto = remoteDataSource.updateIncident(updatedReport.toDto())
                    val syncedReport = savedDto.toDomain()
                    incidentDao.insertIncident(syncedReport.toEntity(isPendingSync = false))
                    return Result.success(syncedReport)
                } catch (_: Exception) {
                    isPendingSync = true
                }
            }

            incidentDao.insertIncident(updatedReport.toEntity(isPendingSync = isPendingSync))
            Result.success(updatedReport)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateIncidentStatus(
        incidentId: String,
        newStatus: IncidentStatus,
        userId: String?
    ): Result<IncidentReport> {
        return try {
            val localEntity = incidentDao.getIncidentById(incidentId)
            var reportToUpdate = localEntity?.toDomain()

            if (reportToUpdate == null) {
                val remoteDto = try { remoteDataSource.getIncidentById(incidentId) } catch (_: Exception) { null }
                if (remoteDto != null) {
                    reportToUpdate = remoteDto.toDomain()
                }
            }

            if (reportToUpdate == null) {
                return Result.failure(IllegalArgumentException("Incidencia no encontrada"))
            }

            if (userId != null && reportToUpdate.authorId != userId) {
                return Result.failure(IllegalStateException("Solo el usuario que creó esta incidencia puede modificar su estado"))
            }

            val updatedReport = reportToUpdate.copy(status = newStatus)

            var isPendingSync = localEntity?.isPendingSync ?: true
            if (!incidentId.startsWith("local_") && !incidentId.startsWith("incident_")) {
                try {
                    val savedDto = remoteDataSource.updateIncident(updatedReport.toDto())
                    val syncedReport = savedDto.toDomain()
                    incidentDao.insertIncident(syncedReport.toEntity(isPendingSync = false))
                    return Result.success(syncedReport)
                } catch (_: Exception) {
                    isPendingSync = true
                }
            }

            incidentDao.insertIncident(updatedReport.toEntity(isPendingSync = isPendingSync))
            Result.success(updatedReport)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteIncident(incidentId: String): Result<Unit> {
        return try {
            incidentDao.deleteIncident(incidentId)

            if (!incidentId.startsWith("local_") && !incidentId.startsWith("incident_")) {
                try {
                    remoteDataSource.deleteIncident(incidentId)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            Result.success(Unit)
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
