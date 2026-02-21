package com.example.shiftplanningapp.viewmodel

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import com.example.shiftplanningapp.model.*
import com.example.shiftplanningapp.network.WebSocketViewModel
import org.threeten.bp.YearMonth
import org.threeten.bp.LocalDate
import org.threeten.bp.DayOfWeek
import kotlinx.serialization.json.Json
import org.threeten.bp.temporal.ChronoUnit

class ShiftViewModel(
    val webSocketVM: WebSocketViewModel,
    val authVM: AuthViewModel
) : ViewModel() {

    val calendarDays = listOf(
        CalendarDay("Mon"), CalendarDay("Tue"), CalendarDay("Wed"),
        CalendarDay("Thu"), CalendarDay("Fri")
    )

    var allShifts by mutableStateOf<List<Shift>>(emptyList())
        private set

    private val _pendingRequests = mutableStateListOf<PendingRequest>()
    val pendingRequests: List<PendingRequest> get() = _pendingRequests

    var currentMonth by mutableStateOf(YearMonth.now())
        private set
    var selectedDayIndex by mutableStateOf(0)
        private set
    var currentWeekOffset by mutableStateOf(0)
    var currentWeekStart by mutableStateOf(LocalDate.now().with(DayOfWeek.MONDAY))
        private set

    init {
        webSocketVM.onShiftsDataReceived = { jsonContent ->
            try {
                allShifts = Json.decodeFromString<List<Shift>>(jsonContent)
                refreshPendingRequests()
            } catch (e: Exception) { e.printStackTrace() }
        }
    }

    fun prevMonth() { currentMonth = currentMonth.minusMonths(1) }
    fun nextMonth() { currentMonth = currentMonth.plusMonths(1) }
    fun selectDay(index: Int) { selectedDayIndex = index.coerceIn(0..4) }
    fun prevWeek() { currentWeekStart = currentWeekStart.minusWeeks(1) }
    fun nextWeek() { currentWeekStart = currentWeekStart.plusWeeks(1) }

    fun getShifts(dayIndex: Int, slot: TimeSlot): List<Shift> {
        val targetDate = currentWeekStart.plusDays(dayIndex.toLong()).toString()
        return allShifts.filter { it.date == targetDate && it.slot == slot.name }
    }

    fun getShiftsForDate(dateString: String, slot: TimeSlot): List<Shift> {
        return allShifts.filter { it.date == dateString && it.slot == slot.name }
    }

    fun getApprovedUsers(dayIndex: Int, slot: TimeSlot): List<String> =
        getShifts(dayIndex, slot).filter { it.status == "APPROVED" }.map { it.username }

    fun applyShift(dayIndex: Int, slot: TimeSlot, username: String) {
        val targetDate = currentWeekStart.plusDays(dayIndex.toLong()).toString()
        if (allShifts.none { it.date == targetDate && it.slot == slot.name && it.username == username }) {
            webSocketVM.sendMessage(SocketMessage(MessageType.APPLY_SHIFT, "username=$username;date=$targetDate;slot=${slot.name}"))
        }
    }

    fun approveShift(req: PendingRequest) {
        webSocketVM.sendMessage(SocketMessage(MessageType.APPROVE_SHIFT, "id=${req.shift.id}"))
    }

    fun rejectShift(req: PendingRequest) {
        webSocketVM.sendMessage(SocketMessage(MessageType.REJECT_SHIFT, "id=${req.shift.id}"))
    }

    private fun refreshPendingRequests() {
        _pendingRequests.clear()
        val anchorDate = LocalDate.now().with(DayOfWeek.MONDAY)
        val formatter = org.threeten.bp.format.DateTimeFormatter.ofPattern("EEE, MMM d")

        allShifts.filter { it.status == "PENDING" }.forEach { shift ->
            try {
                val shiftDate = LocalDate.parse(shift.date)
                val weekOffset = ChronoUnit.WEEKS.between(anchorDate, shiftDate.with(DayOfWeek.MONDAY)).toInt()
                val dayIdx = shiftDate.dayOfWeek.value - 1

                if (dayIdx in 0..4) {
                    val dateString = shiftDate.format(formatter)
                    _pendingRequests.add(PendingRequest(dayIdx, weekOffset, TimeSlot.valueOf(shift.slot), shift, dateString))
                }
            } catch (e: Exception) {}
        }
        _pendingRequests.sortWith(compareBy({ it.weekOffset }, { it.dayIndex }))
    }
}