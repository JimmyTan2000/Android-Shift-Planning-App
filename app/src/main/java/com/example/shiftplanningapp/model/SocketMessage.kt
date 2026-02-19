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
    ERROR
}

@Serializable
data class RegisterContent(
    val username: String,
    val password: String
)

//using generics -> might be multiple Xcontent
@Serializable
data class SocketMessage (
    val type: MessageType,
    val content: String //right now only string
)