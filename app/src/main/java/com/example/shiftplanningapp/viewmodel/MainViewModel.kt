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
import com.example.shiftplanningapp.model.PendingRequest
import androidx.compose.runtime.mutableStateListOf

class MainViewModel : ViewModel() {

    // 1. Initialize Current User
    // We fetch "Jimmy" from our new UserRepository so the app starts logged in.
    var currentUser by mutableStateOf<User?>(UserRepository.getUser("Jimmy"))

    // 2. Compatibility Getters
    // These allow existing HomeScreen and ShiftCard to keep working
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

    // Helper for Admin Calendar View
    fun getApprovedUsers(dayIndex: Int, slot: TimeSlot): List<String> {
        return getShifts(dayIndex, slot)
            .filter { it.status == ShiftStatus.APPROVED }
            .map { it.username }
    }

    // 5. Apply Shift Logic
    fun applyShift(dayIndex: Int, slot: TimeSlot) {
        val user = currentUser ?: return
        val day = calendarDays[dayIndex]

        // 1. Ensure the map for this week exists
        if (!day.shifts.containsKey(currentWeekOffset)) {
            day.shifts[currentWeekOffset] = mutableStateMapOf()
        }

        // 2. Create a NEW Map (The container)
        val oldWeekMap = day.shifts[currentWeekOffset]!!
        val newWeekMap = oldWeekMap.toMutableMap()

        // 3. Create a NEW List (The content)
        // Instead of grabbing the old list directly, we make a copy (.toMutableList())
        // This generates a brand new memory address for the list.
        // Reason: without this, compose doesn't redraw if the memory address hasn't changed = no automatic UI update.
        val oldList = newWeekMap[slot] ?: emptyList()
        val newList = oldList.toMutableList()

        // 4. Modify the NEW List
        if (newList.none { it.username == user.username }) {
            newList.add(ShiftEntry(user.username, ShiftStatus.PENDING))

            // 5. Put the NEW List into the NEW Map
            newWeekMap[slot] = newList

            // 6. Put the NEW Map into the State
            // Now everything (Map AND List) has a new memory address.
            // Compose has no choice but to redraw.
            day.shifts[currentWeekOffset] = newWeekMap

            refreshPendingRequests()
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

    fun register(username: String, pass: String, role: Role): Boolean {
        val newUser = User(username, role, pass)
        return UserRepository.addUser(newUser)
    }

    // Create a real state list for the UI to observe
    private val _pendingRequests = mutableStateListOf<PendingRequest>()
    val pendingRequests: List<PendingRequest> get() = _pendingRequests

    // Initialize the list when ViewModel starts
    init {
        refreshPendingRequests()
    }

    private fun refreshPendingRequests() {
        _pendingRequests.clear() // Clear old data

        // Anchor date: Today's Monday (Same logic as CalendarScreen)
        val anchorDate = org.threeten.bp.LocalDate.now().with(org.threeten.bp.DayOfWeek.MONDAY)
        val formatter = org.threeten.bp.format.DateTimeFormatter.ofPattern("EEE, MMM d")

        calendarDays.forEachIndexed { dayIdx, day ->
            day.shifts.forEach { (weekOffset, weekMap) ->

                // Calculate the actual date for this specific shift
                // Formula: Anchor (Mon) + Weeks Offset + Day Index (0=Mon, 1=Tue...)
                val shiftDate = anchorDate.plusWeeks(weekOffset.toLong()).plusDays(dayIdx.toLong())
                val dateString = shiftDate.format(formatter) // e.g., "Mon, Jan 26"

                weekMap[TimeSlot.MORNING]?.forEach { entry ->
                    if (entry.status == ShiftStatus.PENDING) {
                        _pendingRequests.add(PendingRequest(dayIdx, weekOffset, TimeSlot.MORNING, entry, dateString))
                    }
                }

                weekMap[TimeSlot.NIGHT]?.forEach { entry ->
                    if (entry.status == ShiftStatus.PENDING) {
                        _pendingRequests.add(PendingRequest(dayIdx, weekOffset, TimeSlot.NIGHT, entry, dateString))
                    }
                }
            }
        }
        // Optional: Sort them by date (weekOffset -> dayIndex)
        _pendingRequests.sortWith(compareBy({ it.weekOffset }, { it.dayIndex }))
    }

    fun approveShift(req: PendingRequest) {
        updateStatus(req, ShiftStatus.APPROVED)
        refreshPendingRequests()
    }

    fun rejectShift(req: PendingRequest) {
        // 1. Create a COPY of the week map to ensure Compose detects the change
        val oldWeekMap = calendarDays[req.dayIndex].shifts[req.weekOffset] ?: return
        val newWeekMap = oldWeekMap.toMutableMap()

        val list = newWeekMap[req.slot] ?: return

        // 2. Modify the list
        list.remove(req.entry)

        // 3. Update the new map
        newWeekMap[req.slot] = list

        // 4. Save the NEW map reference back to the state
        calendarDays[req.dayIndex].shifts[req.weekOffset] = newWeekMap

        refreshPendingRequests()
    }

    private fun updateStatus(req: PendingRequest, newStatus: ShiftStatus) {
        val oldWeekMap = calendarDays[req.dayIndex].shifts[req.weekOffset] ?: return
        val newWeekMap = oldWeekMap.toMutableMap()
        val list = newWeekMap[req.slot] ?: return

        val index = list.indexOf(req.entry)
        if (index != -1) {
            val updatedEntry = req.entry.copy(status = newStatus)
            list[index] = updatedEntry
            newWeekMap[req.slot] = list
            calendarDays[req.dayIndex].shifts[req.weekOffset] = newWeekMap
        }
    }
}