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


    val authVM = vmManager.authVM
    val context = LocalContext.current
    val pwResetResult by authVM.pwResetResult.collectAsState()

    LaunchedEffect(pwResetResult) {
        pwResetResult?.let { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()

            // If success, navigate to Login
            if (message.contains("success", ignoreCase = true)) {
                navController.navigate(NavRoutes.Login)
            }

            // Reset ViewModel state after handling
            authVM.clearPwResetState()
        }
    }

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
                value = authVM.pwResetUsername,
                onValueChange = { authVM.pwResetUsername = it },
                label = { Text("Username") },
                modifier = Modifier.fillMaxWidth(),
                enabled = true
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = authVM.pwResetNewPassword,
                onValueChange = { authVM.pwResetNewPassword = it },
                label = { Text("New Password") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = authVM.pwResetRepeatPassword,
                onValueChange = { authVM.pwResetRepeatPassword = it },
                label = { Text("Re-enter password") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(20.dp))

            Button(
                onClick = {
                    //local checks empty fields, pw mactch re-pw
                    if (authVM.pwResetUsername.isBlank() ||
                        authVM.pwResetNewPassword.isBlank() ||
                        authVM.pwResetRepeatPassword.isBlank()) {
                        Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    if (authVM.pwResetNewPassword != authVM.pwResetRepeatPassword) {
                        Toast.makeText(context, "Passwords do not match", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    authVM.broadcastPasswordReset()

                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Confirm") }
        }
    }
}