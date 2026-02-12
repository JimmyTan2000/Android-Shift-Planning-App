package com.example.shiftplanningapp.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json



/**
 * ViewModel to manage persistent WebSocket connection.
 * Connects at app start, receives live updates from server, and exposes them to the UI.
 */
class WebSocketViewModel : ViewModel() {

    private var session: DefaultClientWebSocketSession? = null

    private val _messages = MutableStateFlow<List<String>>(emptyList())
    val messages = _messages.asStateFlow()

    // Connect to WebSocket
    fun connect() {
        if (session != null) return  // already connected

        viewModelScope.launch(Dispatchers.IO) {
            try {
                Log.d("WebSocketVM", "Connect() called")

                Client.httpClient.webSocket(
                    method = io.ktor.http.HttpMethod.Get, //initial handshake
                    host = CURRENT_HOST , //real ip: "192.168.56.1", emulator: "10.0.2.2"
                    port = 8080,
                    path = "/updates"
                ) {
                    session = this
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
            //closes session
            finally {
                session = null
            }
        }
    }

    // Send a message to the server
    fun sendMessage(socketMessage: SocketMessage) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val jsonString = Json.encodeToString(socketMessage)
                session?.send(jsonString)?.also {
                    Log.d("WebSocketVM", "Sent message: $jsonString")
                } ?: Log.e("WebSocketVM", "No active session")
            } catch (e: Exception) {
                Log.e("WebSocketVM", "Failed to send: $e")
            }
        }
    }




    // Disconnect cleanly
    fun disconnect() {
        viewModelScope.launch(Dispatchers.IO) {
            session?.close()
            session = null
            Log.d("WebSocketVM", "Disconnected")
        }
    }

    override fun onCleared() {
        super.onCleared()
        disconnect()
    }
}
