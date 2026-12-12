package com.example.vecinovigilante.presentation.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.vecinovigilante.data.location.LocationTracker
import com.example.vecinovigilante.domain.usecase.GetNearbyIncidentsUseCase
import com.example.vecinovigilante.domain.usecase.GetUserPreferencesUseCase
import com.example.vecinovigilante.domain.usecase.SaveUserPreferencesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MapViewModel @Inject constructor(
    private val getNearbyIncidentsUseCase: GetNearbyIncidentsUseCase,
    private val getUserPreferencesUseCase: GetUserPreferencesUseCase,
    private val saveUserPreferencesUseCase: SaveUserPreferencesUseCase,
    private val locationTracker: LocationTracker
) : ViewModel() {

    private val _uiState = MutableStateFlow(MapUiState())
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()

    init {
        fetchLocation()
        observePreferences()
    }

    fun fetchLocation() {
        viewModelScope.launch {
            val loc = locationTracker.getCurrentLocation()
            if (loc != null) {
                _uiState.update { it.copy(userLocation = loc) }
            }
            observeIncidents()
        }
    }

    private fun observePreferences() {
        viewModelScope.launch {
            getUserPreferencesUseCase().collect { prefs ->
                _uiState.update {
                    it.copy(
                        preferences = prefs,
                        searchRadiusKm = prefs.searchRadiusKm,
                        selectedCategory = prefs.selectedCategory,
                        mapStyleNumber = prefs.mapStyleNumber
                    )
                }
                observeIncidents()
            }
        }
    }

    fun onCategoryFilterSelected(category: String?) {
        viewModelScope.launch {
            saveUserPreferencesUseCase.setCategory(category)
        }
    }

    fun onRadiusChanged(radiusKm: Double) {
        viewModelScope.launch {
            saveUserPreferencesUseCase.setRadius(radiusKm)
        }
    }

    private fun observeIncidents() {
        val loc = _uiState.value.userLocation
        val radius = _uiState.value.searchRadiusKm
        val cat = _uiState.value.selectedCategory

        getNearbyIncidentsUseCase(loc.first, loc.second, radius, cat)
            .onStart { _uiState.update { it.copy(isLoading = true) } }
            .onEach { list ->
                _uiState.update { it.copy(incidents = list, isLoading = false) }
            }
            .catch { err ->
                _uiState.update { it.copy(isLoading = false, error = err.message) }
            }
            .launchIn(viewModelScope)
    }
}
