package com.example.features.register

import kotlinx.serialization.Serializable

@Serializable
data class RegisterReceiveModel(
    val login: String,
    val email: String,
    val password: String,
)

@Serializable
data class RegisterResponseModel(
    val token: String,
)
