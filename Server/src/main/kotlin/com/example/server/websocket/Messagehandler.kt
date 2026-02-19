package com.example.server.websocket


import com.example.server.database.UserDao
import com.example.server.model.Role
import com.example.server.model.User
import io.ktor.server.websocket.DefaultWebSocketServerSession
import io.ktor.websocket.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.serialization.*
import kotlinx.serialization.json.Json

@Serializable
enum class MessageType{
    REGISTER_USER,
    REGISTER_ERROR,
    LOGIN_USER,
    LOGIN_ERROR,
    ERROR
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


                when (msg.type) {
                    MessageType.REGISTER_USER -> handleRegister(session, msg.content)
                    MessageType.LOGIN_USER -> handleLogin(session,msg.content)

                    //these are types for server to send, not to handle
                    MessageType.REGISTER_ERROR -> TODO()
                    MessageType.LOGIN_ERROR -> TODO()
                    MessageType.ERROR -> TODO()
                }

            } catch (e: SerializationException) {
                println("Failed to parse message: $text -> $e")
                // Optional: send error back
                sendResponse(session, MessageType.ERROR, "Invalid message format")
            }
        }
    }

    //getting user credentials with string split for now. Websocket expect msg in String but not as object, there might be better way, that an object is deserialized, and we get the credentials from object attributes.
    private suspend fun handleRegister(session: DefaultWebSocketServerSession, content: String) {
        try {
            println("MsgHandler: Handling REGISTER_USER: $content")

            val parts = content.split(";").associate {
                val (key, value) = it.split("=", limit = 2)
                key to value
            }
            val username = parts["username"] ?: ""
            val password = parts["password"] ?: ""
            val roleStr = parts["role"] ?: "USER" //default

            //handling invalid credentials
            //Role invalid
            val role = try {
                Role.valueOf(roleStr.uppercase())  // will throw if not USER or ADMIN
            } catch (e: IllegalArgumentException) {
                sendResponse(session, MessageType.ERROR, "Invalid role: $roleStr. Must be USER or ADMIN")
                return
            }

            val dao = UserDao()
            val existingUser = dao.getAllUsers().find { it.name == username }

            //user already exists
            if (existingUser != null) {
                sendResponse(session, MessageType.REGISTER_ERROR, "User already exists")
                return
            }

            dao.insertUser(
                User(
                    name = username,
                    password = password,
                    role = role
                )
            )
            sendResponse(session, MessageType.REGISTER_USER, "User registered successfully")
            println("Msg Handler: Register successful, sent the response back. ${username}")

        } catch (e: Exception) {
            println("DB operation failed: $e")
            sendResponse(session, MessageType.REGISTER_ERROR,"Registration failed: ${e.message}")
        }
    }

    private suspend fun handleLogin(session: DefaultWebSocketServerSession, content: String) {
        println("MsgHandler: Handling LOGIN_USER: $content")

        val parts = content.split(";").associate {
            val (key, value) = it.split("=", limit = 2)
            key to value
        }

        val username = parts["username"] ?: ""
        val password = parts["password"] ?: ""

        val dao = UserDao()
        val user = dao.getAllUsers().find {
            it.name == username && it.password == password
        }

        //user doesn't exit in db
        if (user == null) {
            sendResponse(session, MessageType.LOGIN_ERROR, "Invalid username or password")
            return
        }

        val responseContent =
            "Login successful: username=${user.name};role=${user.role}"

        sendResponse(
            session,
            MessageType.LOGIN_USER,
            responseContent
        )
        println("MsgHandler: Login successful for ${user.name}")
    }

    private suspend fun sendResponse(
        session: DefaultWebSocketServerSession,
        type: MessageType,
        message: String
    ) {
        val response = SocketMessage(type, message)
        session.send(Json.encodeToString(response))
    }}


