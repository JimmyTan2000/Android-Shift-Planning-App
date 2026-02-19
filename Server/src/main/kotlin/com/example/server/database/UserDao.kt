package com.example.server.database

import com.example.server.model.User
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.transactions.transaction

class UserDao {


    fun insertUser(user: User): Int {
        return transaction {
            Users.insert {
                it[name] = user.name
                it[password] = user.password
                it[role] = user.role
            } get Users.id
        }
    }

    fun getAllUsers(): List<User> {
        return transaction {
            Users.selectAll().map { row ->
                User(
                    id = row[Users.id],
                    name = row[Users.name],
                    password = row[Users.password],
                    role = row[Users.role]
                )
            }
        }
    }

    fun changePassword(username: String, newPassword: String): Boolean {
        return transaction {
            val updatedRows = Users.update(
                { Users.name eq username }
            ) {
                it[password] = newPassword
            }

            updatedRows > 0
        }
    }


}