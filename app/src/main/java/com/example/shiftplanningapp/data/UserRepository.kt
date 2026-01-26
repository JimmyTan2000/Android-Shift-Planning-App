package com.example.shiftplanningapp.data

import com.example.shiftplanningapp.model.Role
import com.example.shiftplanningapp.model.User

object UserRepository {

    // CHANGED: Use 'mutableListOf' so we can modify the data at runtime
    private val users = mutableListOf(
        User("Jimmy", Role.USER, "user123"),
        User("Jiacheng", Role.USER, "user223"),
        User("Boss", Role.ADMIN, "admin123")
    )

    fun getUser(username: String): User? {
        return users.find { it.username.equals(username, ignoreCase = true) }
    }

    // Function to find user and update password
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

    // Attempts to add a user. Returns false if username exists.
    fun addUser(user: User): Boolean {
        // Check for duplicates (ignoring case, so "Jimmy" and "jimmy" are the same)
        if (users.any { it.username.equals(user.username, ignoreCase = true) }) {
            return false
        }
        users.add(user)
        return true
    }
}