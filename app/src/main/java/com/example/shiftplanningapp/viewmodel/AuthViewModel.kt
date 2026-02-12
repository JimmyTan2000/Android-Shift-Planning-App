package com.example.shiftplanningapp.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shiftplanningapp.data.UserRepository
import com.example.shiftplanningapp.model.Role
import com.example.shiftplanningapp.model.SocketMessage
import com.example.shiftplanningapp.model.MessageType
import com.example.shiftplanningapp.model.User
import com.example.shiftplanningapp.network.CURRENT_HOST
import com.example.shiftplanningapp.network.Client
import io.ktor.client.plugins.websocket.*
import io.ktor.websocket.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Handles authentication-related logic: register, login, reset password,
 * and WebSocket communication for auth messages.
 */
class AuthViewModel(webSocketViewModel: WebSocketViewModel) : ViewModel() {

    // ========================== AUTH STATES ==========================
    var currentUser by mutableStateOf<User?>(null)

    val loggedInUser: String
        get() = currentUser?.username ?: "Guest"

    val userRole: Role
        get() = currentUser?.role ?: Role.USER

    // Temporary states for user input in forms
    var username by mutableStateOf("")
    var password by mutableStateOf("")
    var confirmPassword by mutableStateOf("")
    var selectedRole by mutableStateOf(Role.USER)
    var dropdownExpanded by mutableStateOf(false)


    // ========================== WEBSOCKET ==========================
    private var session: DefaultClientWebSocketSession? = null

    private val _messages = MutableStateFlow<List<String>>(emptyList())
    val messages = _messages.asStateFlow()

    fun connectWebSocket() {
        if (session != null) return // already connected

        viewModelScope.launch(Dispatchers.IO) {
            try {
                Log.d("AuthVM", "Connecting WebSocket...")

                Client.httpClient.webSocket(
                    method = io.ktor.http.HttpMethod.Get,
                    host = CURRENT_HOST,
                    port = 8080,
                    path = "/updates"
                ) {
                    session = this
                    Log.d("AuthVM", "Connected to server")
                    send("HELLO_FROM_ANDROID")

                    // Listen for incoming messages
                    for (frame in incoming) {
                        if (frame is Frame.Text) {
                            val text = frame.readText()
                            Log.d("AuthVM", "Received: $text")
                            _messages.value = _messages.value + text
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("AuthVM", "WebSocket error: $e")
            } finally {
                session = null
            }
        }
    }

    fun sendWebSocketMessage(message: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                session?.send(message) ?: Log.e("AuthVM", "No active session")
            } catch (e: Exception) {
                Log.e("AuthVM", "Failed to send: $e")
            }
        }
    }

    fun disconnectWebSocket() {
        viewModelScope.launch(Dispatchers.IO) {
            session?.close()
            session = null
            Log.d("AuthVM", "Disconnected from server")
        }
    }

    override fun onCleared() {
        super.onCleared()
        disconnectWebSocket()
    }

    // ========================== AUTH METHODS ==========================
    fun login(username: String, pass: String): Boolean {
        // This is local check; later can delegate to server
        val foundUser = UserRepository.getUser(username)
        if (foundUser != null && foundUser.password == pass) {
            currentUser = foundUser
            return true
        }
        return false
    }

    fun resetPassword(username: String, newPass: String): Boolean {
        return UserRepository.updatePassword(username, newPass)
    }

    fun register(username: String, pass: String, role: Role): Boolean {
        val newUser = User(username, role, pass)
        val success = UserRepository.addUser(newUser)

        // Send WS message to server even if DB not connected yet
        val socketMessage = SocketMessage(
            type = MessageType.REGISTER_USER,
            content = "username=$username;password=$pass"
        )
        sendWebSocketMessage(socketMessage.toString()) // simple serialization for now

        return success
    }
}
