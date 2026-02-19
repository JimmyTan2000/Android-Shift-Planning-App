package com.example.server.database

import org.jetbrains.exposed.sql.Table

object ShiftsTable : Table("shifts") {
    val id = integer("id").autoIncrement()
    val username = varchar("username", 50)
    val date = varchar("date", 10)
    val slot = varchar("slot", 10)
    val status = varchar("status", 10)
    val createdAt = varchar("created_at", 50)
    val updatedAt = varchar("updated_at", 50).nullable()

    override val primaryKey = PrimaryKey(id)
}