package com.example.shiftplanningapp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.shiftplanningapp.ui.components.MonthSelector
import com.example.shiftplanningapp.ui.components.TopBar
import com.example.shiftplanningapp.model.TimeSlot
import com.example.shiftplanningapp.model.Role
import com.example.shiftplanningapp.viewmodel.ViewModelManager
import org.threeten.bp.YearMonth
import org.threeten.bp.format.TextStyle
import java.util.Locale

@Composable
fun CalendarScreen(vmManager: ViewModelManager, navController: NavHostController) {
    val shiftVM = vmManager.shiftVM
    val currentMonday by shiftVM.currentWeekStart.collectAsState()
    val selectedDayIndex by shiftVM.selectedDayIndex.collectAsState()

    Column(Modifier.fillMaxSize().background(Color.White)) {
        TopBar(showBack = true, title = "Shift Planning", onBack = { navController.navigate(NavRoutes.Home) })

        MonthSelector(
            month = YearMonth.from(currentMonday),
            onPrev = { shiftVM.prevWeek() },
            onNext = { shiftVM.nextWeek() }
        )

        Spacer(Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
            for (i in 0..4) {
                val date = currentMonday.plusDays(i.toLong())
                val dayNum = date.dayOfMonth
                val dayName = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault())
                val isSelected = i == selectedDayIndex

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable { shiftVM.selectDay(i) }
                ) {
                    Text(text = dayName.first().toString(), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(36.dp).border(
                            width = if (isSelected) 2.dp else 0.dp,
                            color = if (isSelected) Color.Red else Color.Transparent,
                            shape = CircleShape
                        )
                    ) {
                        Text(text = "$dayNum", fontSize = 18.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
                    }
                }
            }
        }

        HorizontalDivider(modifier = Modifier.padding(top = 16.dp), thickness = 1.dp, color = Color.Black)

        Column(modifier = Modifier.weight(1f).padding(16.dp)) {
            val currentDay = shiftVM.calendarDays.getOrNull(selectedDayIndex)
            val selectedDate = currentMonday.plusDays(selectedDayIndex.toLong())
            val dateDisplay = "${selectedDate.dayOfMonth}"

            if (currentDay != null) {
                ShiftCard(dateDisplay, currentDay.dayName, "Morning Shift", "8 - 14", TimeSlot.MORNING, selectedDayIndex, vmManager)
                Spacer(Modifier.height(32.dp))
                ShiftCard(dateDisplay, currentDay.dayName, "Night Shift", "14 - 20", TimeSlot.NIGHT, selectedDayIndex, vmManager)
            }
        }
        BottomIconRow(vmManager, navController)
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
    vmManager: ViewModelManager
) {
    val role = vmManager.authVM.userRole

    // Actively observe the StateFlows here! Now, anytime the server sends new shifts, Compose knows to redraw this card.
    val allShifts by vmManager.shiftVM.allShifts.collectAsState()
    val currentWeekStart by vmManager.shiftVM.currentWeekStart.collectAsState()

    // 2. Calculate the data for this specific card based on the observed state
    val targetDate = currentWeekStart.plusDays(dayIndex.toLong()).toString()
    val slotShifts = allShifts.filter { it.date == targetDate && it.slot == slot.name }

    Row(modifier = Modifier.fillMaxWidth()) {
        // Date info left
        Column(
            modifier = Modifier.width(60.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = dateNum, fontSize = 24.sp, fontStyle = FontStyle.Italic)
            Text(text = dayName, fontSize = 16.sp)
        }

        Spacer(Modifier.width(8.dp))

        // Shift Box right
        Box(
            modifier = Modifier
                .weight(1f)
                .background(Color.White)
                .border(2.dp, Color.Black)
                .padding(12.dp)
        ) {
            if (role == Role.ADMIN) {
                // ================= ADMIN VIEW =================
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = shiftTitle, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(text = timeRange, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                    Text("Assigned Staff:", fontSize = 12.sp, color = Color.Gray)

                    // Filter from observed slotShifts
                    val approvedUsers = slotShifts.filter { it.status == "APPROVED" }.map { it.username }

                    if (approvedUsers.isNotEmpty()) {
                        approvedUsers.forEach { name ->
                            Text(
                                text = "• $name",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF2E7D32)
                            )
                        }
                    } else {
                        Text(
                            text = "No staff assigned yet.",
                            fontStyle = FontStyle.Italic,
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                    }
                }
            } else {
                // ================= USER VIEW =================
                // Filter from our observed slotShifts
                val myShift = slotShifts.find { it.username == vmManager.authVM.loggedInUser }
                val isApproved = myShift?.status == "APPROVED"
                val isPending = myShift?.status == "PENDING"

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Info
                    Column {
                        Text(text = shiftTitle, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(text = timeRange, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }

                    // Status or Button
                    if (isApproved) {
                        Box(
                            modifier = Modifier
                                .background(Color(0xFF2E7D32))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                "Approved",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    } else if (isPending) {
                        Text("Pending...", color = Color.Gray, fontStyle = FontStyle.Italic)
                    } else {
                        OutlinedButton(
                            onClick = {
                                vmManager.shiftVM.applyShift(dayIndex, slot, vmManager.authVM.loggedInUser)
                            },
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
}