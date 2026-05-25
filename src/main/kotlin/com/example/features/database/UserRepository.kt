package com.example.features.database

import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.core.eq


object UserRepository {
    suspend fun insert(userModel: UserEntity) = DatabaseFactory.dbQuery {
        Users.insert {
            it[login] = userModel.login
            it[passwordHash] = userModel.passwordHash
            it[email] = userModel.email
            it[username] = userModel.username
            it[role] = userModel.role
        }
    }

    suspend fun fetchUser(login: String): UserEntity? = DatabaseFactory.dbQuery {
        Users.selectAll().where { Users.login eq login }
            .map {
                UserEntity(
                    id = it[Users.id],
                    login = it[Users.login],
                    passwordHash = it[Users.passwordHash],
                    email = it[Users.email],
                    username = it[Users.username],
                    role = it[Users.role]
                )
            }.singleOrNull()
    }
}

data class UserEntity(
    val id: Int = 0,
    val login: String,
    val passwordHash: String,
    val email: String,
    val username: String,
    val role: String = "ADMIN"
)
