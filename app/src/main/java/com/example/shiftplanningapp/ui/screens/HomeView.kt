package com.example.shiftplanningapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shiftplanningapp.viewmodel.MainViewModel

@Composable
fun HomeView(vm: MainViewModel) {
    Box(Modifier.fillMaxSize().background(Color.White)) {
        // Top Bar
        Box(Modifier.fillMaxWidth().background(Color(0xFF222222)).padding(16.dp)) {
            Text("Shift Planner", fontSize = 24.sp, color = Color.White, modifier = Modifier.align(Alignment.Center))
        }

        // Center Content
        Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {

            // Logo
            Box(
                modifier = Modifier.size(100.dp).background(Color.Transparent),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.AccessTime, "Logo", tint = Color(0xFF2E7D32), modifier = Modifier.size(80.dp))
                Icon(Icons.Default.Settings, null, tint = Color(0xFF2E7D32), modifier = Modifier.size(100.dp))
            }

            Spacer(Modifier.height(30.dp))

            // FIX: loggedInUser is just a String, so we use it directly.
            Text("Welcome, ${vm.loggedInUser}", fontSize = 28.sp)
        }

        // Bottom Left - Calendar Button
        IconButton(
            onClick = { vm.selectedView = "Calendar" },
            modifier = Modifier.align(Alignment.BottomStart).padding(32.dp)
                .background(Color.LightGray, RoundedCornerShape(8.dp)).size(60.dp)
        ) {
            Icon(Icons.Default.CalendarToday, contentDescription = "Calendar")
        }

        // Bottom Right - Profile Button
        IconButton(
            onClick = { vm.selectedView = "Profile" },
            modifier = Modifier.align(Alignment.BottomEnd).padding(32.dp)
                .background(Color.LightGray, RoundedCornerShape(8.dp)).size(60.dp)
        ) {
            Icon(Icons.Default.Person, contentDescription = "Profile")
        }
    }
}