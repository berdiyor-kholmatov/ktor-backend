package com.example.features.admin

import com.example.features.database.VideoRepository
import com.example.model.VideoDto
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Application.configureAdminRouting() {
    routing {
        authenticate("auth-jwt") {
            // Check if user is ADMIN
            install(createRouteScopedPlugin("AdminCheck") {
                on(AuthenticationChecked) { call ->
                    val principal = call.principal<JWTPrincipal>()
                    val role = principal?.payload?.getClaim("role")?.asString()
                    if (role != "ADMIN") {
                        call.respond(HttpStatusCode.Forbidden, "Admin access required, P:$principal")
                        return@on
                    }
                }
            })

            post("/admin/videos") {
                val video = call.receive<VideoDto>()
                val id = VideoRepository.createVideo(video)
                call.respond(HttpStatusCode.Created, mapOf("id" to id))
            }

            put("/admin/videos/{id}") {
                val id = call.parameters["id"]?.toIntOrNull()
                if (id == null) {
                    call.respond(HttpStatusCode.BadRequest, "Invalid ID")
                    return@put
                }
                val video = call.receive<VideoDto>()
                VideoRepository.updateVideo(id, video)
                call.respond(HttpStatusCode.OK)
            }

            delete("/admin/videos/{id}") {
                val id = call.parameters["id"]?.toIntOrNull()
                if (id == null) {
                    call.respond(HttpStatusCode.BadRequest, "Invalid ID")
                    return@delete
                }
                VideoRepository.deleteVideo(id)
                call.respond(HttpStatusCode.OK)
            }
        }
    }
}
