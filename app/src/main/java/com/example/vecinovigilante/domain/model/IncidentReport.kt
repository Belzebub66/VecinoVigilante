package com.example.vecinovigilante.domain.model

enum class IncidentStatus {
    PENDING,
    IN_REVIEW,
    RESOLVED
}

data class IncidentReport(
    val id: String,
    val title: String,
    val description: String,
    val category: String,
    val status: IncidentStatus,
    val latitude: Double,
    val longitude: Double,
    val imageUrl: String? = null,
    val authorId: String,
    val upvotesCount: Int = 0,
    val userVotedIds: List<String> = emptyList(),
    val timestamp: Long = System.currentTimeMillis()
)
