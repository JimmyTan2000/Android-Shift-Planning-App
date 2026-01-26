package com.example.shiftplanningapp.data

import com.example.shiftplanningapp.model.CalendarDay
import com.example.shiftplanningapp.model.ShiftEntry
import com.example.shiftplanningapp.model.TimeSlot
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.snapshots.SnapshotStateMap

object ShiftRepository {

    val calendarDays = listOf(
        CalendarDay("Mon"),
        CalendarDay("Tue"),
        CalendarDay("Wed"),
        CalendarDay("Thu"),
        CalendarDay("Fri")
    )

    // The return type must explicitly be SnapshotStateMap to match the Model
    fun getWeekMap(dayIndex: Int, weekOffset: Int): SnapshotStateMap<TimeSlot, SnapshotStateList<ShiftEntry>> {
        val day = calendarDays[dayIndex]

        // If the week doesn't exist, create it as a SnapshotStateMap
        if (!day.shifts.containsKey(weekOffset)) {
            day.shifts[weekOffset] = mutableStateMapOf()
        }
        return day.shifts[weekOffset]!!
    }
}