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
import com.example.shiftplanningapp.model.ShiftStatus
import com.example.shiftplanningapp.model.TimeSlot
import com.example.shiftplanningapp.model.Role
import com.example.shiftplanningapp.viewmodel.ViewModelManager
import org.threeten.bp.DayOfWeek
import org.threeten.bp.LocalDate
import org.threeten.bp.YearMonth
import org.threeten.bp.format.TextStyle
import org.threeten.bp.temporal.ChronoUnit
import java.util.Locale

@Composable
fun CalendarScreen(vmManager: ViewModelManager, navController: NavHostController) {

    // Fixed: Switched to LocalDate so we don't get negative days anymore
    // Anchoring to Monday since we only show the 5-day view
    val initialMonday = remember { LocalDate.now().with(DayOfWeek.MONDAY) }
    var currentMonday by remember { mutableStateOf(initialMonday) }

    // 0 = Monday, 4 = Friday
    var selectedDayIndex by remember { mutableIntStateOf(0) }

    // Syncing the date back to VM's int offset so the data loading logic still works
    LaunchedEffect(currentMonday) {
        val weeksBetween = ChronoUnit.WEEKS.between(initialMonday, currentMonday).toInt()
        vmManager.shiftVM.currentWeekOffset = weeksBetween
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {

        TopBar(
            showBack = true,
            title = "Shift Planning",
            onBack = { navController.navigate(NavRoutes.Home) }
        )

        // Reusing the selector from ShiftOverview, clicking arrows moves by 1 week now
        MonthSelector(
            month = YearMonth.from(currentMonday),
            onPrev = { currentMonday = currentMonday.minusWeeks(1) },
            onNext = { currentMonday = currentMonday.plusWeeks(1) }
        )

        Spacer(Modifier.height(8.dp))

        // Weekly strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            // Loop Mon-Fri
            for (i in 0..4) {
                val date = currentMonday.plusDays(i.toLong())
                val dayNum = date.dayOfMonth
                val dayName = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()) // Mon, Tue...
                val isSelected = i == selectedDayIndex

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable { selectedDayIndex = i }
                ) {
                    Text(
                        text = dayName.first().toString(),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))

                    // Date circle
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(36.dp)
                            .border(
                                width = if (isSelected) 2.dp else 0.dp,
                                color = if (isSelected) Color.Red else Color.Transparent,
                                shape = CircleShape
                            )
                    ) {
                        Text(
                            text = "$dayNum",
                            fontSize = 18.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }

        HorizontalDivider(modifier = Modifier.padding(top = 16.dp), thickness = 1.dp, color = Color.Black)

        // Shift List
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(16.dp)
        ) {
            val currentDay = vmManager.shiftVM.calendarDays.getOrNull(selectedDayIndex)

            // display correct date number on the card
            val selectedDate = currentMonday.plusDays(selectedDayIndex.toLong())
            val dateDisplay = "${selectedDate.dayOfMonth}"

            if (currentDay != null) {
                // Morning
                ShiftCard(
                    dateNum = dateDisplay,
                    dayName = currentDay.dayName,
                    shiftTitle = "Morning Shift",
                    timeRange = "8 - 14",
                    slot = TimeSlot.MORNING,
                    dayIndex = selectedDayIndex,
                    vmManager = vmManager
                )

                Spacer(Modifier.height(32.dp))

                // Night
                ShiftCard(
                    dateNum = dateDisplay,
                    dayName = currentDay.dayName,
                    shiftTitle = "Night Shift",
                    timeRange = "14 - 20",
                    slot = TimeSlot.NIGHT,
                    dayIndex = selectedDayIndex,
                    vmManager = vmManager
                )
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

    val cardBgColor = Color.White
    val cardBorderColor = Color.Black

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
                .background(cardBgColor)
                .border(2.dp, cardBorderColor)
                .padding(12.dp)
        ) {
            // Split Layout based on Role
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

                    val approvedUsers = vmManager.shiftVM.getApprovedUsers(dayIndex, slot)

                    if (approvedUsers.isNotEmpty()) {
                        approvedUsers.forEach { name ->
                            Text(
                                text = "• $name",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF2E7D32) // Dark Green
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
                val shifts = vmManager.shiftVM.getShifts(dayIndex, slot)
                val myShift = shifts.find { it.username == vmManager.authVM.loggedInUser }
                val isApproved = myShift?.status == ShiftStatus.APPROVED
                val isPending = myShift?.status == ShiftStatus.PENDING

                // User specific dynamic styling
                val userBg = if (isApproved) Color(0xFFF1F8E9) else Color.White
                val userBorder = if (isApproved) Color(0xFF2E7D32) else Color.Black

                // We need to re-apply the specific user background to the row specifically
                // or just accept the outer box is white.
                // To keep it simple, we render the Row content:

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
                            onClick = { vmManager.shiftVM.applyShift(
                                dayIndex, slot,
                                username = TODO()
                            ) },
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