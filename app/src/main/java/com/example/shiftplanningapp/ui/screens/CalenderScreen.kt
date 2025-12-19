package com.example.shiftplanningapp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.shiftplanningapp.navigation.NavRoutes
import com.example.shiftplanningapp.ui.components.BottomIconRow
import com.example.shiftplanningapp.viewmodel.MainViewModel
import com.example.shiftplanningapp.viewmodel.ShiftStatus
import com.example.shiftplanningapp.viewmodel.TimeSlot

@Composable
fun CalendarScreen(vm: MainViewModel, navController: NavHostController) {
    // State to track the selected day (0 to 4 based on VM dummy data)
    var selectedDayIndex by remember { mutableIntStateOf(0) }

    // Fake date calculation base to match sketch (starts at 15)
    // We add the vm.currentWeekOffset * 7 to simulate moving weeks
    val baseDate = 15 + (vm.currentWeekOffset * 7)

    Column(
        Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {

        // 1. Top Bar (Custom to match Sketch: Arrow + Title)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { navController.navigate(NavRoutes.Home) }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", modifier = Modifier.size(32.dp))
            }
            Text(
                text = "Shift Planning",
                fontSize = 22.sp,
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        // 2. Month/Year Selector Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { vm.currentWeekOffset-- }) {
                Icon(Icons.Default.ChevronLeft, contentDescription = "Prev", modifier = Modifier.size(40.dp))
            }

            // Date Box: [ 12 | 2025 ]
            Row(
                modifier = Modifier
                    .border(2.dp, Color.Black)
                    .padding(vertical = 4.dp, horizontal = 12.dp)
            ) {
                Text("12", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(12.dp))
                // Vertical separator line
                Box(
                    Modifier
                        .width(2.dp)
                        .height(24.dp)
                        .background(Color.Black)
                )
                Spacer(Modifier.width(12.dp))
                Text("2025", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }

            IconButton(onClick = { vm.currentWeekOffset++ }) {
                Icon(Icons.Default.ChevronRight, contentDescription = "Next", modifier = Modifier.size(40.dp))
            }
        }

        Spacer(Modifier.height(16.dp))

        // 3. Weekly Strip (Days Row)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            // MainViewModel only provides 5 days (Mon-Fri) in dummy data
            vm.calendarDays.forEachIndexed { index, day ->
                val dateNum = baseDate + index
                val isSelected = index == selectedDayIndex

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable { selectedDayIndex = index }
                ) {
                    Text(
                        text = day.dayName.first().toString(), // M, T, W...
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))

                    // Circle for the date number
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(36.dp)
                            // Red border if selected, transparent otherwise
                            .border(
                                width = if (isSelected) 2.dp else 0.dp,
                                color = if (isSelected) Color.Red else Color.Transparent,
                                shape = CircleShape
                            )
                    ) {
                        Text(
                            text = "$dateNum",
                            fontSize = 18.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }

        HorizontalDivider(modifier = Modifier.padding(top = 16.dp), thickness = 1.dp, color = Color.Black)

        // 4. Shift List for Selected Day
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(16.dp)
        ) {
            val currentDay = vm.calendarDays.getOrNull(selectedDayIndex)

            if (currentDay != null) {
                val dateDisplay = "${baseDate + selectedDayIndex}"

                // Morning Shift Card
                ShiftCard(
                    dateNum = dateDisplay,
                    dayName = currentDay.dayName,
                    shiftTitle = "Morning Shift",
                    timeRange = "8 - 14",
                    slot = TimeSlot.MORNING,
                    dayIndex = selectedDayIndex,
                    vm = vm
                )

                Spacer(Modifier.height(32.dp))

                // Night Shift Card (Mapped to AFTERNOON in VM)
                ShiftCard(
                    dateNum = dateDisplay,
                    dayName = currentDay.dayName,
                    shiftTitle = "Night Shift",
                    timeRange = "14 - 20",
                    slot = TimeSlot.AFTERNOON,
                    dayIndex = selectedDayIndex,
                    vm = vm
                )
            }
        }

        // 5. Bottom Navigation
        BottomIconRow(vm, navController)
    }
}

@Composable
fun ShiftCard(
    dateNum: String,
    dayName: String,
    shiftTitle: String,
    timeRange: String,
    slot: TimeSlot,
    dayIndex: Int,
    vm: MainViewModel
) {
    // Check shift status for loggedInUser
    val shifts = vm.getShifts(dayIndex, slot)
    val myShift = shifts.find { it.username == vm.loggedInUser }
    val isApproved = myShift?.status == ShiftStatus.APPROVED
    val isPending = myShift?.status == ShiftStatus.PENDING

    // Styling based on status (Green if Approved, Black/White default)
    val cardBorderColor = if (isApproved) Color(0xFF2E7D32) else Color.Black
    val cardBgColor = if (isApproved) Color(0xFFF1F8E9) else Color.White

    Row(modifier = Modifier.fillMaxWidth()) {
        // Left Column: Date and Day name
        Column(
            modifier = Modifier.width(60.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = dateNum, fontSize = 24.sp, fontStyle = FontStyle.Italic)
            Text(text = dayName, fontSize = 16.sp)
        }

        Spacer(Modifier.width(8.dp))

        // Right Column: The Shift Box
        Box(
            modifier = Modifier
                .weight(1f)
                .background(cardBgColor)
                .border(2.dp, cardBorderColor)
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Shift Info
                Column {
                    Text(text = shiftTitle, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(text = timeRange, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }

                // Action Button or Status Badge
                if (isApproved) {
                    // Approved Badge (Green Box)
                    Box(
                        modifier = Modifier
                            .background(Color(0xFF2E7D32)) // Green background
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("Approved", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                } else if (isPending) {
                    Text("Pending...", color = Color.Gray, fontStyle = FontStyle.Italic)
                } else {
                    // Apply Button
                    OutlinedButton(
                        onClick = { vm.applyShift(dayIndex, slot) },
                        shape = RoundedCornerShape(4.dp),
                        border = BorderStroke(1.dp, Color.Black),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Text("Apply", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}