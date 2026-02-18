package com.example.server

import com.example.server.database.DatabaseFactory
import com.example.server.websocket.configureWebSocketRouting
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.application.*
import io.ktor.server.websocket.*
import java.time.Duration

fun main() {

//db initialization
    try {
        DatabaseFactory.init()

        println("DB operations succeeded")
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

