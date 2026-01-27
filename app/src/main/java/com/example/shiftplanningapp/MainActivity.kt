package com.example.shiftplanningapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.shiftplanningapp.navigation.AppNavGraph
import com.example.shiftplanningapp.viewmodel.MainViewModel
import com.example.shiftplanningapp.viewmodel.WebSocketViewModel
import com.jakewharton.threetenabp.AndroidThreeTen
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        //initialize ThreeTenABP
        AndroidThreeTen.init(this)

        setContent {
            MaterialTheme{
                // Create ViewModel and NavController
                val mainViewModel: MainViewModel = viewModel()
                val webSocketViewModel: WebSocketViewModel = viewModel()
                val navController = rememberNavController()

                // Set up navigation graph
                AppNavGraph(navController, mainViewModel)

                //connect to ktor server on app start
                LaunchedEffect(Unit) {
                    webSocketViewModel.connect()
                }

                // Observe incoming messages
                val messages by webSocketViewModel.messages.collectAsState()
                messages.forEach { msg ->
                    Text(text = msg)
                }
            }
        }
    }
}
