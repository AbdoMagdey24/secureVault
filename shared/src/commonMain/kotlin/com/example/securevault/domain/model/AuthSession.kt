package com.example.securevault.domain.model

data class AuthSession(
    val accessToken: String,
    val userId: String,
    val expiresIn: Long
)
