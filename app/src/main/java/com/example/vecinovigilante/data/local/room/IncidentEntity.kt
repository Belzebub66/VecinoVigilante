package com.example.vecinovigilante.data.local.room

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "incidents")
data class IncidentEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val category: String,
    val status: String,
    val latitude: Double,
    val longitude: Double,
    val imageUrl: String?,
    val authorId: String,
    val upvotesCount: Int,
    val userVotedIdsCsv: String,
    val timestamp: Long,
    val isPendingSync: Boolean = false
)
