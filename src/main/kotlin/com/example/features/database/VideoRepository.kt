package com.example.features.database

import com.example.model.VideoDto
import com.example.model.VideoSourceDto
import org.jetbrains.exposed.v1.core.*
import org.jetbrains.exposed.v1.core.or
import org.jetbrains.exposed.v1.jdbc.*

object VideoRepository {
    suspend fun getAllVideos(): List<VideoDto> = DatabaseFactory.dbQuery {
        val videos = Videos.selectAll().toList()
        val sourcesMap = VideoSources.selectAll().toList().groupBy { it[VideoSources.videoId] }

        videos.map { row ->
            val videoId = row[Videos.id]
            VideoDto(
                id = videoId,
                title = row[Videos.title],
                description = row[Videos.description],
                thumbnailUrl = row[Videos.thumbnailUrl],
                sources = sourcesMap[videoId]?.map { sourceRow ->
                    VideoSourceDto(
                        quality = sourceRow[VideoSources.quality],
                        url = sourceRow[VideoSources.url]
                    )
                } ?: emptyList()
            )
        }
    }

    suspend fun getVideoById(id: Int): VideoDto? = DatabaseFactory.dbQuery {
        val videoRow = Videos.selectAll().where { Videos.id eq id }.singleOrNull() ?: return@dbQuery null
        val sources = VideoSources.selectAll().where { VideoSources.videoId eq id }.map {
            VideoSourceDto(
                quality = it[VideoSources.quality],
                url = it[VideoSources.url]
            )
        }

        VideoDto(
            id = videoRow[Videos.id],
            title = videoRow[Videos.title],
            description = videoRow[Videos.description],
            thumbnailUrl = videoRow[Videos.thumbnailUrl],
            sources = sources
        )
    }

    suspend fun searchVideos(query: String): List<VideoDto> = DatabaseFactory.dbQuery {
        val videos = Videos.selectAll().where {
            (Videos.title.lowerCase() like "%${query.lowercase()}%") or
                    (Videos.description.lowerCase() like "%${query.lowercase()}%")
        }.toList()
        
        val videoIds = videos.map { it[Videos.id] }
        val sourcesMap = VideoSources.selectAll().where { VideoSources.videoId inList videoIds }
            .toList().groupBy { it[VideoSources.videoId] }

        videos.map { row ->
            val videoId = row[Videos.id]
            VideoDto(
                id = videoId,
                title = row[Videos.title],
                description = row[Videos.description],
                thumbnailUrl = row[Videos.thumbnailUrl],
                sources = sourcesMap[videoId]?.map { sourceRow ->
                    VideoSourceDto(
                        quality = sourceRow[VideoSources.quality],
                        url = sourceRow[VideoSources.url]
                    )
                } ?: emptyList()
            )
        }
    }

    suspend fun createVideo(video: VideoDto): Int = DatabaseFactory.dbQuery {
        val id = Videos.insert {
            it[title] = video.title
            it[description] = video.description
            it[thumbnailUrl] = video.thumbnailUrl
        } get Videos.id

        video.sources.forEach { source ->
            VideoSources.insert {
                it[videoId] = id
                it[quality] = source.quality
                it[url] = source.url
            }
        }
        id
    }

    suspend fun updateVideo(id: Int, video: VideoDto) = DatabaseFactory.dbQuery {
        Videos.update({ Videos.id eq id }) {
            it[title] = video.title
            it[description] = video.description
            it[thumbnailUrl] = video.thumbnailUrl
        }

        VideoSources.deleteWhere { videoId eq id }
        video.sources.forEach { source ->
            VideoSources.insert {
                it[videoId] = id
                it[quality] = source.quality
                it[url] = source.url
            }
        }
    }

    suspend fun deleteVideo(id: Int) = DatabaseFactory.dbQuery {
        VideoSources.deleteWhere { videoId eq id }
        Videos.deleteWhere { Videos.id eq id }
    }
}
