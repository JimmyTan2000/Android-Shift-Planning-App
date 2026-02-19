package com.example.server.model

import kotlinx.serialization.Serializable
import java.time.LocalDate

@Serializable
data class Shift(
    val id: Int = 0,
    val username: String,
    val date: String,             // store as "2026-02-19"
    val slot: String,             // "MORNING"/"NIGHT"
    var status: String = "PENDING",
    val createdAt: String = java.time.Instant.now().toString(), // ISO timestamp
    var updatedAt: String? = null
)