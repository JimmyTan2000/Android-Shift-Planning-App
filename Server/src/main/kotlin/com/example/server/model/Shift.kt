package com.example.server.model

import kotlinx.serialization.Serializable
import java.time.Instant

@Serializable
data class Shift(
    val id: Int = 0,
    val username: String,
    val date: String,
    val slot: String,
    var status: String = "PENDING",
    val createdAt: String = Instant.now().toString(),
    var updatedAt: String? = null
)