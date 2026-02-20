package com.example.server.database

import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction

object DatabaseFactory {
    fun init() {
        Database.connect(
            url = "jdbc:postgresql://100.86.55.122/shiftplanning-db",
            driver = "org.postgresql.Driver",
            user = "app_user",
            password = "app_password"
        )

        //transaction {
          //  SchemaUtils.create(UsersTable, ShiftsTable)
        //}

        println("Database connected and tables created")
    }
}