package com.example.shiftplanningapp.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.shiftplanningapp.navigation.NavRoutes
import com.example.shiftplanningapp.ui.components.AppTextField
import com.example.shiftplanningapp.ui.components.TopBar
import com.example.shiftplanningapp.model.Role
import com.example.shiftplanningapp.ui.components.LoadingOverlay
import com.example.shiftplanningapp.viewmodel.ViewModelManager

@Composable
fun RegisterScreen(vmManager: ViewModelManager, navController: NavHostController) {
    val authVM = vmManager.authVM
    val context = LocalContext.current

    // Observe ViewModel State (Business/Server State)
    val isRegistering by authVM.isRegistering.collectAsState()
    val serverMessage by authVM.serverMessage.collectAsState()
    val uiError by authVM.uiError.collectAsState()

    // Local UI State (Dumb View State)
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf(Role.USER) }
    var expanded by remember { mutableStateOf(false) }

    // React to Local UI Errors (Validation failures from ViewModel)
    LaunchedEffect(uiError) {
        uiError?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            authVM.clearMessages()
        }
    }

    // React to Server Responses
    LaunchedEffect(serverMessage) {
        serverMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()

            // Navigate if registration was successful
            if (msg.contains("successfully", ignoreCase = true)) {
                navController.navigate(NavRoutes.Login)
            }

            // Clear the state so it doesn't trigger again on recomposition
            authVM.clearMessages()
        }
    }

    Column(
        Modifier.fillMaxSize().background(Color.White),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TopBar(showBack = true, title = "Register", onBack = { navController.navigate(NavRoutes.Login) })

        Spacer(Modifier.height(30.dp))

        Column(modifier = Modifier.padding(32.dp)) {
            AppTextField(value = username, onValueChange = { username = it }, label = "Username")
            Spacer(Modifier.height(8.dp))

            AppTextField(value = password, onValueChange = { password = it }, label = "Password", isPassword = true)
            Spacer(Modifier.height(8.dp))

            AppTextField(value = confirmPassword, onValueChange = { confirmPassword = it }, label = "Confirm Password", isPassword = true)
            Spacer(Modifier.height(16.dp))

            // Role dropdown
            RoleDropdown(
                selectedRole = selectedRole,
                expanded = expanded,
                onClick = { expanded = true },
                onDismiss = { expanded = false },
                onSelect = { selectedRole = it; expanded = false }
            )

            Spacer(Modifier.height(30.dp))

            // Confirm button
            Button(
                onClick = {
                    // Send local state to the ViewModel
                    authVM.attemptRegister(username, password, confirmPassword, selectedRole)
                },
                enabled = !isRegistering,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Confirm")
            }
        }

        LoadingOverlay(
            isVisible = isRegistering,
            message = "Waiting for server response..."
        )
    }
}

@Composable
fun RoleDropdown(
    selectedRole: Role,
    expanded: Boolean,
    onClick: () -> Unit,
    onDismiss: () -> Unit,
    onSelect: (Role) -> Unit
) {
    Box(Modifier.fillMaxWidth()) {
        OutlinedButton(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
            Text("Role: ${selectedRole.name}")
            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
        }

        DropdownMenu(expanded = expanded, onDismissRequest = onDismiss) {
            DropdownMenuItem(text = { Text("USER") }, onClick = { onSelect(Role.USER) })
            DropdownMenuItem(text = { Text("ADMIN") }, onClick = { onSelect(Role.ADMIN) })
        }
    }
}