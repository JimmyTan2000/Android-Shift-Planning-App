package com.example.shiftplanningapp.model

import kotlinx.serialization.Serializable

@Serializable
enum class MessageType {
    REGISTER_USER,
    REGISTER_ERROR,
    LOGIN_USER,
    LOGIN_ERROR,
    PASSWORD_RESET,
    PASSWORD_RESET_ERROR,
    ERROR,
    FETCH_SHIFTS,
    SHIFTS_DATA,
    APPLY_SHIFT,
    APPROVE_SHIFT,
    REJECT_SHIFT
}

@Serializable
data class SocketMessage (
    val type: MessageType,
    val content: String
)