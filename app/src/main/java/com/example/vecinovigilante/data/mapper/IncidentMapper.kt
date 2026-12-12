package com.example.vecinovigilante.data.mapper

import com.example.vecinovigilante.data.local.room.IncidentEntity
import com.example.vecinovigilante.data.remote.dto.IncidentDto
import com.example.vecinovigilante.domain.model.IncidentReport
import com.example.vecinovigilante.domain.model.IncidentStatus
import kotlin.math.*

fun parseIncidentStatus(rawStatus: String?): IncidentStatus {
    if (rawStatus.isNullOrBlank()) return IncidentStatus.PENDING
    val normalized = rawStatus.trim().uppercase()
    return when (normalized) {
        "PENDING", "PENDIENTE" -> IncidentStatus.PENDING
        "IN_REVIEW", "INREVIEW", "REVISION", "REVISIÓN", "EN_REVISION" -> IncidentStatus.IN_REVIEW
        "RESOLVED", "RESUELTO" -> IncidentStatus.RESOLVED
        else -> try { IncidentStatus.valueOf(normalized) } catch (_: Exception) { IncidentStatus.PENDING }
    }
}

fun IncidentEntity.toDomain(): IncidentReport {
    return IncidentReport(
        id = id,
        title = title,
        description = description,
        category = category,
        status = parseIncidentStatus(status),
        latitude = latitude,
        longitude = longitude,
        imageUrl = imageUrl,
        authorId = authorId,
        upvotesCount = upvotesCount,
        userVotedIds = if (userVotedIdsCsv.isBlank()) emptyList() else userVotedIdsCsv.split(","),
        timestamp = timestamp
    )
}

fun IncidentReport.toEntity(isPendingSync: Boolean = false): IncidentEntity {
    return IncidentEntity(
        id = id,
        title = title,
        description = description,
        category = category,
        status = status.name,
        latitude = latitude,
        longitude = longitude,
        imageUrl = imageUrl,
        authorId = authorId,
        upvotesCount = upvotesCount,
        userVotedIdsCsv = userVotedIds.joinToString(","),
        timestamp = timestamp,
        isPendingSync = isPendingSync
    )
}

fun IncidentDto.toDomain(): IncidentReport {
    return IncidentReport(
        id = id ?: "",
        title = title,
        description = description,
        category = category,
        status = parseIncidentStatus(status),
        latitude = latitude,
        longitude = longitude,
        imageUrl = imageUrl,
        authorId = authorId,
        upvotesCount = upvotesCount,
        userVotedIds = userVotedIds,
        timestamp = createdAt
    )
}

fun IncidentReport.toDto(): IncidentDto {
    return IncidentDto(
        id = if (id.startsWith("local_") || id.startsWith("incident_")) null else id,
        title = title,
        description = description,
        category = category,
        status = status.name,
        latitude = latitude,
        longitude = longitude,
        imageUrl = imageUrl,
        authorId = authorId,
        upvotesCount = upvotesCount,
        userVotedIds = userVotedIds,
        createdAt = timestamp
    )
}

fun calculateDistanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val r = 6371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = sin(dLat / 2).pow(2) + cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    return r * c
}
