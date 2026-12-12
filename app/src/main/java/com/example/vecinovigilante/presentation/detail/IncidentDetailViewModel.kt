package com.example.vecinovigilante.presentation.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.vecinovigilante.data.remote.SupabaseRemoteDataSource
import com.example.vecinovigilante.domain.model.IncidentStatus
import com.example.vecinovigilante.domain.usecase.DeleteIncidentUseCase
import com.example.vecinovigilante.domain.usecase.GetNearbyIncidentsUseCase
import com.example.vecinovigilante.domain.usecase.UpdateIncidentStatusUseCase
import com.example.vecinovigilante.domain.usecase.VoteIncidentUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class IncidentDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getNearbyIncidentsUseCase: GetNearbyIncidentsUseCase,
    private val voteIncidentUseCase: VoteIncidentUseCase,
    private val updateIncidentStatusUseCase: UpdateIncidentStatusUseCase,
    private val deleteIncidentUseCase: DeleteIncidentUseCase,
    private val remoteDataSource: SupabaseRemoteDataSource
) : ViewModel() {

    private val incidentId: String = checkNotNull(savedStateHandle["incidentId"])

    private val _uiState = MutableStateFlow(IncidentDetailUiState(currentUserId = remoteDataSource.getCurrentUserId()))
    val uiState: StateFlow<IncidentDetailUiState> = _uiState.asStateFlow()

    init {
        loadDetail()
        checkAnonymous()
    }

    private fun checkAnonymous() {
        val session = remoteDataSource.getCurrentUserSession()
        val isAnon = session?.isAnonymous == true || session == null || _uiState.value.currentUserId.startsWith("anon_")
        _uiState.update { it.copy(isAnonymous = isAnon) }
    }

    fun loadDetail() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            getNearbyIncidentsUseCase(0.0, 0.0, 100000.0, null).collect { list ->
                val match = list.find { it.id == incidentId }
                _uiState.update { it.copy(incident = match, isLoading = false) }
            }
        }
    }

    fun vote() {
        val current = _uiState.value.incident ?: return
        val userId = _uiState.value.currentUserId
        val isAnon = _uiState.value.isAnonymous
        if (isAnon && current.authorId != userId) {
            _uiState.update { it.copy(error = "Aviso: Los usuarios anónimos no pueden votar en incidencias creadas por otros usuarios. Debe de crear sesión para poder participar.") }
            return
        }
        viewModelScope.launch {
            voteIncidentUseCase(current.id, userId)
                .onSuccess { updated ->
                    _uiState.update { it.copy(incident = updated) }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(error = err.message) }
                }
        }
    }

    fun updateStatus(newStatus: IncidentStatus) {
        val current = _uiState.value.incident ?: return
        val userId = _uiState.value.currentUserId
        viewModelScope.launch {
            updateIncidentStatusUseCase(current.id, newStatus, userId)
                .onSuccess { updated ->
                    _uiState.update { it.copy(incident = updated, error = null) }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(error = err.message) }
                }
        }
    }

    fun deleteIncident(onSuccess: () -> Unit) {
        val current = _uiState.value.incident ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            deleteIncidentUseCase(current.id)
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false, isDeleted = true) }
                    onSuccess()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, error = err.message) }
                }
        }
    }
}
