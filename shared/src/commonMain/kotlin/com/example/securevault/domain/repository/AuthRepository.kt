package com.example.securevault.domain.repository

import com.example.securevault.domain.model.AuthSession

interface AuthRepository {
    suspend fun login(username: String, password: String): Result<AuthSession>
    suspend fun logout(): Result<Unit>
    fun hasActiveSession(): Boolean
}
