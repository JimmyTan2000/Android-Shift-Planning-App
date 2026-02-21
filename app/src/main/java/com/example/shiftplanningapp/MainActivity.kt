package com.example.shiftplanningapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.compose.rememberNavController
import com.example.shiftplanningapp.navigation.AppNavGraph
import com.jakewharton.threetenabp.AndroidThreeTen
import com.example.shiftplanningapp.viewmodel.ViewModelManager

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        //initialize ThreeTenABP
        AndroidThreeTen.init(this)

        setContent {
            MaterialTheme{
                // Create ViewModel and NavController
                val vmManager = ViewModelManager.createAll()
                val navController = rememberNavController()

                // Set up navigation graph
                AppNavGraph(navController, vmManager)

                //connect to ktor server on app start
                LaunchedEffect(Unit) {
                    vmManager.webSocketVM.connect()
                }

            }
        }
    }
}
