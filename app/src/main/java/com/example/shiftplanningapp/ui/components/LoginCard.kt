package com.example.shiftplanningapp.ui.components

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.shiftplanningapp.navigation.NavRoutes
import com.example.shiftplanningapp.viewmodel.ViewModelManager

@Composable
fun LoginCard(vmManager: ViewModelManager,navController: NavHostController) {

    val authVM = vmManager.authVM
    val loginResult by authVM.loginResult.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(loginResult) {
        loginResult?.let { message ->
            //notification based on serverResponse
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            val isError = message.contains("Invalid", ignoreCase = true)

            if (!isError) {
                //login success->navigate to homeview
                navController.navigate(NavRoutes.Home) {
                    popUpTo(NavRoutes.Login) { inclusive = true }
                }

                authVM.clearLoginState()
            }
        }
    }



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
                value = authVM.loginUsername,
                onValueChange = { authVM.loginUsername = it },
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
                value = authVM.loginPassword,
                onValueChange = { authVM.loginPassword = it },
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
                    //local checks
                    if (authVM.loginUsername.isBlank() || authVM.loginPassword.isBlank()) {
                        Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
                    } else {
                        //send websocket msg if local checks passed
                        authVM.broadcastLogin(authVM.loginUsername, authVM.loginPassword)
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

//=====================================================================================================//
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