package com.example.shiftplanningapp.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.shiftplanningapp.viewmodel.MainViewModel
import com.example.shiftplanningapp.viewmodel.TimeSlot

@Composable
fun CalendarScreen(vm: MainViewModel,navController: NavHostController) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Calendar Screen", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(16.dp))
        Row {
            vm.calendarDays.forEachIndexed { index, day ->
                Column(
                    Modifier.weight(1f).border(1.dp, Color.Black).padding(4.dp)
                ) {
                    Text(day.dayName)
                    ShiftSlot(vm, index, TimeSlot.MORNING)
                    ShiftSlot(vm, index, TimeSlot.AFTERNOON)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Button(onClick = { vm.selectedView = "Home" }) { Text("Back Home") }
    }
}


@Composable
fun ShiftSlot(vm: MainViewModel, dayIndex: Int, slot: TimeSlot) {
    val shifts = vm.getShifts(dayIndex, slot)
    Column {
        shifts.forEach {
            Text("${it.username}: ${it.status}")
        }
        if (shifts.none { it.username == vm.loggedInUser }) {
            Button(onClick = { vm.applyShift(dayIndex, slot) }, Modifier.padding(top = 4.dp)) {
                Text("Apply")
            }
        }
    }
}