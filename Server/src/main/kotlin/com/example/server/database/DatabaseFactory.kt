package com.example.server.database

import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction

object DatabaseFactory {
    fun init() {
        // Connect to PostgreSQL
        Database.connect(
            url = "jdbc:postgresql://10.181.101.169:5432/shiftplanning-db",
            driver = "org.postgresql.Driver",
            user = "app_user",
            password = "app_password"
        )

        // Create tables
        transaction {
            SchemaUtils.create(UsersTable)
        }

        println("Database connected and Users table created")
    }
}
