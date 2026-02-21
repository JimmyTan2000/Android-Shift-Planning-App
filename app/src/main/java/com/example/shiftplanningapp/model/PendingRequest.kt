package com.example.shiftplanningapp.model

data class PendingRequest(
    val dayIndex: Int,
    val weekOffset: Int,
    val slot: TimeSlot,
    val shift: Shift,
    val dateDisplay: String
)