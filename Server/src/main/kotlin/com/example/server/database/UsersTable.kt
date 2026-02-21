package com.example.server.database

import org.jetbrains.exposed.sql.Table
import com.example.server.model.Role

//exposed table
object UsersTable : Table() {
    val id = integer("id").autoIncrement()
    val name = varchar("name", 50)
    val password = varchar("password", 100)

    val role = enumerationByName("role", 10, Role::class) // map enum to string

    override val primaryKey = PrimaryKey(id)
}
