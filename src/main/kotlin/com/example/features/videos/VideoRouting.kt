package com.example.features.videos

import com.example.features.database.VideoRepository
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Application.configureVideoRouting() {
    routing {
        authenticate("auth-jwt") {
            get("/videos") {
                val videos = VideoRepository.getAllVideos()
                call.respond(videos)
            }

            get("/videos/{id}") {
                val id = call.parameters["id"]?.toIntOrNull()
                if (id == null) {
                    call.respond(HttpStatusCode.BadRequest, "Invalid ID format")
                    return@get
                }
                val video = VideoRepository.getVideoById(id)
                if (video == null) {
                    call.respond(HttpStatusCode.NotFound, "Video not found")
                } else {
                    call.respond(video)
                }
            }

            get("/videos/search") {
                val query = call.request.queryParameters["q"]
                if (query.isNullOrBlank()) {
                    call.respond(HttpStatusCode.BadRequest, "Query parameter 'q' is required")
                    return@get
                }
                val videos = VideoRepository.searchVideos(query)
                call.respond(videos)
            }
        }
    }
}
