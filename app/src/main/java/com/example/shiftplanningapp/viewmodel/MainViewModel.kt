package com.example.shiftplanningapp.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

enum class Role { USER, ADMIN }
enum class ShiftStatus { PENDING, APPROVED }
enum class TimeSlot { MORNING, AFTERNOON }

data class ShiftEntry(val username: String, var status: ShiftStatus)
data class CalendarDay(
    val dayName: String,
    val shifts: MutableMap<Int, MutableMap<TimeSlot, MutableList<ShiftEntry>>> = mutableMapOf()
)

class MainViewModel : ViewModel() {
    var selectedView by mutableStateOf("Login")
    val views = listOf("Home","Login","Register","Profile", "Calendar","ShiftOverview")
    val finishedViews = setOf("Home","Login","Profile","Register","ShiftOverview")

    fun displayName(view: String) = if (finishedViews.contains(view)) "[x]$view" else view
    fun selectView(view: String) { if (views.contains(view)) selectedView = view }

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
        if (day.shifts[currentWeekOffset] == null) day.shifts[currentWeekOffset] = mutableMapOf()
        if (day.shifts[currentWeekOffset]!![slot] == null) day.shifts[currentWeekOffset]!![slot] = mutableListOf()
        val list = day.shifts[currentWeekOffset]!![slot]!!
        if (list.none { it.username == loggedInUser }) {
            list.add(ShiftEntry(loggedInUser, ShiftStatus.PENDING))
        }
    }

    fun approveShift(dayIndex: Int, slot: TimeSlot, username: String) {
        val list = calendarDays[dayIndex].shifts[currentWeekOffset]?.get(slot) ?: return
        list.find { it.username == username }?.status = ShiftStatus.APPROVED
    }
}
