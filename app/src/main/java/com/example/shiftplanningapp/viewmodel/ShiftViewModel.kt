package com.example.shiftplanningapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shiftplanningapp.data.AppRepository
import com.example.shiftplanningapp.model.*
import kotlinx.coroutines.flow.*
import org.threeten.bp.DayOfWeek
import org.threeten.bp.LocalDate
import org.threeten.bp.YearMonth
import org.threeten.bp.temporal.ChronoUnit

class ShiftViewModel(private val repository: AppRepository) : ViewModel() {

    val calendarDays = listOf(
        CalendarDay("Mon"), CalendarDay("Tue"), CalendarDay("Wed"),
        CalendarDay("Thu"), CalendarDay("Fri")
    )

    val allShifts: StateFlow<List<Shift>> = repository.shifts

    private val _currentMonth = MutableStateFlow(YearMonth.now())
    val currentMonth = _currentMonth.asStateFlow()

    private val _currentWeekStart = MutableStateFlow(LocalDate.now().with(DayOfWeek.MONDAY))
    val currentWeekStart = _currentWeekStart.asStateFlow()

    private val _selectedDayIndex = MutableStateFlow(0)
    val selectedDayIndex = _selectedDayIndex.asStateFlow()

    val pendingRequests: StateFlow<List<PendingRequest>> = allShifts.map { shifts ->
        val anchorDate = LocalDate.now().with(DayOfWeek.MONDAY)
        val formatter = org.threeten.bp.format.DateTimeFormatter.ofPattern("EEE, MMM d")

        shifts.filter { it.status == "PENDING" }.mapNotNull { shift ->
            try {
                val shiftDate = LocalDate.parse(shift.date)
                val weekOffset = ChronoUnit.WEEKS.between(anchorDate, shiftDate.with(DayOfWeek.MONDAY)).toInt()
                val dayIdx = shiftDate.dayOfWeek.value - 1
                if (dayIdx in 0..4) {
                    val dateString = shiftDate.format(formatter)
                    PendingRequest(dayIdx, weekOffset, TimeSlot.valueOf(shift.slot), shift, dateString)
                } else null
            } catch (e: Exception) { null }
        }.sortedWith(compareBy({ it.weekOffset }, { it.dayIndex }))
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun prevMonth() { _currentMonth.value = _currentMonth.value.minusMonths(1) }
    fun nextMonth() { _currentMonth.value = _currentMonth.value.plusMonths(1) }
    fun selectDay(index: Int) { _selectedDayIndex.value = index.coerceIn(0..4) }
    fun prevWeek() { _currentWeekStart.value = _currentWeekStart.value.minusWeeks(1) }
    fun nextWeek() { _currentWeekStart.value = _currentWeekStart.value.plusWeeks(1) }

    fun getShifts(dayIndex: Int, slot: TimeSlot): List<Shift> {
        val targetDate = _currentWeekStart.value.plusDays(dayIndex.toLong()).toString()
        return allShifts.value.filter { it.date == targetDate && it.slot == slot.name }
    }

    fun getShiftsForDate(dateString: String, slot: TimeSlot): List<Shift> {
        return allShifts.value.filter { it.date == dateString && it.slot == slot.name }
    }

    fun getApprovedUsers(dayIndex: Int, slot: TimeSlot): List<String> =
        getShifts(dayIndex, slot).filter { it.status == "APPROVED" }.map { it.username }

    fun applyShift(dayIndex: Int, slot: TimeSlot, username: String) {
        val targetDate = _currentWeekStart.value.plusDays(dayIndex.toLong()).toString()
        if (allShifts.value.none { it.date == targetDate && it.slot == slot.name && it.username == username }) {
            repository.sendShiftAction(MessageType.APPLY_SHIFT, "username=$username;date=$targetDate;slot=${slot.name}")
        }
    }

    fun approveShift(req: PendingRequest) {
        repository.sendShiftAction(MessageType.APPROVE_SHIFT, "id=${req.shift.id}")
    }

    fun rejectShift(req: PendingRequest) {
        repository.sendShiftAction(MessageType.REJECT_SHIFT, "id=${req.shift.id}")
    }
}