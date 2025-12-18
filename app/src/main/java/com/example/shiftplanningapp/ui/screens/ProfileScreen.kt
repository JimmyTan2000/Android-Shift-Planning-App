package com.example.shiftplanningapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
// IMPORT THESE TO FIX ERRORS
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.shiftplanningapp.navigation.NavRoutes
import com.example.shiftplanningapp.ui.components.TopBar
import com.example.shiftplanningapp.ui.components.ViewSwitchButton
import com.example.shiftplanningapp.viewmodel.MainViewModel

@Composable
fun ProfileScreen(vm: MainViewModel,navController: NavHostController) {
    val user = vm.loggedInUser


    Column(Modifier.fillMaxSize().background(Color.White)) {

        ViewSwitchButton(navController)
        // Top Bar
        TopBar(
            showBack = true,
            title = "Shift Planner",
            onBack = { navController.navigate(NavRoutes.Home) }
        )


        // Profile Content
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(Icons.Default.AccountCircle, contentDescription = null, modifier = Modifier.size(120.dp))
            Spacer(Modifier.height(20.dp))

            // FIX: Just using the string directly
            Text("Username: $user", fontSize = 18.sp)

            Spacer(Modifier.height(40.dp))

            Button(
                onClick = { navController.navigate(NavRoutes.PasswordReset)},
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                modifier = Modifier.width(200.dp)
            ) { Text("Change Password") }

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = {
                    navController.navigate(NavRoutes.Login)
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
                modifier = Modifier.width(200.dp)
            ) { Text("Logout") }
        }
    }
}