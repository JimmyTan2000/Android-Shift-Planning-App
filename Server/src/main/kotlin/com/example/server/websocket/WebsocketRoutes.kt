package com.example.server.websocket

import io.ktor.server.application.*
import io.ktor.server.routing.*
import io.ktor.server.websocket.*
import io.ktor.websocket.*
import kotlinx.coroutines.channels.ClosedReceiveChannelException
import com.example.server.websocket.MessageHandler

fun Application.configureWebSocketRouting() {

    routing {
        webSocket("/updates") {

            println("WebSocket handshake started")

            WebSocketManager.addSession(this)
            println("New client connected: ${this.hashCode()}")

            try {
                for (frame in incoming) {
                    if (frame is Frame.Text) {
                        val text = frame.readText()
                        println("Received from client: $text")


                        MessageHandler.handleIncomingMessage(this, this, text)
                    }
                }
            } catch (e: ClosedReceiveChannelException) {
                println("Client disconnected: ${this.hashCode()}")
            } catch (e: Exception) {
                println("WebSocket error: $e")
            } finally {
                WebSocketManager.removeSession(this)
                println("Session removed: ${this.hashCode()}")
            }
        }
    }
}

