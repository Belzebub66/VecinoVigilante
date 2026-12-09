package com.example.vecinovigilante.domain.model

data class UserSession(
    val id: String,
    val email: String? = null,
    val isAnonymous: Boolean = false,
    val accessToken: String? = null
)
