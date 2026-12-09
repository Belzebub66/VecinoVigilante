package com.example.vecinovigilante.domain

import com.example.vecinovigilante.domain.model.IncidentReport
import com.example.vecinovigilante.domain.model.IncidentStatus
import com.example.vecinovigilante.domain.repository.IncidentRepository
import com.example.vecinovigilante.domain.usecase.CreateReportUseCase
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CreateReportUseCaseTest {

    private val repository: IncidentRepository = mockk()
    private val useCase = CreateReportUseCase(repository)

    @Test
    fun `invoke with empty title should return failure`() = runTest {
        val result = useCase(
            title = "   ",
            description = "Descripción válida",
            category = "Alumbrado",
            latitude = 0.0,
            longitude = 0.0
        )

        assertTrue(result.isFailure)
        assertEquals("El título no puede estar vacío", result.exceptionOrNull()?.message)
    }

    @Test
    fun `invoke with valid fields should return success report`() = runTest {
        val expectedReport = IncidentReport(
            id = "rep-100",
            title = "Fuga de agua",
            description = "Tuberia rota en la esquina",
            category = "Servicios",
            status = IncidentStatus.PENDING,
            latitude = -12.0,
            longitude = -77.0,
            authorId = "user1"
        )

        coEvery {
            repository.createReport(
                title = "Fuga de agua",
                description = "Tuberia rota en la esquina",
                category = "Servicios",
                latitude = -12.0,
                longitude = -77.0,
                imageBytes = null
            )
        } returns Result.success(expectedReport)

        val result = useCase(
            title = "Fuga de agua",
            description = "Tuberia rota en la esquina",
            category = "Servicios",
            latitude = -12.0,
            longitude = -77.0
        )

        assertTrue(result.isSuccess)
        assertEquals(expectedReport, result.getOrNull())
    }
}
