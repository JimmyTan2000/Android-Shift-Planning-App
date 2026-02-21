package com.example.shiftplanningapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.navigation.compose.rememberNavController
import com.example.shiftplanningapp.navigation.AppNavGraph
import com.jakewharton.threetenabp.AndroidThreeTen
import com.example.shiftplanningapp.viewmodel.ViewModelManager
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // initialize ThreeTenABP
        AndroidThreeTen.init(this)

        setContent {
            MaterialTheme {
                // Use remember so the ViewModels aren't recreated on configuration changes
                val vmManager = remember { ViewModelManager.createAll() }
                val navController = rememberNavController()

                // Set up navigation graph
                AppNavGraph(navController, vmManager)

                // Connect to Ktor server on app start
                LaunchedEffect(Unit) {
                    vmManager.wsClient.connect()

                    // Give the WebSocket a brief moment to connect, then ask the repository to fetch the initial shifts data
                    delay(500)
                    vmManager.shiftVM.apply {
                    }
                }
            }
        }
    }
}
