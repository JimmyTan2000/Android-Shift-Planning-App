package com.example.shiftplanningapp.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shiftplanningapp.model.MessageType
import com.example.shiftplanningapp.model.SocketMessage
import com.example.shiftplanningapp.network.CURRENT_HOST
import com.example.shiftplanningapp.network.Client
import io.ktor.client.plugins.websocket.*
import io.ktor.client.request.*
import io.ktor.websocket.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class WebSocketViewModel : ViewModel() {

    private var session: DefaultClientWebSocketSession? = null

    private val _messages = MutableStateFlow<List<String>>(emptyList())
    val messages = _messages.asStateFlow()

    var onRegisterResponse: ((String) -> Unit)? = null
    var onLoginResponse: ((String) -> Unit)? = null
    var onPwResetResponse: ((String) -> Unit)? = null
    var onShiftsDataReceived: ((String) -> Unit)? = null

    fun connect() {
        if (session != null) return

        viewModelScope.launch(Dispatchers.IO) {
            try {
                Client.httpClient.webSocket(
                    method = io.ktor.http.HttpMethod.Get,
                    host = CURRENT_HOST,
                    port = 8080,
                    path = "/updates"
                ) {
                    session = this
                    send("HELLO_FROM_ANDROID")

                    sendMessage(SocketMessage(MessageType.FETCH_SHIFTS, ""))

                    for (frame in incoming) {
                        if (frame is Frame.Text) {
                            val text = frame.readText()
                            _messages.value = _messages.value + text
                            handleIncoming(text)
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("WebSocketVM", "WebSocket error: $e")
            } finally {
                session = null
            }
        }
    }

    fun sendMessage(socketMessage: SocketMessage) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val jsonString = Json.encodeToString(socketMessage)
                session?.send(jsonString) ?: Log.e("WebSocketVM", "No active session")
            } catch (e: Exception) {
                Log.e("WebSocketVM", "Failed to send: $e")
            }
        }
    }

    fun disconnect() {
        viewModelScope.launch(Dispatchers.IO) {
            session?.close()
            session = null
        }
    }

    override fun onCleared() {
        super.onCleared()
        disconnect()
    }

    private fun handleIncoming(text: String) {
        try {
            val socketMessage = Json.decodeFromString<SocketMessage>(text)

            when (socketMessage.type) {
                MessageType.REGISTER_USER, MessageType.REGISTER_ERROR -> {
                    onRegisterResponse?.invoke(socketMessage.content)
                }
                MessageType.LOGIN_USER, MessageType.LOGIN_ERROR -> {
                    onLoginResponse?.invoke(socketMessage.content)
                }
                MessageType.PASSWORD_RESET, MessageType.PASSWORD_RESET_ERROR -> {
                    onPwResetResponse?.invoke(socketMessage.content)
                }
                MessageType.SHIFTS_DATA -> {
                    onShiftsDataReceived?.invoke(socketMessage.content)
                }
                else -> {
                    Log.w("WebSocketVM", "Unhandled type: ${socketMessage.type}")
                }
            }
        } catch (e: Exception) {
            Log.e("WebSocketVM", "Failed to handle incoming: $e")
        }
    }
}