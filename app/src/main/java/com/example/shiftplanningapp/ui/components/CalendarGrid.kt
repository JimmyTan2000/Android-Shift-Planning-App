package com.example.shiftplanningapp.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shiftplanningapp.model.ShiftStatus
import com.example.shiftplanningapp.model.TimeSlot
import com.example.shiftplanningapp.viewmodel.ViewModelManager
import org.threeten.bp.DayOfWeek
import org.threeten.bp.LocalDate
import org.threeten.bp.YearMonth
import org.threeten.bp.temporal.ChronoUnit

@Composable
fun CalendarGrid(
    month: YearMonth,
    vmManager: ViewModelManager,
    modifier: Modifier = Modifier
) {
    val daysOfWeek = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    val firstDayOfMonth = month.atDay(1)
    val startOffset = (firstDayOfMonth.dayOfWeek.value + 6) % 7
    val totalDays = month.lengthOfMonth()

    val prevMonth = month.minusMonths(1)
    val prevMonthDays = prevMonth.lengthOfMonth()

    val anchorDate = remember { LocalDate.now().with(DayOfWeek.MONDAY) }

    Column(modifier) {
        // Header row
        Row(Modifier.fillMaxWidth()) {
            daysOfWeek.forEach {
                Box(
                    modifier = Modifier.weight(1f).padding(4.dp),
                    contentAlignment = Alignment.Center
                ) {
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

                    // 1. Determine date
                    val cellDate = when {
                        dayNumber < 1 -> prevMonth.atDay(prevMonthDays + dayNumber)
                        dayNumber > totalDays -> month.plusMonths(1).atDay(dayNumber - totalDays)
                        else -> month.atDay(dayNumber)
                    }

                    val displayDay = cellDate.dayOfMonth
                    val isCurrentMonth = cellDate.month == month.month

                    // 2. Look up status
                    val cellMonday = cellDate.with(DayOfWeek.MONDAY)
                    val weekOffset = ChronoUnit.WEEKS.between(anchorDate, cellMonday).toInt()
                    val dayIdx = cellDate.dayOfWeek.value - 1

                    var morningStatus: ShiftStatus? = null
                    var nightStatus: ShiftStatus? = null

                    if (dayIdx in 0..4) {
                        val dayData = vmManager.shiftVM.calendarDays.getOrNull(dayIdx)
                        val weekMap = dayData?.shifts?.get(weekOffset)

                        if (weekMap != null) {
                            morningStatus = weekMap[TimeSlot.MORNING]
                                ?.find { it.username == vmManager.authVM.loggedInUser }?.status

                            nightStatus = weekMap[TimeSlot.NIGHT]
                                ?.find { it.username == vmManager.authVM.loggedInUser }?.status
                        }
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
    morningStatus: ShiftStatus?,
    nightStatus: ShiftStatus?,
    modifier: Modifier
) {
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .border(BorderStroke(0.5.dp, Color.LightGray))
            .padding(4.dp)
    ) {
        // Day Number
        Text(
            text = day.toString(),
            fontSize = 14.sp,
            color = if (isCurrentMonth) Color.Black else Color.Gray,
            modifier = Modifier.align(Alignment.TopStart)
        )

        // Status Indicators Container
        // We use a Box with fillMaxWidth to spread the dots apart
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = 6.dp, start = 8.dp, end = 8.dp) // Padding pushes them away from the absolute edge
        ) {
            // Left (Start) = Morning
            if (morningStatus != null) {
                StatusDot(
                    status = morningStatus,
                    modifier = Modifier.align(Alignment.CenterStart) // Pin to Left
                )
            }

            // Right (End) = Night
            if (nightStatus != null) {
                StatusDot(
                    status = nightStatus,
                    modifier = Modifier.align(Alignment.CenterEnd)   // Pin to Right
                )
            }
        }
    }
}

@Composable
private fun StatusDot(status: ShiftStatus, modifier: Modifier = Modifier) {
    val color = if (status == ShiftStatus.APPROVED) Color(0xFF2E7D32) else Color.Gray
    Box(
        modifier = modifier
            .size(10.dp) // Made slightly larger to be more obvious
            .background(color, CircleShape)
    )
}