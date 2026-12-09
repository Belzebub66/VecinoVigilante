package com.example.vecinovigilante.presentation.navigation

sealed class NavRoutes(val route: String) {
    object Auth : NavRoutes("auth")
    object Map : NavRoutes("map")
    object NewReport : NavRoutes("new_report")
    object Settings : NavRoutes("settings")
    object IncidentDetail : NavRoutes("incident_detail/{incidentId}") {
        fun createRoute(incidentId: String) = "incident_detail/$incidentId"
    }
}
