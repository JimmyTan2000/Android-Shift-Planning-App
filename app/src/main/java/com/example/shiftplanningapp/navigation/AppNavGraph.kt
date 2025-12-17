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
        composable(NavRoutes.Home) { HomeView(mainViewModel, navController) }
        composable(NavRoutes.Login) { LoginView(mainViewModel, navController) }
        composable(NavRoutes.Register) { RegisterView(mainViewModel, navController) }
        composable(NavRoutes.Profile) { ProfileView(mainViewModel, navController) }
        composable(NavRoutes.Calendar) { CalendarView(mainViewModel, navController) }
        composable(NavRoutes.ShiftOverview) { ShiftOverviewView(mainViewModel, navController) }
    }
}
