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

    // ========================== LOGIN STATES ==========================
    //stores the successfuly loginin user -> TODO()
    var currentUser by mutableStateOf<User?>(null)

    val loggedInUser: String
        get() = currentUser?.username ?: "Guest"

    val userRole: Role
        get() = currentUser?.role ?: Role.USER

    //current typed fields
    var loginUsername by mutableStateOf("")
    var loginPassword by mutableStateOf("")

    private val _loginResult = MutableStateFlow<String?>(null)
    val loginResult: StateFlow<String?> = _loginResult



    // ========================== REGISTER STATES ==========================
    // Temporary states for user input in forms
    var registerUsername by mutableStateOf("")
    var registerPassword by mutableStateOf("")
    var registerConfirmPassword by mutableStateOf("")
    var registerSelectedRole by mutableStateOf(Role.USER)
    var registerDropdownExpanded by mutableStateOf(false)


    private val _isRegistering = MutableStateFlow(false)
    val isRegistering: StateFlow<Boolean> = _isRegistering

    private val _registerResult = MutableStateFlow<String?>(null)
    val registerResult: StateFlow<String?> = _registerResult

// ============================= PW RESET===============================
    var pwResetUsername by mutableStateOf("")
    var pwResetNewPassword by mutableStateOf("")
    var pwResetRepeatPassword by mutableStateOf("")

    private val _pwResetResult = MutableStateFlow<String?>(null)
    val pwResetResult: StateFlow<String?> = _pwResetResult


    //called after constructor
    init {
        // Register callback with WebSocketVM
        webSocketViewModel.onRegisterResponse = { message ->
            onRegisterResponse(message)
        }

        webSocketViewModel.onLoginResponse = { message ->
            onLoginResponse(message)
        }

        webSocketViewModel.onPwResetResponse = { message ->
            onPwResetResponse(message)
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
        registerUsername = ""
        registerPassword = ""
        registerConfirmPassword = ""
        registerSelectedRole = Role.USER
        registerDropdownExpanded = false
        _isRegistering.value = false
        _registerResult.value = null
    }

    fun broadcastLogin(username: String, pass: String) {
        _loginResult.value = null

        val socketMessage = SocketMessage(
            type = MessageType.LOGIN_USER,
            content = "username=$username;password=$pass"
        )
        webSocketViewModel.sendMessage(socketMessage)
    }

    fun onLoginResponse(message: String) {
    //store the currentUser attribute for later - conditional rendering
        if (message.contains("username=")) {
            // SUCCESS case
            val parts = message.split(";").associate {
                val (key, value) = it.split("=", limit = 2)
                key to value
            }

            val username = parts["username"] ?: ""
            val roleStr = parts["role"] ?: "USER"

            val role = try {
                Role.valueOf(roleStr.uppercase())
            } catch (e: Exception) {
                Role.USER
            }

            currentUser = User(
                username = username,
                password = "",
                role = role
            )
            Log.d("AuthVM", "CurrentUser stored as: $currentUser, username:$username, role:$role")
        }

        _loginResult.value = message
    }

    fun clearLoginState() {
        loginUsername = ""
        loginPassword = ""
        _loginResult.value = null
    }

    fun broadcastPasswordReset() {

        _pwResetResult.value = null

        val socketMessage = SocketMessage(
            type = MessageType.PASSWORD_RESET,
            content = "username=$pwResetUsername;password=$pwResetNewPassword"
        )

        webSocketViewModel.sendMessage(socketMessage)
    }

    fun onPwResetResponse(message: String) {
        _pwResetResult.value = message
    }

    fun clearPwResetState(){
        pwResetUsername=""
        pwResetNewPassword=""
        pwResetRepeatPassword=""
        _pwResetResult.value=null
    }


}
