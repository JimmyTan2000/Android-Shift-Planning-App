package com.example.shiftplanningapp.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.shiftplanningapp.data.UserRepository
import com.example.shiftplanningapp.model.Role
import com.example.shiftplanningapp.model.ShiftEntry
import com.example.shiftplanningapp.model.ShiftStatus
import com.example.shiftplanningapp.model.TimeSlot
import com.example.shiftplanningapp.model.User
import com.example.shiftplanningapp.model.PendingRequest
import androidx.compose.runtime.mutableStateListOf
import com.example.shiftplanningapp.data.ShiftRepository
import androidx.compose.runtime.mutableStateMapOf

class MainViewModel(
    private val webSocketVM: WebSocketViewModel
) : ViewModel() {

    // 1. Initialize Current User
    var currentUser by mutableStateOf<User?>(null)

    // 2. Compatibility Getters
    val loggedInUser: String
        get() = currentUser?.username ?: "Guest"

    val userRole: Role
        get() = currentUser?.role ?: Role.USER


    // 3. Calendar Data
    val calendarDays = ShiftRepository.calendarDays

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

        val day = ShiftRepository.calendarDays[dayIndex]

        // Use getOrPut with reactive maps
        val weekMap = day.shifts.getOrPut(currentWeekOffset) { mutableStateMapOf() }
        val shiftList = weekMap.getOrPut(slot) { mutableStateListOf() }

        if (shiftList.none { it.username == user.username }) {
            shiftList.add(ShiftEntry(user.username, ShiftStatus.PENDING))
            refreshPendingRequests()
        }
    }

    // Login Logic
    fun login(username: String, pass: String): Boolean {
        val foundUser = UserRepository.getUser(username)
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

    // Pending Requests Logic
    private val _pendingRequests = mutableStateListOf<PendingRequest>()
    val pendingRequests: List<PendingRequest> get() = _pendingRequests

    init {
        refreshPendingRequests()
    }

    private fun refreshPendingRequests() {
        _pendingRequests.clear()

        val anchorDate = org.threeten.bp.LocalDate.now().with(org.threeten.bp.DayOfWeek.MONDAY)
        val formatter = org.threeten.bp.format.DateTimeFormatter.ofPattern("EEE, MMM d")

        calendarDays.forEachIndexed { dayIdx, day ->
            day.shifts.forEach { (weekOffset, weekMap) ->
                val shiftDate = anchorDate.plusWeeks(weekOffset.toLong()).plusDays(dayIdx.toLong())
                val dateString = shiftDate.format(formatter)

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
        _pendingRequests.sortWith(compareBy({ it.weekOffset }, { it.dayIndex }))
    }

    fun approveShift(req: PendingRequest) {
        updateStatus(req, ShiftStatus.APPROVED)
        refreshPendingRequests()
    }

    // [FIXED] Removed unnecessary copying. Just remove the item directly.
    fun rejectShift(req: PendingRequest) {
        val weekMap = calendarDays[req.dayIndex].shifts[req.weekOffset] ?: return
        val list = weekMap[req.slot] ?: return

        // Direct removal works because it is a SnapshotStateList
        list.remove(req.entry)

        refreshPendingRequests()
    }

    // [FIXED] Removed unnecessary copying. Update the item inside the list directly.
    private fun updateStatus(req: PendingRequest, newStatus: ShiftStatus) {
        val weekMap = calendarDays[req.dayIndex].shifts[req.weekOffset] ?: return
        val list = weekMap[req.slot] ?: return

        val index = list.indexOf(req.entry)
        if (index != -1) {
            // Replace the item at the index.
            // SnapshotStateList detects this change instantly.
            list[index] = req.entry.copy(status = newStatus)
        }
    }
}