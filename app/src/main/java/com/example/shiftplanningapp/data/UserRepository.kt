package com.example.shiftplanningapp.data

import com.example.shiftplanningapp.model.Role
import com.example.shiftplanningapp.model.User

object UserRepository {

    // CHANGED: Use 'mutableListOf' so we can modify the data at runtime
    private val users = mutableListOf(
        User("Jimmy", Role.USER, "password123"),
        User("Boss", Role.ADMIN, "admin123")
    )

    fun getUser(username: String): User? {
        return users.find { it.username.equals(username, ignoreCase = true) }
    }

    // [NEW] Function to find user and update password
    fun updatePassword(username: String, newPass: String): Boolean {
        // Find the index of the user (e.g., "Jimmy")
        val index = users.indexOfFirst { it.username.equals(username, ignoreCase = true) }

        if (index != -1) {
            val oldUser = users[index]
            // Create a copy of the user with the new password
            users[index] = oldUser.copy(password = newPass)
            return true // Success
        }
        return false // User not found
    }
}