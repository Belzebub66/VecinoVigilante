package com.example.vecinovigilante.data.remote

import com.example.vecinovigilante.data.remote.dto.IncidentDto
import com.example.vecinovigilante.domain.model.UserSession
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class SupabaseRemoteDataSource(
    private val supabaseClient: SupabaseClient
) {

    fun currentSessionFlow(): Flow<UserSession?> {
        return supabaseClient.auth.sessionStatus.map { _ ->
            val user = supabaseClient.auth.currentUserOrNull()
            user?.let {
                UserSession(
                    id = it.id,
                    email = it.email,
                    isAnonymous = it.email.isNullOrBlank(),
                    accessToken = supabaseClient.auth.currentAccessTokenOrNull()
                )
            }
        }
    }

    private var cachedAnonUserId: String? = null

    fun getCurrentUserId(): String {
        val authUser = supabaseClient.auth.currentUserOrNull()
        if (authUser != null) return authUser.id
        if (cachedAnonUserId == null) {
            cachedAnonUserId = "anon_${UUID.randomUUID().toString().take(8)}"
        }
        return cachedAnonUserId!!
    }

    fun getCurrentUserSession(): UserSession? {
        val user = supabaseClient.auth.currentUserOrNull() ?: return null
        return UserSession(
            id = user.id,
            email = user.email,
            isAnonymous = user.email.isNullOrBlank(),
            accessToken = supabaseClient.auth.currentAccessTokenOrNull()
        )
    }

    suspend fun signIn(emailStr: String, passStr: String): UserSession {
        supabaseClient.auth.signInWith(Email) {
            email = emailStr
            password = passStr
        }
        val user = supabaseClient.auth.currentUserOrNull()
            ?: throw IllegalStateException("Error al obtener sesión tras inicio de sesión")
        return UserSession(id = user.id, email = user.email, isAnonymous = false)
    }

    suspend fun signUp(emailStr: String, passStr: String): UserSession {
        supabaseClient.auth.signUpWith(Email) {
            email = emailStr
            password = passStr
        }
        val user = supabaseClient.auth.currentUserOrNull()
            ?: throw IllegalStateException("Error al registrar usuario")
        return UserSession(id = user.id, email = user.email, isAnonymous = false)
    }

    suspend fun signInAnonymously(): UserSession {
        supabaseClient.auth.signInAnonymously()
        val user = supabaseClient.auth.currentUserOrNull()
            ?: throw IllegalStateException("Error en inicio de sesión anónimo")
        return UserSession(id = user.id, email = null, isAnonymous = true)
    }

    suspend fun signOut() {
        supabaseClient.auth.signOut()
    }

    suspend fun getIncidents(): List<IncidentDto> {
        return supabaseClient.postgrest["incidents"].select().decodeList<IncidentDto>()
    }

    suspend fun getIncidentById(id: String): IncidentDto? {
        return supabaseClient.postgrest["incidents"].select {
            filter {
                eq("id", id)
            }
        }.decodeList<IncidentDto>().firstOrNull()
    }

    suspend fun insertIncident(dto: IncidentDto): IncidentDto {
        return supabaseClient.postgrest["incidents"].insert(dto) {
            select()
        }.decodeSingle<IncidentDto>()
    }

    suspend fun updateIncident(dto: IncidentDto): IncidentDto {
        return supabaseClient.postgrest["incidents"].update(dto) {
            filter {
                eq("id", dto.id ?: "")
            }
            select()
        }.decodeSingle<IncidentDto>()
    }

    suspend fun deleteIncident(id: String) {
        supabaseClient.postgrest["incidents"].delete {
            filter {
                eq("id", id)
            }
        }
    }

    suspend fun uploadImageBytes(imageBytes: ByteArray): String {
        val filename = "incident_${UUID.randomUUID()}.jpg"
        val bucket = supabaseClient.storage["evidence-images"]
        bucket.upload(filename, imageBytes)
        return bucket.publicUrl(filename)
    }
}
