package com.example.shiftplanningapp.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shiftplanningapp.network.Client
import io.ktor.client.plugins.websocket.*
import io.ktor.client.request.*
import io.ktor.websocket.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel to manage persistent WebSocket connection.
 * Connects at app start, receives live updates from server, and exposes them to the UI.
 */
class WebSocketViewModel : ViewModel() {

    private var webSocketJob: Job? = null

    // StateFlow to store incoming messages
    private val _messages = MutableStateFlow<List<String>>(emptyList())
    val messages = _messages.asStateFlow()

    // Connect to WebSocket
    fun connect() {
        if (webSocketJob != null) return  // already connected

        webSocketJob = viewModelScope.launch(Dispatchers.IO) {
            try {
                Log.d("WebSocketVM", "Connect() called")

                Client.httpClient.webSocket(
                    method = io.ktor.http.HttpMethod.Get,
                    host ="10.0.2.2" , //real ip: "192.168.56.1", emulator: "10.0.2.2"
                    port = 8080,
                    path = "/updates"
                ) {
                    Log.d("WebSocketVM", "Connected to server")

                    send("HELLO_FROM_ANDROID")

                    // Listen for incoming messages
                    for (frame in incoming) {
                        if (frame is Frame.Text) {
                            val text = frame.readText()
                            Log.d("WebSocketVM", "Received: $text")

                            // Update StateFlow
                            _messages.value = _messages.value + text
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("WebSocketVM", "WebSocket error: $e")
            }
        }
    }

    // Send a message to the server
    fun sendMessage(message: String) {
        webSocketJob?.let { job ->
            if (job.isActive) {
                viewModelScope.launch(Dispatchers.IO) {
                    try {
                        Client.httpClient.webSocket(
                            method = io.ktor.http.HttpMethod.Get,
                            host = "192.168.56.1",
                            port = 8080,
                            path = "/updates"
                        ) {
                            send(message)
                        }
                    } catch (e: Exception) {
                        Log.e("WebSocketVM", "Failed to send: $e")
                    }
                }
            }
        }
    }

    // Disconnect cleanly
    fun disconnect() {
        viewModelScope.launch(Dispatchers.IO) {
            webSocketJob?.cancelAndJoin()
            webSocketJob = null
            Log.d("WebSocketVM", "Disconnected from server")
        }
    }

    override fun onCleared() {
        super.onCleared()
        disconnect()
    }
}
