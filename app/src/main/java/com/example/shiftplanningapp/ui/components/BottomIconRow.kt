package com.example.shiftplanningapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.NavigationRail
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.shiftplanningapp.navigation.NavRoutes
import com.example.shiftplanningapp.viewmodel.MainViewModel

@Composable
fun BottomIconRow(vm: MainViewModel,navController: NavHostController) {
    Box(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
        // Bottom Left - Calendar Button
        IconButton(
            onClick = { navController.navigate(NavRoutes.Calendar)  },
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(32.dp)
                .background(Color.LightGray, RoundedCornerShape(8.dp))
                .size(60.dp)
        ) {
            Icon(Icons.Default.CalendarToday, contentDescription = "Calendar")
        }

        // Bottom Center - Shift Overview
        IconButton(
            onClick = { navController.navigate(NavRoutes.ShiftOverview) },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp)
                .background(Color.LightGray, RoundedCornerShape(8.dp))
                .size(60.dp)
        ) {
            Icon(Icons.Default.AssignmentTurnedIn, contentDescription = "Shift Overview")
        }

        // Bottom Right - Profile Button
        IconButton(
            onClick = { navController.navigate(NavRoutes.Profile) },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(32.dp)
                .background(Color.LightGray, RoundedCornerShape(8.dp))
                .size(60.dp)
        ) {
            Icon(Icons.Default.Person, contentDescription = "Profile")
        }
    }
}
