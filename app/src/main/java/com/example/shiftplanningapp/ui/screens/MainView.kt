package com.example.shiftplanningapp.ui.screens


import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.shiftplanningapp.viewmodel.MainViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun MainView(mainViewModel: MainViewModel = viewModel()) {
    var expanded by remember { mutableStateOf(false) }
    val selectedView = mainViewModel.selectedView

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
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(mainViewModel.displayName(selectedView))
                    Icon(Icons.Filled.ArrowDropDown, contentDescription = "Dropdown")
                }
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                mainViewModel.views.forEach { view ->
                    DropdownMenuItem(
                        text = { Text(mainViewModel.displayName(view)) },
                        onClick = {
                            mainViewModel.selectView(view)
                            expanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Load selected component
        when (selectedView) {
            "Home" -> HomeView(mainViewModel)
            "Login" -> LoginView(mainViewModel)
            "Register" -> RegisterView(mainViewModel)
            "Profile" -> ProfileView(mainViewModel)
            "Calendar" -> CalendarView(mainViewModel)
            "ShiftOverview" -> ShiftOverviewView(mainViewModel)
        }
    }
}
