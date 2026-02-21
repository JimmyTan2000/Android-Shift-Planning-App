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

    val serverMessage by authVM.serverMessage.collectAsState()
    val uiError by authVM.uiError.collectAsState()

    var username by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var rePass by remember { mutableStateOf("") }

    LaunchedEffect(uiError) {
        uiError?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            authVM.clearMessages()
        }
    }

    LaunchedEffect(serverMessage) {
        serverMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            if (msg.contains("successfully", ignoreCase = true)) {
                navController.navigate(NavRoutes.Login)
            }
            authVM.clearMessages()
        }
    }

    Column(Modifier.fillMaxSize().background(Color.White), horizontalAlignment = Alignment.CenterHorizontally) {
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
                    authVM.attemptPasswordReset(username, pass, rePass)
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Confirm") }
        }
    }
}