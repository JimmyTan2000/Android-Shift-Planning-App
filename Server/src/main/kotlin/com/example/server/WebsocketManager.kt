package com.example.server

import io.ktor.server.websocket.DefaultWebSocketServerSession
import io.ktor.websocket.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Singleton object to manage all active WebSocket sessions.
 * Provides thread-safe broadcasting to all connected clients.
 */
object WebSocketManager {

    // Thread-safe session set using a mutex
    private val sessions = mutableSetOf<DefaultWebSocketServerSession>()
    private val mutex = Mutex()

    /**
     * Add a session to the manager
     */
    suspend fun addSession(session: DefaultWebSocketServerSession) {
        mutex.withLock {
            sessions.add(session)
        }
    }

    /**
     * Remove a session from the manager
     */
    suspend fun removeSession(session: DefaultWebSocketServerSession) {
        mutex.withLock {
            sessions.remove(session)
        }
    }

    /**
     * Broadcast a text message to all connected clients
     */
    suspend fun broadcast(message: String) {
        mutex.withLock {
            sessions.forEach { session ->
                try {
                    session.send(message)
                } catch (e: Exception) {
                    println("Failed to send message to a session: $e")
                }
            }
        }
    }

    /**
     * Get the current number of connected sessions
     */
    suspend fun sessionCount(): Int = mutex.withLock {
        sessions.size
    }
}
