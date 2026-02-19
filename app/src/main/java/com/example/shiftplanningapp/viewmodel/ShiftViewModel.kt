package com.example.shiftplanningapp.viewmodel

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import com.example.shiftplanningapp.data.ShiftRepository
import com.example.shiftplanningapp.model.*
import org.threeten.bp.YearMonth
import org.threeten.bp.LocalDate
import org.threeten.bp.DayOfWeek
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue



class ShiftViewModel : ViewModel() {


    val calendarDays = ShiftRepository.calendarDays

    var currentMonth by mutableStateOf(YearMonth.now())
        private set

    fun prevMonth() {
        currentMonth = currentMonth.minusMonths(1)
    }

    fun nextMonth() {
        currentMonth = currentMonth.plusMonths(1)
    }

    //----------------- calendar screen ----------------------
    var selectedDayIndex by mutableStateOf(0)
        private set

    fun selectDay(index: Int) {
        selectedDayIndex = index.coerceIn(0..4)
    }
    var currentWeekOffset by mutableStateOf(0)

    var currentWeekStart by mutableStateOf(LocalDate.now().with(DayOfWeek.MONDAY))
        private set

    fun prevWeek() {
        currentWeekStart = currentWeekStart.minusWeeks(1)
    }

    fun nextWeek() {
        currentWeekStart = currentWeekStart.plusWeeks(1)
    }


    private val _pendingRequests = mutableStateListOf<PendingRequest>()
    val pendingRequests: List<PendingRequest> get() = _pendingRequests

    init {
        refreshPendingRequests()
    }

    fun getShifts(dayIndex: Int, slot: TimeSlot): List<ShiftEntry> =
        calendarDays[dayIndex].shifts[currentWeekOffset]?.get(slot) ?: emptyList()

    fun getApprovedUsers(dayIndex: Int, slot: TimeSlot): List<String> =
        getShifts(dayIndex, slot)
            .filter { it.status == ShiftStatus.APPROVED }
            .map { it.username }

    fun applyShift(dayIndex: Int, slot: TimeSlot, username: String) {
        val day = calendarDays[dayIndex]

        val weekMap = day.shifts.getOrPut(currentWeekOffset) { mutableStateMapOf() }
        val shiftList = weekMap.getOrPut(slot) { mutableStateListOf() }

        if (shiftList.none { it.username == username }) {
            shiftList.add(ShiftEntry(username, ShiftStatus.PENDING))
            refreshPendingRequests()
        }
    }

    fun approveShift(req: PendingRequest) {
        updateStatus(req, ShiftStatus.APPROVED)
        refreshPendingRequests()
    }

    fun rejectShift(req: PendingRequest) {
        val weekMap = calendarDays[req.dayIndex].shifts[req.weekOffset] ?: return
        val list = weekMap[req.slot] ?: return
        list.remove(req.entry)
        refreshPendingRequests()
    }

    private fun updateStatus(req: PendingRequest, newStatus: ShiftStatus) {
        val weekMap = calendarDays[req.dayIndex].shifts[req.weekOffset] ?: return
        val list = weekMap[req.slot] ?: return
        val index = list.indexOf(req.entry)
        if (index != -1) {
            list[index] = req.entry.copy(status = newStatus)
        }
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
                        _pendingRequests.add(
                            PendingRequest(dayIdx, weekOffset, TimeSlot.MORNING, entry, dateString)
                        )
                    }
                }

                weekMap[TimeSlot.NIGHT]?.forEach { entry ->
                    if (entry.status == ShiftStatus.PENDING) {
                        _pendingRequests.add(
                            PendingRequest(dayIdx, weekOffset, TimeSlot.NIGHT, entry, dateString)
                        )
                    }
                }
            }
        }
        _pendingRequests.sortWith(compareBy({ it.weekOffset }, { it.dayIndex }))
    }
}
