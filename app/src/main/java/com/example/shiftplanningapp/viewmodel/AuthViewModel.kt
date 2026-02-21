package com.example.shiftplanningapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shiftplanningapp.data.AppRepository
import com.example.shiftplanningapp.model.MessageType
import com.example.shiftplanningapp.model.Role
import com.example.shiftplanningapp.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(private val repository: AppRepository) : ViewModel() {

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser = _currentUser.asStateFlow()

    val loggedInUser: String get() = _currentUser.value?.username ?: "Guest"
    val userRole: Role get() = _currentUser.value?.role ?: Role.USER

    private val _uiError = MutableStateFlow<String?>(null)
    val uiError = _uiError.asStateFlow()

    private val _isRegistering = MutableStateFlow(false)
    val isRegistering = _isRegistering.asStateFlow()

    private val _serverMessage = MutableStateFlow<String?>(null)
    val serverMessage = _serverMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repository.authResponses.collect { msg ->
                if (msg == null) return@collect

                when (msg.type) {
                    MessageType.REGISTER_USER, MessageType.REGISTER_ERROR -> {
                        _isRegistering.value = false
                        _serverMessage.value = msg.content
                    }
                    MessageType.LOGIN_USER -> {
                        parseLoginSuccess(msg.content)
                        _serverMessage.value = msg.content
                    }
                    MessageType.LOGIN_ERROR, MessageType.PASSWORD_RESET, MessageType.PASSWORD_RESET_ERROR -> {
                        _serverMessage.value = msg.content
                    }
                    else -> {}
                }
            }
        }
    }

    fun attemptRegister(username: String, pass: String, confirmPass: String, role: Role) {
        if (username.isBlank() || pass.isBlank()) {
            _uiError.value = "Please fill in all fields"
            return
        }
        if (pass != confirmPass) {
            _uiError.value = "Passwords do not match"
            return
        }

        _uiError.value = null
        _isRegistering.value = true
        repository.sendAuthMessage(MessageType.REGISTER_USER, "username=$username;password=$pass;role=$role")
    }

    fun attemptLogin(username: String, pass: String) {
        if (username.isBlank() || pass.isBlank()) {
            _uiError.value = "Please fill in all fields"
            return
        }
        _uiError.value = null
        repository.sendAuthMessage(MessageType.LOGIN_USER, "username=$username;password=$pass")
    }

    fun attemptPasswordReset(username: String, pass: String, confirmPass: String) {
        if (username.isBlank() || pass.isBlank()) {
            _uiError.value = "Please fill in all fields"
            return
        }
        if (pass != confirmPass) {
            _uiError.value = "Passwords do not match"
            return
        }
        _uiError.value = null
        repository.sendAuthMessage(MessageType.PASSWORD_RESET, "username=$username;password=$pass")
    }

    private fun parseLoginSuccess(content: String) {
        val parts = content.split(";").associate { val (k, v) = it.split("=", limit = 2); k to v }
        val username = parts["username"] ?: ""
        val roleStr = parts["role"] ?: "USER"
        val role = try { Role.valueOf(roleStr.uppercase()) } catch (e: Exception) { Role.USER }

        _currentUser.value = User(username = username, password = "", role = role)
    }

    fun clearMessages() {
        _uiError.value = null
        _serverMessage.value = null
    }
}