package com.example.securevault.data.mapper

import com.example.securevault.core.network.dto.LoginResponseDto
import com.example.securevault.domain.model.AuthSession

fun LoginResponseDto.toDomain(): AuthSession {
    return AuthSession(
        accessToken = accessToken,
        userId = userId,
        expiresIn = expiresIn
    )
}
