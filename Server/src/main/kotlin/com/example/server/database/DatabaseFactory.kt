package com.example.server.database

import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction

object DatabaseFactory {
    fun init() {
        // Connect to PostgreSQL
        Database.connect(
            url = "jdbc:postgresql://localhost:5432/shiftplanning",
            driver = "org.postgresql.Driver",
            user = "postgres",
            password = "yourpassword"
        )

        // Create tables
        transaction {
            SchemaUtils.create(Users)
        }

        println("Database connected and Users table created")
    }
}
