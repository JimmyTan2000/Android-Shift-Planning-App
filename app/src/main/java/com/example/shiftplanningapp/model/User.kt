package com.example.shiftplanningapp.model

enum class Role { USER, ADMIN }

data class User(
    val username: String,
    val role: Role,
    val password: String
)