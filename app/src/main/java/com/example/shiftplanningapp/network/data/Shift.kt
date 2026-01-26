package com.example.shiftplanningapp.network.data

//only what is needed to parse JSON
import kotlinx.serialization.Serializable

@Serializable
data class Shift(
    val name: String,
    val date: String
)
