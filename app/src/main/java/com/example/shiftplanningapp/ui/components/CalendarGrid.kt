package com.example.shiftplanningapp.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shiftplanningapp.model.TimeSlot
import com.example.shiftplanningapp.viewmodel.ViewModelManager
import org.threeten.bp.YearMonth

@Composable
fun CalendarGrid(
    month: YearMonth,
    vmManager: ViewModelManager,
    modifier: Modifier = Modifier
) {
    val allShifts by vmManager.shiftVM.allShifts.collectAsState()
    val loggedInUser = vmManager.authVM.loggedInUser

    val daysOfWeek = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    val firstDayOfMonth = month.atDay(1)
    val startOffset = (firstDayOfMonth.dayOfWeek.value + 6) % 7
    val totalDays = month.lengthOfMonth()

    val prevMonth = month.minusMonths(1)
    val prevMonthDays = prevMonth.lengthOfMonth()

    Column(modifier) {
        Row(Modifier.fillMaxWidth()) {
            daysOfWeek.forEach {
                Box(modifier = Modifier.weight(1f).padding(4.dp), contentAlignment = Alignment.Center) {
                    Text(it, fontWeight = FontWeight.Bold)
                }
            }
        }

        val totalCells = 42
        for (row in 0 until totalCells step 7) {
            Row(Modifier.fillMaxWidth().weight(1f)) {
                for (col in 0 until 7) {
                    val cellIndex = row + col
                    val dayNumber = cellIndex - startOffset + 1

                    val cellDate = when {
                        dayNumber < 1 -> prevMonth.atDay(prevMonthDays + dayNumber)
                        dayNumber > totalDays -> month.plusMonths(1).atDay(dayNumber - totalDays)
                        else -> month.atDay(dayNumber)
                    }

                    val displayDay = cellDate.dayOfMonth
                    val isCurrentMonth = cellDate.month == month.month
                    val dayIdx = cellDate.dayOfWeek.value - 1

                    val cellDateString = cellDate.toString()

                    var morningStatus: String? = null
                    var nightStatus: String? = null

                    if (dayIdx in 0..4) {
                        // 2. Filter from the actively observed `allShifts` list instead of calling a one-off function
                        val cellShifts = allShifts.filter { it.date == cellDateString }

                        morningStatus = cellShifts.find {
                            it.slot == TimeSlot.MORNING.name && it.username == loggedInUser
                        }?.status

                        nightStatus = cellShifts.find {
                            it.slot == TimeSlot.NIGHT.name && it.username == loggedInUser
                        }?.status
                    }

                    CalendarCell(
                        day = displayDay,
                        isCurrentMonth = isCurrentMonth,
                        morningStatus = morningStatus,
                        nightStatus = nightStatus,
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    )
                }
            }
        }
    }
}

@Composable
private fun CalendarCell(
    day: Int,
    isCurrentMonth: Boolean,
    morningStatus: String?,
    nightStatus: String?,
    modifier: Modifier
) {
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .border(BorderStroke(0.5.dp, Color.LightGray))
            .padding(4.dp)
    ) {
        Text(
            text = day.toString(),
            fontSize = 14.sp,
            color = if (isCurrentMonth) Color.Black else Color.Gray,
            modifier = Modifier.align(Alignment.TopStart)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = 6.dp, start = 8.dp, end = 8.dp)
        ) {
            if (morningStatus != null) {
                StatusDot(status = morningStatus, modifier = Modifier.align(Alignment.CenterStart))
            }
            if (nightStatus != null) {
                StatusDot(status = nightStatus, modifier = Modifier.align(Alignment.CenterEnd))
            }
        }
    }
}

@Composable
private fun StatusDot(status: String, modifier: Modifier = Modifier) {
    val color = if (status == "APPROVED") Color(0xFF2E7D32) else Color.Gray
    Box(
        modifier = modifier
            .size(10.dp)
            .background(color, CircleShape)
    )
}