package com.example.server.websocket


import io.ktor.server.websocket.DefaultWebSocketServerSession
import io.ktor.websocket.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.serialization.*
import kotlinx.serialization.json.Json

@Serializable
enum class MessageType {
    REGISTER_USER,
}

@Serializable
data class SocketMessage(
    val type: MessageType,
    val content: String // for now simple string
)

object MessageHandler {

    private val json = Json { ignoreUnknownKeys = true }

    /**
     * Handle incoming text message from a client
     */
    fun handleIncomingMessage(
        scope: CoroutineScope,
        session: DefaultWebSocketServerSession,
        text: String
    ) {
        scope.launch {
            try {
                // Try parse as SocketMessage
                val msg = json.decodeFromString<SocketMessage>(text)
                println("Server handling message of type ${msg.type}: ${msg.content}")

                // Route based on type
                when (msg.type) {
                    MessageType.REGISTER_USER -> handleRegister(session, msg.content)
                }

            } catch (e: SerializationException) {
                println("Failed to parse message: $text -> $e")
                // Optional: send error back
                sendError(session, "Invalid message format")
            }
        }
    }

    //no db logic yet, only printing that msg is being handled
    private suspend fun handleRegister(session: DefaultWebSocketServerSession, content: String) {
        println("Processing REGISTER_USER: $content")

        // TODO: parse content and interact with DB/DAO

        //TODO -> register_sucess/fail?
        val response = SocketMessage(
            type = MessageType.REGISTER_USER,
            content = "User registered successfully: $content"
        )
        session.send(json.encodeToString(response))
    }

    private suspend fun handleLogin(session: DefaultWebSocketServerSession, content: String) {
        println("Processing LOGIN_USER: $content")
        // TODO: check credentials in DB

        val response = SocketMessage(
            type = TODO(),
            content = "Login successful: $content"
        )
        session.send(json.encodeToString(response))
    }

    private suspend fun sendError(session: DefaultWebSocketServerSession, message: String) {
        val response = SocketMessage(
            type = MessageType.REGISTER_USER, // or a generic ERROR type if you add one
            content = message
        )
        session.send(json.encodeToString(response))
    }
}
