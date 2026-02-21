package com.example.shiftplanningapp.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.shiftplanningapp.ui.screens.*
import com.example.shiftplanningapp.viewmodel.ViewModelManager

@Composable
fun AppNavGraph(navController: NavHostController, vmManager: ViewModelManager) {
    NavHost(navController = navController, startDestination = NavRoutes.Login) {
        composable(NavRoutes.Home) { HomeScreen(vmManager, navController) }
        composable(NavRoutes.Login) { LoginScreen(vmManager, navController) }
        composable(NavRoutes.Register) { RegisterScreen(vmManager, navController) }
        composable(NavRoutes.Profile) { ProfileScreen(vmManager, navController) }
        composable(NavRoutes.Calendar) { CalendarScreen(vmManager, navController) }
        composable(NavRoutes.ShiftOverview) { ShiftOverviewScreen(vmManager, navController) }
        composable(NavRoutes.PasswordReset) { PasswordResetScreen(vmManager,navController) }
        composable(NavRoutes.AdminDashboard) { AdminDashboardScreen(vmManager, navController) }
    }
}
