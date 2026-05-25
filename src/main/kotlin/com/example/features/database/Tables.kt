package com.example.features.database

import com.example.model.VideoQualityDto
import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.datetime.datetime


object Users : Table("users") {
    val id = integer("id").autoIncrement()
    val login = varchar("login", 50).uniqueIndex()
    val passwordHash = varchar("password_hash", 128)
    val email = varchar("email", 100).uniqueIndex()
    val username = varchar("username", 100)
    val role = varchar("role", 20).default("USER") // USER, ADMIN

    override val primaryKey = PrimaryKey(id)
}

object RefreshTokens : Table("refresh_tokens") {
    val userId = integer("user_id").references(Users.id)
    val token = varchar("token", 128).uniqueIndex()
    val expiresAt = datetime("expires_at")

    override val primaryKey = PrimaryKey(token)
}

object Videos : Table("videos") {
    val id = integer("id").autoIncrement()
    val title = varchar("title", 255)
    val description = text("description")
    val thumbnailUrl = varchar("thumbnail_url", 512)

    override val primaryKey = PrimaryKey(id)
}

object VideoSources : Table("video_sources") {
    val id = integer("id").autoIncrement()
    val videoId = integer("video_id").references(Videos.id)
    val quality = enumerationByName("quality", 20, VideoQualityDto::class)
    val url = varchar("url", 512)

    override val primaryKey = PrimaryKey(id)
}
