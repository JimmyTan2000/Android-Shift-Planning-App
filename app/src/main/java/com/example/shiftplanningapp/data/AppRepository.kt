package com.example.shiftplanningapp.data

import com.example.shiftplanningapp.model.MessageType
import com.example.shiftplanningapp.model.Shift
import com.example.shiftplanningapp.model.SocketMessage
import com.example.shiftplanningapp.network.WebSocketClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

class AppRepository(
    private val wsClient: WebSocketClient,
    private val coroutineScope: CoroutineScope
) {
    // Expose parsed data as StateFlows
    private val _shifts = MutableStateFlow<List<Shift>>(emptyList())
    val shifts: StateFlow<List<Shift>> = _shifts

    private val _authResponses = MutableSharedFlow<SocketMessage>()
    val authResponses: SharedFlow<SocketMessage> = _authResponses

    init {
        // Listen to raw messages and route them
        coroutineScope.launch {
            wsClient.incomingMessages.collect { msg ->
                when (msg.type) {
                    MessageType.SHIFTS_DATA -> {
                        try {
                            val decodedShifts = Json.decodeFromString<List<Shift>>(msg.content)
                            _shifts.value = decodedShifts
                        } catch (e: Exception) { e.printStackTrace() }
                    }
                    MessageType.REGISTER_USER, MessageType.REGISTER_ERROR,
                    MessageType.LOGIN_USER, MessageType.LOGIN_ERROR,
                    MessageType.PASSWORD_RESET, MessageType.PASSWORD_RESET_ERROR -> {
                        _authResponses.emit(msg)
                    }
                    else -> {}
                }
            }
        }
    }

    // Network Actions
    fun fetchShifts() {
        wsClient.sendMessage(SocketMessage(MessageType.FETCH_SHIFTS, ""))
    }

    fun sendAuthMessage(type: MessageType, content: String) {
        wsClient.sendMessage(SocketMessage(type, content))
    }

    fun sendShiftAction(type: MessageType, content: String) {
        wsClient.sendMessage(SocketMessage(type, content))
    }
}