package com.example.shiftplanningapp.ui.components

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.shiftplanningapp.navigation.NavRoutes
import com.example.shiftplanningapp.viewmodel.ViewModelManager

@Composable
fun LoginCard(vmManager: ViewModelManager, navController: NavHostController) {
    val authVM = vmManager.authVM
    val context = LocalContext.current

    // Observe ViewModel State
    val serverMessage by authVM.serverMessage.collectAsState()
    val uiError by authVM.uiError.collectAsState()

    // Local UI State (Dumb View)
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    // React to UI Errors (Validation)
    LaunchedEffect(uiError) {
        uiError?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            authVM.clearMessages()
        }
    }

    // React to Server Response
    LaunchedEffect(serverMessage) {
        serverMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            val isError = msg.contains("Invalid", ignoreCase = true)

            if (!isError && msg.contains("username=")) {
                navController.navigate(NavRoutes.Home) {
                    popUpTo(NavRoutes.Login) { inclusive = true }
                }
            }
            authVM.clearMessages()
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.LightGray)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
        ) {
            // Bind to LOCAL state now
            AppTextField(value = username, onValueChange = { username = it }, label = "Username")
            Spacer(Modifier.height(8.dp))
            AppTextField(value = password, onValueChange = { password = it }, label = "Password", isPassword = true)
            Spacer(Modifier.height(16.dp))

            Button(
                onClick = {
                    authVM.attemptLogin(username, password)
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Log in") }

            TextButton(onClick = { navController.navigate(NavRoutes.PasswordReset) }) {
                Text("Forgotten password?", color = Color.Red)
            }

            HorizontalDivider()
            Spacer(Modifier.height(8.dp))

            Button(
                onClick = { navController.navigate(NavRoutes.Register) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3F51B5)),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Create new account") }
        }
    }
}