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
import androidx.navigation.NavHostController
import com.example.shiftplanningapp.navigation.NavRoutes
import com.example.shiftplanningapp.ui.components.TopBar
import com.example.shiftplanningapp.viewmodel.ViewModelManager

@Composable
fun PasswordResetScreen(vmManager: ViewModelManager, navController: NavHostController) {

    var username by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var rePass by remember { mutableStateOf("") }
    val context = LocalContext.current

    Column(Modifier.fillMaxSize().background(Color.White), horizontalAlignment = Alignment.CenterHorizontally) {

        // CHANGED: Replaced manual header with TopBar to support the Back button
        TopBar(
            showBack = true,
            title = "Password Reset",
            onBack = { navController.navigate(NavRoutes.Profile) }
        )

        Spacer(Modifier.height(50.dp))

        Column(Modifier.padding(32.dp)) {
            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Username") },
                modifier = Modifier.fillMaxWidth(),
                enabled = true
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
                        Toast.makeText(context, "Passwords do not match", Toast.LENGTH_SHORT).show()
                    } else {
                        // CHANGED: Call the real function in ViewModel
                        // Note: passing 'email' variable because that's the text field name,
                        // but we should type the username "Jimmy" there.
                        val success = vmManager.authVM.resetPassword(username, pass)

                        if (success) {
                            Toast.makeText(context, "Password updated successfully!", Toast.LENGTH_SHORT).show()
                            navController.navigate(NavRoutes.Login)
                        } else {
                            Toast.makeText(context, "User not found. (Try 'Jimmy')", Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Confirm") }
        }
    }
}