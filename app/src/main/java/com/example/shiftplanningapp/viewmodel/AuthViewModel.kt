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
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Handles authentication-related logic: register, login, reset password,
 * and WebSocket communication for auth messages.
 */
class AuthViewModel(private val webSocketViewModel: WebSocketViewModel) : ViewModel() {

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

    private val _isRegistering = MutableStateFlow(false)
    val isRegistering: StateFlow<Boolean> = _isRegistering

    private val _registerResult = MutableStateFlow<String?>(null)
    val registerResult: StateFlow<String?> = _registerResult


    init {
        // Register callback with WebSocketVM
        webSocketViewModel.onRegisterResponse = { message ->
            onRegisterResponse(message)
        }
    }

    // ========================== WEBSOCKET ==========================
    private var session: DefaultClientWebSocketSession? = null

    private val _messages = MutableStateFlow<List<String>>(emptyList())
    val messages = _messages.asStateFlow()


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

    fun broadcastRegister(username: String, pass: String, role: Role) {
        _isRegistering.value = true
        _registerResult.value = null

        // Send WS message to server even if DB not connected yet
        val socketMessage = SocketMessage(
            type = MessageType.REGISTER_USER,
            content = "username=$username;password=$pass;role=$role"
        )
        webSocketViewModel.sendMessage(socketMessage) // simple serialization for now

    }

    fun onRegisterResponse(message: String) {
        _isRegistering.value = false
        _registerResult.value = message
    }

    //clear all register state after register attempt
    fun clearRegisterState() {
        username = ""
        password = ""
        confirmPassword = ""
        selectedRole = Role.USER
        dropdownExpanded = false
        _isRegistering.value = false
        _registerResult.value = null
    }


}
