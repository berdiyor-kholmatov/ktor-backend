package com.example.features.register

import com.example.features.database.UserEntity
import com.example.features.database.UserRepository
import com.example.security.JWTConfig
import com.example.security.PasswordHasher
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Application.configureRegisterRouting() {
    routing {
        post("/auth/register") {
            val receive = call.receive<RegisterReceiveModel>()
            
            val userExists = UserRepository.fetchUser(receive.login)
            if (userExists != null) {
                call.respond(HttpStatusCode.Conflict, "User already exists")
                return@post
            }

            val hashedPassword = PasswordHasher.hash(receive.password)
            val newUser = UserEntity(
                login = receive.login,
                passwordHash = hashedPassword,
                email = receive.email,
                username = receive.login // Use login as default username
            )

            try {
                UserRepository.insert(newUser)
                val token = JWTConfig.generateToken(newUser.login, newUser.role)
                call.respond(RegisterResponseModel(token))
            } catch (e: Exception) {
                call.respond(HttpStatusCode.InternalServerError, "Failed to register user")
            }
        }
    }
}
