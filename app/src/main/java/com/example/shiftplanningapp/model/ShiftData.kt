package com.example.shiftplanningapp.model

import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.snapshots.SnapshotStateMap

enum class ShiftStatus { PENDING, APPROVED }
enum class TimeSlot { MORNING, AFTERNOON }

data class ShiftEntry(val username: String, var status: ShiftStatus)

data class CalendarDay(
    val dayName: String,
    val shifts: SnapshotStateMap<Int, MutableMap<TimeSlot, MutableList<ShiftEntry>>> = mutableStateMapOf()
)