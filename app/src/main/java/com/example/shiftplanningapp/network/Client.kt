package com.example.shiftplanningapp.network

import android.util.Log
import io.ktor.client.*
import io.ktor.client.engine.okhttp.*        // <-- import OkHttp engine
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.websocket.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

object Client {

    //right now only websocket, no restAPI
    val httpClient: HttpClient by lazy {
        Log.d("Client", "HttpClient initialized")

        HttpClient(OkHttp) {
            install(WebSockets)
        }
    }

    //const val BASE_URL = "ws://10.0.2.2:8080"
}

