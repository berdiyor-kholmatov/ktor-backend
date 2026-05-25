package com.example

import com.example.features.admin.configureAdminRouting
import com.example.features.database.DatabaseFactory
import com.example.features.login.configureLoginRouting
import com.example.features.register.configureRegisterRouting
import com.example.features.videos.configureVideoRouting
import com.example.plugins.configureRouting
import com.example.plugins.configureSerialization
import com.example.security.JWTConfig
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.response.*

fun main(args: Array<String>) {
    io.ktor.server.cio.EngineMain.main(args)
}

fun Application.module() {
    val config = environment.config
    DatabaseFactory.init(config)
    JWTConfig.init(config)

    install(Authentication) {
        jwt("auth-jwt") {
            realm = config.property("jwt.realm").getString()
            verifier(JWTConfig.getVerifier())
            validate { credential ->
                if (credential.payload.getClaim("login").asString() != "") {
                    JWTPrincipal(credential.payload)
                } else {
                    null
                }
            }
            challenge { defaultScheme, realm ->
                call.respond(io.ktor.http.HttpStatusCode.Unauthorized, "Token is not valid or has expired")
            }
        }
    }

    configureSerialization()
    configureRouting()
    configureRegisterRouting()
    configureLoginRouting()
    configureVideoRouting()
    configureAdminRouting()
}
