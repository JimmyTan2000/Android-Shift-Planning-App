package com.example.shiftplanningapp.views


import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun MainView() {
    var expanded by remember { mutableStateOf(false) }
    var selectedView by remember { mutableStateOf("Home") }

    val views = listOf("Home", "Login","Register","Settings","ShiftPlanning")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {

        Text(
            text = "Welcome to Shift Planning App",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(24.dp))






        //==================================================== only for testing =======================================================/
        // Dropdown Menu to select views
        Box {
            Button(onClick = { expanded = true }) {
                Text(selectedView)
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                views.forEach { view ->
                    DropdownMenuItem(
                        text = { Text(view) },
                        onClick = {
                            selectedView = view
                            expanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Load selected component
      //  when (selectedView) {
    //TODO: add views to go to
      //  }
    }
}
