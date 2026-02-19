package com.example.server.database


import com.example.server.model.Shift
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.transactions.transaction
import java.time.LocalDate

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
            it[updatedAt] = java.time.Instant.now().toString()
        }
    }


    fun getUserShifts(username: String): List<Shift> = transaction {
        ShiftsTable.select { ShiftsTable.username eq username }
            .map {
                Shift(
                    id = it[ShiftsTable.id],
                    username = it[ShiftsTable.username],
                    date = it[ShiftsTable.date],
                    slot = it[ShiftsTable.slot],
                    status = it[ShiftsTable.status]
                )
            }
    }


}
