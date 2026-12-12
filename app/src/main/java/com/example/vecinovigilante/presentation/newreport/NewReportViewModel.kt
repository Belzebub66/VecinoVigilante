package com.example.vecinovigilante.presentation.newreport

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.vecinovigilante.data.location.LocationTracker
import com.example.vecinovigilante.domain.repository.AuthRepository
import com.example.vecinovigilante.domain.usecase.CreateReportUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import javax.inject.Inject

@HiltViewModel
class NewReportViewModel @Inject constructor(
    private val createReportUseCase: CreateReportUseCase,
    private val locationTracker: LocationTracker,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(NewReportUiState())
    val uiState: StateFlow<NewReportUiState> = _uiState.asStateFlow()

    init {
        fetchGpsLocation()
        checkAnonymous()
    }

    private fun checkAnonymous() {
        val session = authRepository.getCurrentUserSession()
        val isAnon = session?.isAnonymous == true || session == null
        _uiState.update { it.copy(isAnonymous = isAnon) }
    }

    fun onTitleChanged(title: String) {
        _uiState.update { it.copy(title = title, error = null) }
    }

    fun onDescriptionChanged(desc: String) {
        _uiState.update { it.copy(description = desc, error = null) }
    }

    fun onCategorySelected(category: String) {
        _uiState.update { it.copy(category = category, error = null) }
    }

    fun fetchGpsLocation() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingLocation = true) }
            val loc = locationTracker.getCurrentLocation()
            if (loc != null) {
                _uiState.update { it.copy(latitude = loc.first, longitude = loc.second, isLoadingLocation = false) }
            } else {
                _uiState.update { it.copy(isLoadingLocation = false, error = "No se pudo obtener la ubicación GPS automáticamente") }
            }
        }
    }

    fun onImageCaptured(bitmap: Bitmap) {
        viewModelScope.launch {
            val stream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, stream)
            _uiState.update { it.copy(imageBytes = stream.toByteArray()) }
        }
    }

    fun onRemoveImage() {
        _uiState.update { it.copy(imageBytes = null) }
    }

    fun onPermissionError(message: String) {
        _uiState.update { it.copy(error = message) }
    }

    fun submitReport() {
        val state = _uiState.value
        if (state.isAnonymous) {
            _uiState.update { it.copy(error = "Aviso: Los usuarios anónimos no pueden crear nuevas incidencias ni votar en las que creen otros usuarios. Debe de crear sesión para poder participar.") }
            return
        }

        val lat = state.latitude ?: -12.046374
        val lon = state.longitude ?: -77.042793

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null) }
            val result = createReportUseCase(
                title = state.title,
                description = state.description,
                category = state.category,
                latitude = lat,
                longitude = lon,
                imageBytes = state.imageBytes
            )
            result.onSuccess {
                _uiState.update { it.copy(isSubmitting = false, isSuccess = true) }
            }.onFailure { err ->
                _uiState.update { it.copy(isSubmitting = false, error = err.message ?: "Error al guardar reporte") }
            }
        }
    }
}
