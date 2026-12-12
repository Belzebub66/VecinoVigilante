package com.example.vecinovigilante.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.vecinovigilante.domain.repository.AuthRepository
import com.example.vecinovigilante.domain.usecase.GetUserPreferencesUseCase
import com.example.vecinovigilante.domain.usecase.SaveUserPreferencesUseCase
import com.example.vecinovigilante.domain.usecase.SignOutUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val getUserPreferencesUseCase: GetUserPreferencesUseCase,
    private val saveUserPreferencesUseCase: SaveUserPreferencesUseCase,
    private val signOutUseCase: SignOutUseCase,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        observePreferences()
        observeSession()
    }

    private fun observePreferences() {
        viewModelScope.launch {
            getUserPreferencesUseCase().collect { prefs ->
                _uiState.update {
                    it.copy(
                        preferences = prefs,
                        radiusKm = prefs.searchRadiusKm.toFloat(),
                        selectedCategory = prefs.selectedCategory,
                        isDarkMode = prefs.isDarkMode,
                        mapStyleNumber = prefs.mapStyleNumber
                    )
                }
            }
        }
    }

    private fun observeSession() {
        viewModelScope.launch {
            val existing = authRepository.getCurrentUserSession()
            val isAnon = existing?.isAnonymous == true || existing == null
            _uiState.update { it.copy(session = existing, isAnonymous = isAnon) }

            authRepository.getCurrentSession().collect { session ->
                val isAnonSession = session?.isAnonymous == true || session == null
                _uiState.update {
                    it.copy(
                        session = session,
                        isAnonymous = isAnonSession
                    )
                }
            }
        }
    }

    fun onRadiusChanged(radius: Float) {
        _uiState.update { it.copy(radiusKm = radius) }
        viewModelScope.launch {
            saveUserPreferencesUseCase.setRadius(radius.toDouble())
        }
    }

    fun onCategoryChanged(category: String?) {
        _uiState.update { it.copy(selectedCategory = category) }
        viewModelScope.launch {
            saveUserPreferencesUseCase.setCategory(category)
        }
    }

    fun onDarkModeChanged(enabled: Boolean) {
        _uiState.update { it.copy(isDarkMode = enabled) }
        viewModelScope.launch {
            saveUserPreferencesUseCase.setDarkMode(enabled)
        }
    }

    fun onMapStyleNumberChanged(styleNumber: Int) {
        val clamped = styleNumber.coerceIn(1, 5)
        _uiState.update { it.copy(mapStyleNumber = clamped) }
        viewModelScope.launch {
            saveUserPreferencesUseCase.setMapStyleNumber(clamped)
        }
    }

    fun signOut(onSuccess: () -> Unit) {
        viewModelScope.launch {
            signOutUseCase().onSuccess {
                onSuccess()
            }
        }
    }
}
