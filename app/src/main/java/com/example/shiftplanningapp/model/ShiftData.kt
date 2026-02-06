package com.example.shiftplanningapp.model

import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList

enum class ShiftStatus { PENDING, APPROVED }
enum class TimeSlot { MORNING, NIGHT }

data class ShiftEntry(val username: String, var status: ShiftStatus)

data class CalendarDay(
    val dayName: String,
    // CHANGED: MutableMap -> SnapshotStateMap
    // This ensures adding a new TimeSlot (Key) triggers a UI update
    val shifts: SnapshotStateMap<Int, SnapshotStateMap<TimeSlot, SnapshotStateList<ShiftEntry>>> = mutableStateMapOf()
)