package com.example.securevault.core.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class LoginResponseDto(
    val accessToken: String,
    val userId: String,
    val expiresIn: Long
)
