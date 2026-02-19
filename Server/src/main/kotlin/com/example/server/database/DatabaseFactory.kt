package com.example.server.database

import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction

object DatabaseFactory {
    fun init() {
        Database.connect(
            url = "jdbc:postgresql://100.66.221.61/postgres",
            driver = "org.postgresql.Driver",
            user = "postgres",
            password = "shiftplanner3321"
        )

        transaction {
            SchemaUtils.create(UsersTable, ShiftsTable)
        }

        println("Database connected and tables created")
    }
}