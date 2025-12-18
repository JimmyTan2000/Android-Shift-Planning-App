package com.example.shiftplanningapp.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.shiftplanningapp.navigation.NavRoutes
import com.example.shiftplanningapp.ui.components.BottomIconRow
import com.example.shiftplanningapp.ui.components.CalendarGrid
import com.example.shiftplanningapp.ui.components.MonthSelector
import com.example.shiftplanningapp.ui.components.TopBar
import com.example.shiftplanningapp.ui.components.ViewSwitchButton
import com.example.shiftplanningapp.viewmodel.MainViewModel
import org.threeten.bp.YearMonth

@Composable
fun ShiftOverviewScreen(vm: MainViewModel,navController: NavHostController) {
    var currentMonth by remember { mutableStateOf(YearMonth.now()) }

    Column(Modifier.fillMaxSize()) {



        TopBar(showBack = true, title = "Shift Overview",{navController.navigate(NavRoutes.Home)})

        MonthSelector(
            month = currentMonth,
            onPrev = { currentMonth = currentMonth.minusMonths(1) },
            onNext = { currentMonth = currentMonth.plusMonths(1) }
        )

        CalendarGrid(
            month = currentMonth,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp)
        )

      BottomIconRow(vm,navController)
    }
}
