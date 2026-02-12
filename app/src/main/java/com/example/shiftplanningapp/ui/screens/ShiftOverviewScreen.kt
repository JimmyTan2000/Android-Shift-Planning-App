package com.example.shiftplanningapp.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.shiftplanningapp.navigation.NavRoutes
import com.example.shiftplanningapp.ui.components.*
import com.example.shiftplanningapp.viewmodel.ViewModelManager
import org.threeten.bp.YearMonth

@Composable
fun ShiftOverviewScreen(vmManager: ViewModelManager, navController: NavHostController) {
    var currentMonth by remember { mutableStateOf(YearMonth.now()) }

    Column(Modifier.fillMaxSize()) {

        TopBar(showBack = true, title = "Shift Overview", onBack = { navController.navigate(NavRoutes.Home) })

        MonthSelector(
            month = currentMonth,
            onPrev = { currentMonth = currentMonth.minusMonths(1) },
            onNext = { currentMonth = currentMonth.plusMonths(1) }
        )

        CalendarGrid(
            month = currentMonth,
            vmManager = vmManager, // [NEW] Pass the ViewModel here
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp)
        )

        BottomIconRow(vmManager, navController)
    }
}