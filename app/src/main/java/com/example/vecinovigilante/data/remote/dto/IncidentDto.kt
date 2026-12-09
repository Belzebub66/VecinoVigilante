package com.example.vecinovigilante.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class IncidentDto(
    @SerialName("id") val id: String? = null,
    @SerialName("title") val title: String,
    @SerialName("description") val description: String,
    @SerialName("category") val category: String,
    @SerialName("status") val status: String = "PENDING",
    @SerialName("latitude") val latitude: Double,
    @SerialName("longitude") val longitude: Double,
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("author_id") val authorId: String,
    @SerialName("upvotes_count") val upvotesCount: Int = 0,
    @SerialName("user_voted_ids") val userVotedIds: List<String> = emptyList(),
    @SerialName("created_at") val createdAt: Long = System.currentTimeMillis()
)
