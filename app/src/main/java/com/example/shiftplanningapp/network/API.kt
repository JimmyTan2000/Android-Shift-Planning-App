package com.example.shiftplanningapp.network

import com.example.shiftplanningapp.network.data.Shift
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import io.ktor.client.call.*
import io.ktor.client.request.*

object API {

    suspend fun getShifts(): List<Shift> = withContext(Dispatchers.IO) {
        Client.httpClient.get("${Client.BASE_URL}/shifts").body()
    }

}