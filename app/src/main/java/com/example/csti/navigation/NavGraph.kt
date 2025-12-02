package com.example.csti.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.csti.model.SharedUserViewModel
import com.example.csti.view.*

@Composable
fun NavGraph(navController: NavHostController, sharedUserViewModel: SharedUserViewModel) {
    NavHost(navController = navController, startDestination = "login") {
        composable("login") { LoginScreen(navController, sharedUserViewModel = sharedUserViewModel) }
        composable("MainScreen") { MainScreen(navController) }
        composable("MainScreenAdmin") { MainScreenAdmin(navController) }
        composable("misReportesAdmin") { MisReportesAdmin(navController) }
        composable("GestionUsuarioView") { GestionUsuarioView(navController) }
        composable("misReportes") { MisReportesScreen(navController, sharedUserViewModel = sharedUserViewModel) }
        composable("DetalleReporteScreen/{idSolicitud}?fromMisReportes={fromMisReportes}") { backStackEntry ->
            val idSolicitud = backStackEntry.arguments?.getString("idSolicitud") ?: return@composable
            val fromMisReportes = backStackEntry.arguments?.getString("fromMisReportes")?.toBoolean() ?: false
            DetalleReporteScreen(
                navController = navController,
                solicitudId = idSolicitud,
                fromMisReportes = fromMisReportes
            )
        }
        composable("DetalleReporteAdminScreen/{idSolicitud}") { backStackEntry ->
            val idSolicitud = backStackEntry.arguments?.getString("idSolicitud") ?: return@composable
            DetalleReporteAdminScreen(navController = navController, solicitudId = idSolicitud, sharedUserViewModel = sharedUserViewModel)
        }
        composable("DetalleUsuarioScreen/{usuarioId}") { backStackEntry ->
            val usuarioId = backStackEntry.arguments?.getString("usuarioId") ?: return@composable
            DetalleUsuarioScreen(navController = navController, usuarioId = usuarioId)
        }
        composable("NuevoUsuarioView") { NuevoUsuarioView(navController) }

        // Add the ReporteSistema composable
        composable("ReporteSistema") {
            ReporteSistema(navController)
        }
        composable("AssignUserScreen/{solicitudId}") { backStackEntry ->
            val solicitudId = backStackEntry.arguments?.getString("solicitudId") ?: ""
            AssignUserScreen(navController = navController, solicitudId = solicitudId)
        }
    }
}
