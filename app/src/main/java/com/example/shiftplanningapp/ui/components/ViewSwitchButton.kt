package com.example.shiftplanningapp.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import com.example.shiftplanningapp.navigation.NavRoutes

@Composable
fun ViewSwitchButton(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    val routes = listOf(
        NavRoutes.Home,
        NavRoutes.Calendar,
        NavRoutes.Profile,
        NavRoutes.ShiftOverview,
        NavRoutes.Login,
        NavRoutes.PasswordReset,
        NavRoutes.Register
    )

    val currentRoute =
        navController.currentBackStackEntry?.destination?.route ?: NavRoutes.Home

    Box(modifier) {
        Button(onClick = { expanded = true }) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(currentRoute)
                Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            routes.forEach { route ->
                DropdownMenuItem(
                    text = { Text(route) },
                    onClick = {
                        navController.navigate(route) {
                            launchSingleTop = true
                        }
                        expanded = false
                    }
                )
            }
        }
    }
}
