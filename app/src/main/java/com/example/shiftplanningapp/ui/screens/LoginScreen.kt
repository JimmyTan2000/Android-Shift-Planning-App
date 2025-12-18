package com.example.shiftplanningapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.shiftplanningapp.ui.components.LoginCard
import com.example.shiftplanningapp.ui.components.TopBar
import com.example.shiftplanningapp.ui.components.ViewSwitchButton
import com.example.shiftplanningapp.ui.components.appLogo
import com.example.shiftplanningapp.viewmodel.MainViewModel

@Composable
fun LoginScreen(vm: MainViewModel,navController: NavHostController) {

    Column(
        Modifier.fillMaxSize().padding(16.dp).background(Color.White),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {

        ViewSwitchButton(navController)
        Spacer(Modifier.height(40.dp))

        TopBar(showBack = false, title = "Login")

        Spacer(Modifier.height(40.dp))

        appLogo()

        Spacer(Modifier.height(40.dp))

        LoginCard(vm,navController)
    }
}