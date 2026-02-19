package com.example.server.database

import com.example.server.model.User
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.transactions.transaction

class UserDao {


    fun insertUser(user: User): Int {
        return transaction {
            UsersTable.insert {
                it[name] = user.name
                it[password] = user.password
                it[role] = user.role
            } get UsersTable.id
        }
    }

    fun getAllUsers(): List<User> {
        return transaction {
            UsersTable.selectAll().map { row ->
                User(
                    id = row[UsersTable.id],
                    name = row[UsersTable.name],
                    password = row[UsersTable.password],
                    role = row[UsersTable.role]
                )
            }
        }
    }

    fun changePassword(username: String, newPassword: String): Boolean {
        return transaction {
            val updatedRows = UsersTable.update(
                { UsersTable.name eq username }
            ) {
                it[password] = newPassword
            }

            updatedRows > 0
        }
    }


}