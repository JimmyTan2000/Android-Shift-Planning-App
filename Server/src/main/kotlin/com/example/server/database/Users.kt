package com.example.server.database

import org.jetbrains.exposed.sql.Table

//exposed table
object Users : Table() {
    val id = integer("id").autoIncrement()
    val name = varchar("name", 50)
    val password = varchar("password", 100)
    val email = varchar("email", 100)

    override val primaryKey = PrimaryKey(id)
}
