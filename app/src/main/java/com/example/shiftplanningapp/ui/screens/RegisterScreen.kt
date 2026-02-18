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
import com.example.shiftplanningapp.model.MessageType
import com.example.shiftplanningapp.navigation.NavRoutes
import com.example.shiftplanningapp.ui.components.AppTextField
import com.example.shiftplanningapp.ui.components.TopBar
import com.example.shiftplanningapp.model.Role
import com.example.shiftplanningapp.model.SocketMessage
import com.example.shiftplanningapp.ui.components.LoadingOverlay
import com.example.shiftplanningapp.viewmodel.ViewModelManager


//TODO:after server-db connection is stable, rework self-maintained states with vm, and rework button check logic with server
//ideally: VM stores current username,password etc. Server holds the remote one
@Composable
fun RegisterScreen(vmManager: ViewModelManager, navController: NavHostController) {
    val authVM = vmManager.authVM
    val context = LocalContext.current

    val isRegistering by authVM.isRegistering.collectAsState()
    val registerResult by authVM.registerResult.collectAsState()

    //pure UI state only needed in this one screen
    var expanded by remember { mutableStateOf(false) }



    // React to server response
    LaunchedEffect(registerResult) {

        registerResult?.let { message ->

            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()

            if (message.contains("success", ignoreCase = true)) {
                navController.navigate(NavRoutes.Login)
            }
            //reset state after handling
            authVM.clearRegisterState()
        }
    }


    Column(
        Modifier.fillMaxSize().background(Color.White),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // TopBar with back arrow
        TopBar(showBack = true, title = "Register", onBack = { navController.navigate(NavRoutes.Login) })

        Spacer(Modifier.height(30.dp))

        Column(modifier = Modifier.padding(32.dp)) {
            AppTextField(value = authVM.registerUsername, onValueChange = { authVM.registerUsername = it }, label = "Username")
            Spacer(Modifier.height(8.dp))

            AppTextField(value = authVM.registerPassword, onValueChange = { authVM.registerPassword = it }, label = "Password", isPassword = true)
            Spacer(Modifier.height(8.dp))

            AppTextField(value = authVM.registerConfirmPassword, onValueChange = { authVM.registerConfirmPassword = it }, label = "Confirm Password", isPassword = true)
            Spacer(Modifier.height(16.dp))

            // Role dropdown
            RoleDropdown(
                selectedRole = authVM.registerSelectedRole,
                expanded = expanded,
                onClick = { expanded = true },
                onDismiss = { expanded = false },
                onSelect = { authVM.registerSelectedRole = it; expanded = false }
            )

            Spacer(Modifier.height(30.dp))

            // Confirm button
            Button(
                onClick = {
                    // 1. Check if passwords match
                    if (authVM.registerPassword != authVM.registerConfirmPassword) {
                        Toast.makeText(context, "Passwords do not match", Toast.LENGTH_SHORT).show()
                    }
                    // 2. Check if fields are empty
                    else if (authVM.registerUsername.isBlank() || authVM.registerPassword.isBlank()) {
                        Toast.makeText(context, "Please fill in all fields", Toast.LENGTH_SHORT).show()
                    }
                    // 3. changed existence check into server, render server response
                    else {
                        vmManager.authVM.broadcastRegister(authVM.registerUsername,authVM.registerPassword,authVM.registerSelectedRole)

                    }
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
                message = if (registerResult != null) registerResult!! else "Waiting for server response..."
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