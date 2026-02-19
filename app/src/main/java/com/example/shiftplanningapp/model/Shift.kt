package com.example.shiftplanningapp.model

import kotlinx.serialization.Serializable

@Serializable
data class Shift(
    val id: Int = 0,
    val username: String,
    val date: String,
    val slot: String,
    var status: String = "PENDING",
    val createdAt: String? = null,
    var updatedAt: String? = null
)