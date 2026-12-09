package com.example.vecinovigilante.domain

import com.example.vecinovigilante.domain.model.IncidentReport
import com.example.vecinovigilante.domain.model.IncidentStatus
import com.example.vecinovigilante.domain.repository.IncidentRepository
import com.example.vecinovigilante.domain.usecase.GetNearbyIncidentsUseCase
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class GetNearbyIncidentsUseCaseTest {

    private val repository: IncidentRepository = mockk()
    private val useCase = GetNearbyIncidentsUseCase(repository)

    @Test
    fun `invoke should return nearby incidents from repository`() = runTest {
        val expected = listOf(
            IncidentReport(
                id = "1",
                title = "Robo en parque",
                description = "Se vio a dos sujetos sospechosos",
                category = "Seguridad",
                status = IncidentStatus.PENDING,
                latitude = -12.046374,
                longitude = -77.042793,
                authorId = "user1"
            )
        )

        every {
            repository.getNearbyIncidents(-12.046374, -77.042793, 5.0, null)
        } returns flowOf(expected)

        val result = useCase(-12.046374, -77.042793, 5.0, null).first()

        assertEquals(expected, result)
    }
}
