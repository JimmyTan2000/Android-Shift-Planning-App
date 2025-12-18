package com.example.shiftplanningapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.shiftplanningapp.ui.components.BottomIconRow
import com.example.shiftplanningapp.ui.components.TopBar
import com.example.shiftplanningapp.ui.components.ViewSwitchButton
import com.example.shiftplanningapp.viewmodel.MainViewModel

@Composable
fun HomeScreen(vm: MainViewModel,navController: NavHostController) {




    Column(Modifier.fillMaxWidth().background(Color.White)) {


        ViewSwitchButton(navController)

        // Top Bar
        TopBar(
            showBack = false,
            title = "Shift Planner"
        )


        // Center Content
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ){

            // Logo (Box for overlapping feature)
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

        BottomIconRow(vm,navController)

    }
}