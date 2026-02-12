package com.example.server

import com.example.server.database.DatabaseFactory
import com.example.server.database.UserDao
import com.example.server.model.User
import com.example.server.websocket.configureWebSocketRouting
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.application.*
import io.ktor.server.response.respondText
import io.ktor.server.routing.*
import io.ktor.server.websocket.*
import io.ktor.websocket.*
import java.time.Duration
import kotlinx.coroutines.channels.ClosedReceiveChannelException

fun main() {

//db initialization
    try {
        DatabaseFactory.init()
        val dao = UserDao()
        dao.insertUser(User(name = "Test User", password = "123456", email = "test@example.com"))
        println(dao.getUserByEmail("test@example.com"))
        println("✅ DB operations succeeded")
    } catch (e: Exception) {
        println("db connection failed: ${e.message}")
        e.printStackTrace()
    }

    embeddedServer(Netty, port = 8080, host = "0.0.0.0") {
        install(WebSockets) {
            pingPeriod = Duration.ofSeconds(15)
            timeout = Duration.ofSeconds(30)
            maxFrameSize = Long.MAX_VALUE
            masking = false
        }

        configureWebSocketRouting()
    }.start(wait = true)
}

