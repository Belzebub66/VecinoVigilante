package com.example.vecinovigilante.presentation

import com.example.vecinovigilante.data.location.LocationTracker
import com.example.vecinovigilante.domain.model.IncidentReport
import com.example.vecinovigilante.domain.model.IncidentStatus
import com.example.vecinovigilante.domain.model.UserPreferences
import com.example.vecinovigilante.domain.usecase.GetNearbyIncidentsUseCase
import com.example.vecinovigilante.domain.usecase.GetUserPreferencesUseCase
import com.example.vecinovigilante.domain.usecase.SaveUserPreferencesUseCase
import com.example.vecinovigilante.presentation.map.MapViewModel
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MapViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private val getNearbyIncidentsUseCase: GetNearbyIncidentsUseCase = mockk()
    private val getUserPreferencesUseCase: GetUserPreferencesUseCase = mockk()
    private val saveUserPreferencesUseCase: SaveUserPreferencesUseCase = mockk(relaxed = true)
    private val locationTracker: LocationTracker = mockk()

    private lateinit var viewModel: MapViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)

        coEvery { locationTracker.getCurrentLocation() } returns Pair(-12.046374, -77.042793)
        every { getUserPreferencesUseCase() } returns flowOf(UserPreferences(searchRadiusKm = 10.0, selectedCategory = "Seguridad"))
        every {
            getNearbyIncidentsUseCase(any(), any(), any(), any())
        } returns flowOf(
            listOf(
                IncidentReport(
                    id = "inc-1",
                    title = "Luz malograda",
                    description = "Poste sin luz",
                    category = "Alumbrado",
                    status = IncidentStatus.PENDING,
                    latitude = -12.046374,
                    longitude = -77.042793,
                    authorId = "usr-1"
                )
            )
        )

        viewModel = MapViewModel(
            getNearbyIncidentsUseCase = getNearbyIncidentsUseCase,
            getUserPreferencesUseCase = getUserPreferencesUseCase,
            saveUserPreferencesUseCase = saveUserPreferencesUseCase,
            locationTracker = locationTracker
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state should observe preferences and location`() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value

        assertEquals(Pair(-12.046374, -77.042793), state.userLocation)
        assertEquals(10.0, state.searchRadiusKm, 0.01)
        assertEquals("Seguridad", state.selectedCategory)
        assertEquals(1, state.incidents.size)
        assertEquals("Luz malograda", state.incidents.first().title)
    }
}
