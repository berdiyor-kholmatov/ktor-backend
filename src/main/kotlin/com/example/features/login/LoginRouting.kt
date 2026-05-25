package com.example.features.login

import com.example.features.database.UserRepository
import com.example.security.JWTConfig
import com.example.security.PasswordHasher
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Application.configureLoginRouting() {
    routing {
        post("/auth/login") {
            val receive = call.receive<LoginReceiveModel>()
            val user = UserRepository.fetchUser(receive.login)

            if (user == null) {
                call.respond(HttpStatusCode.BadRequest, "Invalid login, user not found")
                return@post
            }

            if (PasswordHasher.check(receive.password, user.passwordHash)) {
                val token = JWTConfig.generateToken(user.login, user.role)
                call.respond(LoginResponseModel(token))
            } else {
                call.respond(HttpStatusCode.BadRequest, "Invalid password")
            }
        }

        authenticate("auth-jwt") {
            get("/auth/me") {
                val principal = call.principal<JWTPrincipal>()
                val login = principal?.payload?.getClaim("login")?.asString()
                
                if (login != null) {
                    val user = UserRepository.fetchUser(login)
                    if (user != null) {
                        call.respond(mapOf(
                            "login" to user.login,
                            "email" to user.email,
                            "username" to user.username,
                            "role" to user.role
                        ))
                    } else {
                        call.respond(HttpStatusCode.NotFound)
                    }
                } else {
                    call.respond(HttpStatusCode.Unauthorized)
                }
            }
        }
    }
}
