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
                it[email] = user.email
            } get Users.id
        }
    }

    fun getUserByEmail(email: String): User? {
        return transaction {
            Users.select { Users.email eq email }
                .map { row ->
                    User(
                        id = row[Users.id],
                        name = row[Users.name],
                        password = row[Users.password],
                        email = row[Users.email]
                    )
                }
                .singleOrNull()
        }
    }

    fun getAllUsers(): List<User> {
        return transaction {
            Users.selectAll().map { row ->
                User(
                    id = row[Users.id],
                    name = row[Users.name],
                    password = row[Users.password],
                    email = row[Users.email]
                )
            }
        }
    }
}
