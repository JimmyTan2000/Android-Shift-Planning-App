package com.example.server

import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0") {
        log.info("Server started on http://localhost:8080")
        install(ContentNegotiation) {
            json(Json { prettyPrint = true })
        }

        routing {
            get("/") {
                call.respondText("Server running")
            }
        }
    }.start(wait = true)
}
