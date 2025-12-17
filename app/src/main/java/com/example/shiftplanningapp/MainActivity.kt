package com.example.shiftplanningapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.shiftplanningapp.navigation.AppNavGraph
import com.example.shiftplanningapp.ui.screens.MainView
import com.example.shiftplanningapp.viewmodel.MainViewModel
import com.jakewharton.threetenabp.AndroidThreeTen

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
                val navController = rememberNavController()

                // Set up navigation graph
                AppNavGraph(navController, mainViewModel)
            }
        }
    }
}
