package com.example.server.websocket

import com.example.server.database.ShiftDao
import com.example.server.database.UserDao
import com.example.server.model.Role
import com.example.server.model.Shift
import com.example.server.model.User
import io.ktor.server.websocket.DefaultWebSocketServerSession
import io.ktor.websocket.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.serialization.*
import kotlinx.serialization.json.Json

@Serializable
enum class MessageType {
    REGISTER_USER, REGISTER_ERROR, LOGIN_USER, LOGIN_ERROR,
    PASSWORD_RESET, PASSWORD_RESET_ERROR, ERROR,
    FETCH_SHIFTS, SHIFTS_DATA, APPLY_SHIFT, APPROVE_SHIFT, REJECT_SHIFT
}

@Serializable
data class SocketMessage(val type: MessageType, val content: String)

object MessageHandler {

    private val json = Json { ignoreUnknownKeys = true }
    private val shiftDao = ShiftDao()

    fun handleIncomingMessage(scope: CoroutineScope, session: DefaultWebSocketServerSession, text: String) {
        scope.launch {
            try {
                val msg = json.decodeFromString<SocketMessage>(text)
                when (msg.type) {
                    MessageType.REGISTER_USER -> handleRegister(session, msg.content)
                    MessageType.LOGIN_USER -> handleLogin(session, msg.content)
                    MessageType.PASSWORD_RESET -> handlePasswordReset(session, msg.content)

                    MessageType.FETCH_SHIFTS -> handleFetchShifts(session)
                    MessageType.APPLY_SHIFT -> handleApplyShift(session, msg.content)
                    MessageType.APPROVE_SHIFT -> handleUpdateShiftStatus(session, msg.content, "APPROVED")
                    MessageType.REJECT_SHIFT -> handleDeleteShift(session, msg.content)

                    else -> println("Server received unsupported type: ${msg.type}")
                }
            } catch (e: Exception) {
                sendResponse(session, MessageType.ERROR, "Invalid message format")
            }
        }
    }

    private suspend fun handleFetchShifts(session: DefaultWebSocketServerSession? = null) {
        try {
            val shifts = shiftDao.getAllShifts()
            val responseJson = json.encodeToString(SocketMessage(MessageType.SHIFTS_DATA, json.encodeToString(shifts)))
            if (session != null) session.send(responseJson) else WebSocketManager.broadcast(responseJson)
        } catch (e: Exception) {}
    }

    private suspend fun handleApplyShift(session: DefaultWebSocketServerSession, content: String) {
        try {
            val parts = content.split(";").associate { val (k, v) = it.split("=", limit=2); k to v }
            val shift = Shift(
                username = parts["username"] ?: return, date = parts["date"] ?: return,
                slot = parts["slot"] ?: return, status = "PENDING"
            )
            shiftDao.insertShift(shift)
            handleFetchShifts()
        } catch (e: Exception) {
            println("ERROR INSERTING SHIFT: ${e.message}")
            sendResponse(session, MessageType.ERROR, "Apply shift failed")
        }
    }

    private suspend fun handleUpdateShiftStatus(session: DefaultWebSocketServerSession, content: String, status: String) {
        try {
            val id = content.substringAfter("id=").toInt()
            shiftDao.updateShiftStatus(id, status)
            handleFetchShifts()
        } catch (e: Exception) {}
    }

    private suspend fun handleDeleteShift(session: DefaultWebSocketServerSession, content: String) {
        try {
            val id = content.substringAfter("id=").toInt()
            shiftDao.deleteShift(id)
            handleFetchShifts()
        } catch (e: Exception) {}
    }

    private suspend fun handleRegister(session: DefaultWebSocketServerSession, content: String) {
        try {
            val parts = content.split(";").associate { val (k, v) = it.split("=", limit=2); k to v }
            val username = parts["username"] ?: ""
            val password = parts["password"] ?: ""
            val role = try { Role.valueOf((parts["role"] ?: "USER").uppercase()) } catch (e: Exception) { return }

            val dao = UserDao()
            if (dao.getAllUsers().any { it.name == username }) {
                sendResponse(session, MessageType.REGISTER_ERROR, "User already exists")
                return
            }
            dao.insertUser(User(name = username, password = password, role = role))
            sendResponse(session, MessageType.REGISTER_USER, "User registered successfully")
        } catch (e: Exception) {}
    }

    private suspend fun handleLogin(session: DefaultWebSocketServerSession, content: String) {
        val parts = content.split(";").associate { val (k, v) = it.split("=", limit=2); k to v }
        val username = parts["username"] ?: ""
        val password = parts["password"] ?: ""
        val user = UserDao().getAllUsers().find { it.name == username && it.password == password }

        if (user == null) {
            sendResponse(session, MessageType.LOGIN_ERROR, "Invalid username or password")
            return
        }
        sendResponse(session, MessageType.LOGIN_USER, "username=${user.name};role=${user.role}")
    }

    private suspend fun handlePasswordReset(session: DefaultWebSocketServerSession, content: String) {
        try {
            val parts = content.split(";").associate { val (k, v) = it.split("=", limit=2); k to v }
            val username = parts["username"] ?: ""
            val newPassword = parts["password"] ?: ""
            if (!UserDao().changePassword(username, newPassword)) {
                sendResponse(session, MessageType.PASSWORD_RESET_ERROR, "User not found")
                return
            }
            sendResponse(session, MessageType.PASSWORD_RESET, "Password updated successfully")
        } catch (e: Exception) {}
    }

    private suspend fun sendResponse(session: DefaultWebSocketServerSession, type: MessageType, message: String) {
        session.send(Json.encodeToString(SocketMessage(type, message)))
    }
}