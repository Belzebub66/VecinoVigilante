package com.example.vecinovigilante.presentation.detail

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.vecinovigilante.domain.model.IncidentStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IncidentDetailScreen(
    viewModel: IncidentDetailViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val incident = uiState.incident

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle de Incidencia") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Atrás")
                    }
                }
            )
        }
    ) { padding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (incident == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("Incidencia no encontrada")
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = incident.title,
                    style = MaterialTheme.typography.headlineSmall
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AssistChip(
                        onClick = { },
                        label = { Text("Categoría: ${incident.category}") }
                    )
                    SuggestionChip(
                        onClick = { },
                        label = { Text("Estado: ${incident.status.name}") }
                    )
                }

                Text(
                    text = incident.description,
                    style = MaterialTheme.typography.bodyLarge
                )

                if (!incident.imageUrl.isNullOrBlank()) {
                    Text(
                        text = "Evidencia Fotográfica:",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Card(modifier = Modifier.fillMaxWidth()) {
                        AsyncImage(
                            model = incident.imageUrl,
                            contentDescription = "Evidencia",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(240.dp)
                        )
                    }
                }

                HorizontalDivider()

                Text(
                    text = "Validación Comunitaria:",
                    style = MaterialTheme.typography.titleMedium
                )

                val hasVoted = incident.userVotedIds.contains(uiState.currentUserId)

                Button(
                    onClick = viewModel::vote,
                    enabled = !hasVoted,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.ThumbUp, contentDescription = "Votar")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (hasVoted) "Ya respaldaste este reporte (${incident.upvotesCount})" else "Respaldar reporte (${incident.upvotesCount} votos)")
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Cambiar Estado de la Incidencia:",
                    style = MaterialTheme.typography.titleMedium
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { viewModel.updateStatus(IncidentStatus.PENDING) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Pendiente")
                    }
                    OutlinedButton(
                        onClick = { viewModel.updateStatus(IncidentStatus.IN_REVIEW) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Revisión")
                    }
                    OutlinedButton(
                        onClick = { viewModel.updateStatus(IncidentStatus.RESOLVED) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Resuelto")
                    }
                }

                if (uiState.error != null) {
                    Text(
                        text = uiState.error ?: "",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}
