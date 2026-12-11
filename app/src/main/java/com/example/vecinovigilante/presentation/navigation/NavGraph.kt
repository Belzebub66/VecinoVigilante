package com.example.vecinovigilante.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.vecinovigilante.presentation.auth.AuthScreen
import com.example.vecinovigilante.presentation.auth.AuthViewModel
import com.example.vecinovigilante.presentation.detail.IncidentDetailScreen
import com.example.vecinovigilante.presentation.detail.IncidentDetailViewModel
import com.example.vecinovigilante.presentation.map.MapScreen
import com.example.vecinovigilante.presentation.map.MapViewModel
import com.example.vecinovigilante.presentation.newreport.NewReportScreen
import com.example.vecinovigilante.presentation.newreport.NewReportViewModel
import com.example.vecinovigilante.presentation.settings.SettingsScreen
import com.example.vecinovigilante.presentation.settings.SettingsViewModel

@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String = NavRoutes.Auth.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(NavRoutes.Auth.route) {
            val authViewModel: AuthViewModel = hiltViewModel()
            AuthScreen(
                viewModel = authViewModel,
                onAuthSuccess = {
                    navController.navigate(NavRoutes.Map.route) {
                        popUpTo(NavRoutes.Auth.route) { inclusive = true }
                    }
                }
            )
        }

        composable(NavRoutes.Map.route) {
            val mapViewModel: MapViewModel = hiltViewModel()
            MapScreen(
                viewModel = mapViewModel,
                onNavigateToNewReport = { navController.navigate(NavRoutes.NewReport.route) },
                onNavigateToSettings = { navController.navigate(NavRoutes.Settings.route) },
                onNavigateToDetail = { incidentId ->
                    navController.navigate(NavRoutes.IncidentDetail.createRoute(incidentId))
                }
            )
        }

        composable(NavRoutes.NewReport.route) {
            val newReportViewModel: NewReportViewModel = hiltViewModel()
            NewReportScreen(
                viewModel = newReportViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = NavRoutes.IncidentDetail.route,
            arguments = listOf(navArgument("incidentId") { type = NavType.StringType })
        ) {
            val detailViewModel: IncidentDetailViewModel = hiltViewModel()
            IncidentDetailScreen(
                viewModel = detailViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(NavRoutes.Settings.route) {
            val settingsViewModel: SettingsViewModel = hiltViewModel()
            SettingsScreen(
                viewModel = settingsViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToAuth = {
                    navController.navigate(NavRoutes.Auth.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}
