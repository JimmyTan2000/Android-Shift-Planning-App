package com.example.shiftplanningapp.network

import android.util.Log
import com.example.shiftplanningapp.model.SocketMessage
import io.ktor.client.plugins.websocket.*
import io.ktor.client.request.*
import io.ktor.websocket.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class WebSocketClient(private val coroutineScope: CoroutineScope) {

    private var session: DefaultClientWebSocketSession? = null

    // SharedFlow acts as a broadcast channel for incoming messages
    private val _incomingMessages = MutableSharedFlow<SocketMessage>()
    val incomingMessages: SharedFlow<SocketMessage> = _incomingMessages

    fun connect() {
        if (session != null) return
        coroutineScope.launch(Dispatchers.IO) {
            try {
                Client.httpClient.webSocket(
                    method = io.ktor.http.HttpMethod.Get,
                    host = CURRENT_HOST,
                    port = 8080,
                    path = "/updates"
                ) {
                    session = this
                    for (frame in incoming) {
                        if (frame is Frame.Text) {
                            val text = frame.readText()
                            try {
                                val socketMessage = Json.decodeFromString<SocketMessage>(text)
                                _incomingMessages.emit(socketMessage)
                            } catch (e: Exception) {
                                Log.e("WebSocketClient", "Failed to parse: $text")
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("WebSocketClient", "WebSocket error: $e")
            } finally {
                session = null
            }
        }
    }

    fun sendMessage(socketMessage: SocketMessage) {
        coroutineScope.launch(Dispatchers.IO) {
            try {
                val jsonString = Json.encodeToString(socketMessage)
                session?.send(jsonString)
            } catch (e: Exception) {
                Log.e("WebSocketClient", "Failed to send: $e")
            }
        }
    }

    fun disconnect() {
        coroutineScope.launch(Dispatchers.IO) {
            session?.close()
            session = null
        }
    }
}