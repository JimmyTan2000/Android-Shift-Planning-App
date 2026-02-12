package com.example.shiftplanningapp.model

enum class MessageType {
    REGISTER_USER,
}

data class RegisterContent(
    val username: String,
    val password: String
)

//using generics -> might be multiple Xcontent
data class SocketMessage <T> (
    val type: MessageType,
    val content:T
)