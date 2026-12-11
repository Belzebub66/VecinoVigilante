package com.example.vecinovigilante.presentation.common

import androidx.compose.ui.graphics.Color
import com.example.vecinovigilante.domain.model.IncidentStatus

object CategoryTheme {
    fun getCategoryColor(category: String?): Color {
        return when (category?.trim()?.lowercase()) {
            "seguridad" -> Color(0xFFE53935) // Rojo
            "alumbrado" -> Color(0xFFFFB300) // Amarillo / Dorado
            "basura" -> Color(0xFF8D6E63) // Café
            "servicios" -> Color(0xFF1E88E5) // Azul
            "vías", "vias" -> Color(0xFF8E24AA) // Morado
            "otros" -> Color(0xFF00897B) // Teal / Verde Agua
            else -> Color(0xFF5E35B1) // Deep Purple por defecto
        }
    }

    fun getCategoryColorInt(category: String?): Int {
        return when (category?.trim()?.lowercase()) {
            "seguridad" -> android.graphics.Color.parseColor("#E53935")
            "alumbrado" -> android.graphics.Color.parseColor("#FFB300")
            "basura" -> android.graphics.Color.parseColor("#8D6E63")
            "servicios" -> android.graphics.Color.parseColor("#1E88E5")
            "vías", "vias" -> android.graphics.Color.parseColor("#8E24AA")
            "otros" -> android.graphics.Color.parseColor("#00897B")
            else -> android.graphics.Color.parseColor("#5E35B1")
        }
    }

    fun getStatusColor(status: IncidentStatus): Color {
        return when (status) {
            IncidentStatus.PENDING -> Color(0xFFE53935) // Rojo para Pendiente
            IncidentStatus.IN_REVIEW -> Color(0xFFFBC02D) // Amarillo para Revisión
            IncidentStatus.RESOLVED -> Color(0xFF4CAF50) // Verde para Resuelto
        }
    }

    fun getStatusContentColor(status: IncidentStatus): Color {
        return when (status) {
            IncidentStatus.PENDING -> Color.White
            IncidentStatus.IN_REVIEW -> Color.Black
            IncidentStatus.RESOLVED -> Color.White
        }
    }

    fun getStatusLabel(status: IncidentStatus): String {
        return when (status) {
            IncidentStatus.PENDING -> "Pendiente"
            IncidentStatus.IN_REVIEW -> "Revisión"
            IncidentStatus.RESOLVED -> "Resuelto"
        }
    }
}
