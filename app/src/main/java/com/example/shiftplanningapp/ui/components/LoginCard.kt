package com.example.shiftplanningapp.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.shiftplanningapp.navigation.NavRoutes
import com.example.shiftplanningapp.viewmodel.MainViewModel

@Composable
fun LoginCard(mainVM: MainViewModel,navController: NavHostController) {

    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                16.dp
            ),
        colors = CardDefaults.cardColors(containerColor = Color.LightGray)
    ) {
        Column(
            modifier = Modifier.padding(
                16.dp
            ),
            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
        ) {

            //============================= Text Fields ================================/
            // Email field
            AppTextField(
                value = username,
                onValueChange = { username = it },
                label =
                    "Username"
            )

            Spacer(
                Modifier.height(
                    8.dp
                )
            )

            // Password field
            AppTextField(
                value = password,
                onValueChange = { password = it },
                label =
                    "Password",
                isPassword =
                    true
            )

            Spacer(
                Modifier.height(
                    16.dp
                )
            )
    //====================================== Buttons ========================================/
            // Login button
            Button(
                onClick = {
                    // Try to log in with the text from the fields
                    // Note: We use the 'email' variable as the username for now (e.g., enter "Jimmy")
                    val success = mainVM.login(username, password)

                    if (success) {
                        // clear errors and navigate
                        errorMsg = null
                        navController.navigate(NavRoutes.Home) {
                            // Clears Login from the back stack so 'Back' doesn't return to Login
                            popUpTo(NavRoutes.Login) { inclusive = true }
                        }
                    } else {
                        errorMsg = "Invalid Username or Password"
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(
                        0xFF2E7D32
                    )
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "Log in"
                )
            }

            if (errorMsg != null) {
                Text(errorMsg!!, color = Color.Red, fontSize = 12.sp)
            }

            // Reset password button
            TextButton(
                onClick = {
                    navController.navigate(NavRoutes.PasswordReset)
                }
            ) {
                Text(
                    "Forgotten password?", color = Color.Red
                )
            }

            HorizontalDivider()
            Spacer(
                Modifier.height(
                    8.dp
                )
            )

            // Register button
            Button(
                onClick = {
                navController.navigate(NavRoutes.Register)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(
                        0xFF3F51B5
                    )
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "Create new account"
                )
            }
        }
    }
}