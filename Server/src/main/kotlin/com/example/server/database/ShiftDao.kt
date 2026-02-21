package com.example.server.database

import com.example.server.model.Shift
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction
import java.time.Instant

class ShiftDao {

    fun insertShift(shift: Shift): Int = transaction {
        ShiftsTable.insert {
            it[username] = shift.username
            it[date] = shift.date
            it[slot] = shift.slot
            it[status] = shift.status
            it[createdAt] = shift.createdAt
            it[updatedAt] = shift.updatedAt
        } get ShiftsTable.id
    }

    fun updateShiftStatus(id: Int, newStatus: String) = transaction {
        ShiftsTable.update({ ShiftsTable.id eq id }) {
            it[status] = newStatus
            it[updatedAt] = Instant.now().toString()
        }
    }

    fun deleteShift(id: Int) = transaction {
        ShiftsTable.deleteWhere { ShiftsTable.id eq id }
    }

    fun getAllShifts(): List<Shift> = transaction {
        ShiftsTable.selectAll().map {
            Shift(
                id = it[ShiftsTable.id],
                username = it[ShiftsTable.username],
                date = it[ShiftsTable.date],
                slot = it[ShiftsTable.slot],
                status = it[ShiftsTable.status],
                createdAt = it[ShiftsTable.createdAt],
                updatedAt = it[ShiftsTable.updatedAt]
            )
        }
    }
}