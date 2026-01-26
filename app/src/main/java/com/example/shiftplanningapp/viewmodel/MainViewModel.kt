package com.example.shiftplanningapp.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.compose.runtime.mutableStateMapOf
import com.example.shiftplanningapp.data.UserRepository
import com.example.shiftplanningapp.model.CalendarDay
import com.example.shiftplanningapp.model.Role
import com.example.shiftplanningapp.model.ShiftEntry
import com.example.shiftplanningapp.model.ShiftStatus
import com.example.shiftplanningapp.model.TimeSlot
import com.example.shiftplanningapp.model.User

class MainViewModel : ViewModel() {

    // 1. Initialize Current User
    // We fetch "Jimmy" from our new UserRepository so the app starts logged in.
    var currentUser by mutableStateOf<User?>(UserRepository.getUser("Jimmy"))

    // 2. Compatibility Getters
    // These allow your existing HomeScreen and ShiftCard to keep working
    // without having to rewrite them to handle the full User object yet.
    val loggedInUser: String
        get() = currentUser?.username ?: "Guest"

    val userRole: Role
        get() = currentUser?.role ?: Role.USER


    // 3. Calendar Data
    // The classes for this (CalendarDay, ShiftEntry) are now imported from the 'model' package.
    val calendarDays = listOf(
        CalendarDay("Mon"),
        CalendarDay("Tue"),
        CalendarDay("Wed"),
        CalendarDay("Thu"),
        CalendarDay("Fri")
    )

    var currentWeekOffset by mutableStateOf(0)

    // 4. Get Shifts Logic
    fun getShifts(dayIndex: Int, slot: TimeSlot): List<ShiftEntry> =
        calendarDays[dayIndex].shifts[currentWeekOffset]?.get(slot) ?: emptyList()


    // 5. Apply Shift Logic
    fun applyShift(dayIndex: Int, slot: TimeSlot) {
        // Safety: If no one is logged in, stop.
        val user = currentUser ?: return

        val day = calendarDays[dayIndex]

        // Ensure the map for this week exists
        if (!day.shifts.containsKey(currentWeekOffset)) {
            day.shifts[currentWeekOffset] = mutableStateMapOf()
        }

        val weekMap = day.shifts[currentWeekOffset]!!

        // Ensure the list for this time slot exists
        if (!weekMap.containsKey(slot)) {
            weekMap[slot] = mutableListOf()
        }

        val list = weekMap[slot]!!

        // Check if the current user has already applied
        if (list.none { it.username == user.username }) {
            // Add the new shift entry
            list.add(ShiftEntry(user.username, ShiftStatus.PENDING))

            // CRITICAL: Re-assign the list to the map to notify Compose to redraw the UI
            weekMap[slot] = list
            day.shifts[currentWeekOffset] = weekMap
        }
    }

    // Updated login function: Checks password and returns success/failure
    fun login(username: String, pass: String): Boolean {
        val foundUser = UserRepository.getUser(username)

        // Check if user exists AND password matches
        if (foundUser != null && foundUser.password == pass) {
            currentUser = foundUser
            return true
        }
        return false
    }

    fun resetPassword(username: String, newPass: String): Boolean {
        return UserRepository.updatePassword(username, newPass)
    }

    // Register function called by the UI
    fun register(username: String, pass: String, role: Role): Boolean {
        val newUser = User(username, role, pass)
        return UserRepository.addUser(newUser)
    }
}