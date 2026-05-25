package com.example.model

import kotlinx.serialization.Serializable

@Serializable
enum class VideoQualityDto {
    P480,
    P720,
    P1080
}

@Serializable
data class VideoSourceDto(
    val quality: VideoQualityDto,
    val url: String
)

@Serializable
data class VideoDto(
    val id: Int,
    val title: String,
    val description: String,
    val thumbnailUrl: String,
    val sources: List<VideoSourceDto>
)
