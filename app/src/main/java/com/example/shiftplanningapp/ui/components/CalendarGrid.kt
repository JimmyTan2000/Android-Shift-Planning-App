package com.example.shiftplanningapp.ui.components

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.threeten.bp.YearMonth
import org.threeten.bp.format.TextStyle
import java.util.Locale



@Composable
fun CalendarGrid(
    month: YearMonth,
    modifier: Modifier = Modifier
) {
    val daysOfWeek = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    val firstDayOfMonth = month.atDay(1)
    val startOffset = (firstDayOfMonth.dayOfWeek.value + 6) % 7
    val totalDays = month.lengthOfMonth()

    Column(modifier) {

        // Header row
        Row(Modifier.fillMaxWidth()) {
            daysOfWeek.forEach {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(it, fontWeight = FontWeight.Bold)
                }
            }
        }

        val totalCells = 42
        for (row in 0 until totalCells step 7) {
            Row(Modifier.fillMaxWidth()) {
                for (col in 0 until 7) {
                    val cellIndex = row + col
                    val dayNumber = cellIndex - startOffset + 1

                    CalendarCell(
                        day = if (dayNumber in 1..totalDays) dayNumber else null,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun CalendarCell(
    day: Int?,
    modifier: Modifier
) {
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .border(BorderStroke(0.5.dp, Color.LightGray))
            .padding(4.dp),
        contentAlignment = Alignment.TopStart
    ) {
        if (day != null) {
            Text(day.toString(), fontSize = 14.sp)
        }
    }
}
