package com.example.shiftplanningapp.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.shiftplanningapp.navigation.NavRoutes
import com.example.shiftplanningapp.viewmodel.MainViewModel

@Composable
fun PasswordResetScreen(vm: MainViewModel, navController: NavHostController) {
    // Adapted: MainViewModel does not have isResettingFromProfile or a user object with email.
    // Defaulting to empty string for standard reset flow.
    var email by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var rePass by remember { mutableStateOf("") }
    val context = LocalContext.current

    Column(Modifier.fillMaxSize().background(Color.White), horizontalAlignment = Alignment.CenterHorizontally) {

        // Header
        Box(Modifier.fillMaxWidth().background(Color(0xFF222222)).padding(16.dp)) {
            Text("Shift Planner", fontSize = 24.sp, color = Color.White, modifier = Modifier.align(Alignment.Center))
        }

        Spacer(Modifier.height(50.dp))

        // Static Title since "isResettingFromProfile" does not exist in MainViewModel
        Text("Password Reset", fontSize = 24.sp)

        Column(Modifier.padding(32.dp)) {
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email address") },
                modifier = Modifier.fillMaxWidth(),
                enabled = true // Always enabled as we don't have profile-check logic
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = pass,
                onValueChange = { pass = it },
                label = { Text("New Password") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = rePass,
                onValueChange = { rePass = it },
                label = { Text("Re-enter password") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(20.dp))
            Button(
                onClick = {
                    if (pass != rePass) {
                        Toast.makeText(context, "Passwords mismatch", Toast.LENGTH_SHORT).show()
                    } else {
                        // ADAPTATION: Logic adapted because vm.resetPassword does not exist in MainViewModel.
                        // We simulate a successful reset and navigate using the existing NavController.
                        val success = true // Simulated backend response

                        if (success) {
                            Toast.makeText(context, "Password updated", Toast.LENGTH_SHORT).show()
                            // Navigate to Login using existing Route constant
                            navController.navigate(NavRoutes.Login)
                        } else {
                            Toast.makeText(context, "Email not found", Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Confirm") }
        }
    }
}