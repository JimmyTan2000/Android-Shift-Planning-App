package com.example.shiftplanningapp.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.shiftplanningapp.ui.screens.*
import com.example.shiftplanningapp.viewmodel.MainViewModel

@Composable
fun AppNavGraph(navController: NavHostController, mainViewModel: MainViewModel) {
    NavHost(navController = navController, startDestination = NavRoutes.Login) {
        composable(NavRoutes.Home) { HomeScreen(mainViewModel, navController) }
        composable(NavRoutes.Login) { LoginScreen(mainViewModel, navController) }
        composable(NavRoutes.Register) { RegisterScreen(mainViewModel, navController) }
        composable(NavRoutes.Profile) { ProfileScreen(mainViewModel, navController) }
        composable(NavRoutes.Calendar) { CalendarScreen(mainViewModel, navController) }
        composable(NavRoutes.ShiftOverview) { ShiftOverviewScreen(mainViewModel, navController) }
        composable(NavRoutes.PasswordReset) { PasswordResetScreen(mainViewModel,navController) }
        composable(NavRoutes.AdminDashboard) { AdminDashboardScreen(mainViewModel, navController) }
    }
}
