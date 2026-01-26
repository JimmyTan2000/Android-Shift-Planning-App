package com.example.shiftplanningapp.ui.screens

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
import com.example.shiftplanningapp.ui.components.ViewSwitchButton
import com.example.shiftplanningapp.viewmodel.MainViewModel
import com.example.shiftplanningapp.model.Role


@Composable
fun RegisterScreen(mainVM: MainViewModel,navController: NavHostController) {
//    var email by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    var selectedRole by remember { mutableStateOf(Role.USER) }
    val context = LocalContext.current

    Column(
        Modifier.fillMaxSize().background(Color.White),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {


        // TopBar with back arrow
        TopBar(showBack = true, title = "Register",onBack = {navController.navigate(NavRoutes.Login)})
        Spacer(Modifier.height(30.dp))



        Column(modifier = Modifier.padding(32.dp)) {
            //4 TextFields
//            AppTextField(value = email, onValueChange = { email = it }, label = "Email")
//            Spacer(Modifier.height(8.dp))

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
                onClick = { /* TODO: Backend registration logic */
                navController.navigate(NavRoutes.Login)
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Confirm")
            }
        }
    }
}


//TODO: create classes for User/Role etc.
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
