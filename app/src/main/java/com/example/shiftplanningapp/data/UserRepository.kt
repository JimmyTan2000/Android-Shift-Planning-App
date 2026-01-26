package com.example.shiftplanningapp.data

import com.example.shiftplanningapp.model.Role
import com.example.shiftplanningapp.model.User

/**
 * Acts as the "Database" for the app.
 * In the future, this class would connect to Room (SQL) or an API.
 */
object UserRepository {

    // The list is now isolated here in the data layer
    private val users = listOf(
        User("Jimmy", Role.USER, "password123"),
        User("Boss", Role.ADMIN, "admin123")
    )

    fun getUser(username: String): User? {
        return users.find { it.username.equals(username, ignoreCase = true) }
    }

    fun getAllUsers(): List<User> {
        return users
    }
}