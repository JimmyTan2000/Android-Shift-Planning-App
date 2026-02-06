package com.example.server.model

data class User(
    val id: Int? = null,  // auto-generated in DB
    val name: String,
    val password: String,
    val email: String
)