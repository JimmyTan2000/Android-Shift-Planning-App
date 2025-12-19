package com.example.shiftplanningapp.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.runtime.mutableStateMapOf

enum class Role { USER, ADMIN }
enum class ShiftStatus { PENDING, APPROVED }
enum class TimeSlot { MORNING, AFTERNOON }

data class ShiftEntry(val username: String, var status: ShiftStatus)
//data class CalendarDay(
//    val dayName: String,
//    val shifts: MutableMap<Int, MutableMap<TimeSlot, MutableList<ShiftEntry>>> = mutableMapOf()
//)
data class CalendarDay(
    val dayName: String,
    // New: SnapshotStateMap - Compose watches this for changes
    val shifts: SnapshotStateMap<Int, MutableMap<TimeSlot, MutableList<ShiftEntry>>> = mutableStateMapOf()
)

class MainViewModel : ViewModel() {


    // Dummy user for testing
    var loggedInUser by mutableStateOf("Jimmy")
    var userRole by mutableStateOf(Role.USER)

    // Calendar data
    val calendarDays = listOf(
        CalendarDay("Mon"), CalendarDay("Tue"), CalendarDay("Wed"),
        CalendarDay("Thu"), CalendarDay("Fri")
    )
    var currentWeekOffset by mutableStateOf(0)

    fun getShifts(dayIndex: Int, slot: TimeSlot) =
        calendarDays[dayIndex].shifts[currentWeekOffset]?.get(slot) ?: emptyList()

    fun applyShift(dayIndex: Int, slot: TimeSlot) {
        val day = calendarDays[dayIndex]

        // Ensure the map for this week exists
        if (!day.shifts.containsKey(currentWeekOffset)) {
            day.shifts[currentWeekOffset] = mutableStateMapOf()
        }

        val weekMap = day.shifts[currentWeekOffset]!!

        // Ensure the list for this slot exists
        if (!weekMap.containsKey(slot)) {
            weekMap[slot] = mutableListOf()
        }

        val list = weekMap[slot]!!

        // Add the shift if not already present
        if (list.none { it.username == loggedInUser }) {
            list.add(ShiftEntry(loggedInUser, ShiftStatus.PENDING))

            // KEY FIX: Force Compose to see the update by re-setting the value.
            // (Compose observes the map key. Since MutableList isn't observable,
            // re-assigning it into the map triggers the update notification).
            weekMap[slot] = list

            // Trigger outer map update just in case
            day.shifts[currentWeekOffset] = weekMap
        }
    }
}