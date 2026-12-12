package com.example.vecinovigilante.presentation.detail

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.vecinovigilante.domain.model.IncidentStatus
import com.example.vecinovigilante.presentation.common.CategoryTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IncidentDetailScreen(
    viewModel: IncidentDetailViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val incident = uiState.incident
    var showDeleteDialog by remember { mutableStateOf(false) }

    val isAuthor = incident != null && (incident.authorId == uiState.currentUserId)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle de Incidencia") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Atrás")
                    }
                },
                actions = {
                    if (isAuthor) {
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Eliminar incidencia",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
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

                val categoryColor = CategoryTheme.getCategoryColor(incident.category)
                val statusBg = CategoryTheme.getStatusColor(incident.status)
                val statusText = CategoryTheme.getStatusContentColor(incident.status)
                val statusLabel = CategoryTheme.getStatusLabel(incident.status)

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AssistChip(
                        onClick = { },
                        label = { Text("Categoría: ${incident.category}", color = Color.White) },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = categoryColor
                        )
                    )
                    SuggestionChip(
                        onClick = { },
                        label = { Text("Estado: $statusLabel", color = statusText) },
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            containerColor = statusBg
                        )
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

                if (uiState.isAnonymous && !isAuthor) {
                    Text(
                        text = "Aviso: Los usuarios anónimos no pueden votar en incidencias creadas por otros usuarios. Debe de crear sesión para poder participar.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Button(
                    onClick = viewModel::vote,
                    enabled = !hasVoted && (!uiState.isAnonymous || isAuthor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.ThumbUp, contentDescription = "Votar")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (hasVoted) "Ya respaldaste este reporte (${incident.upvotesCount})" else "Respaldar reporte (${incident.upvotesCount} votos)")
                }

                if (isAuthor) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Cambiar Estado de la Incidencia:",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.updateStatus(IncidentStatus.PENDING) },
                            colors = if (incident.status == IncidentStatus.PENDING) {
                                ButtonDefaults.buttonColors(
                                    containerColor = CategoryTheme.getStatusColor(IncidentStatus.PENDING),
                                    contentColor = CategoryTheme.getStatusContentColor(IncidentStatus.PENDING)
                                )
                            } else {
                                ButtonDefaults.outlinedButtonColors()
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Pendiente")
                        }
                        Button(
                            onClick = { viewModel.updateStatus(IncidentStatus.IN_REVIEW) },
                            colors = if (incident.status == IncidentStatus.IN_REVIEW) {
                                ButtonDefaults.buttonColors(
                                    containerColor = CategoryTheme.getStatusColor(IncidentStatus.IN_REVIEW),
                                    contentColor = CategoryTheme.getStatusContentColor(IncidentStatus.IN_REVIEW)
                                )
                            } else {
                                ButtonDefaults.outlinedButtonColors()
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Revisión")
                        }
                        Button(
                            onClick = { viewModel.updateStatus(IncidentStatus.RESOLVED) },
                            colors = if (incident.status == IncidentStatus.RESOLVED) {
                                ButtonDefaults.buttonColors(
                                    containerColor = CategoryTheme.getStatusColor(IncidentStatus.RESOLVED),
                                    contentColor = CategoryTheme.getStatusContentColor(IncidentStatus.RESOLVED)
                                )
                            } else {
                                ButtonDefaults.outlinedButtonColors()
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Resuelto")
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { showDeleteDialog = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Eliminar esta incidencia")
                    }
                } else {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Estado actual: $statusLabel",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Nota: Solo el usuario que creó esta incidencia puede modificar su estado.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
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

        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text("Eliminar incidencia") },
                text = { Text("¿Estás seguro de que deseas eliminar este reporte? Esta acción borrará la incidencia de forma permanente.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showDeleteDialog = false
                            viewModel.deleteIncident(onNavigateBack)
                        }
                    ) {
                        Text("Eliminar", color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}
