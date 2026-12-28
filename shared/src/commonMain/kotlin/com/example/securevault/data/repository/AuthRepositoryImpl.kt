package com.example.securevault.data.repository

import com.example.securevault.core.network.api.AuthApiService
import com.example.securevault.core.network.dto.LoginRequestDto
import com.example.securevault.core.security.Encryptor
import com.example.securevault.core.storage.SessionStorage
import com.example.securevault.core.util.safeSuspendCall
import com.example.securevault.data.mapper.toDomain
import com.example.securevault.domain.model.AuthSession
import com.example.securevault.domain.repository.AuthRepository
import org.koin.core.annotation.Named
import org.koin.core.annotation.Single

@Single(binds = [AuthRepository::class])
class AuthRepositoryImpl(
    private val authApiService: AuthApiService,
    private val sessionStorage: SessionStorage,
    @Named("network") private val payloadEncryptor: Encryptor
) : AuthRepository {

    override suspend fun login(username: String, password: String): Result<AuthSession> {
        return safeSuspendCall {
            val encryptedUsername = payloadEncryptor.encrypt(username)
            val encryptedPassword = payloadEncryptor.encrypt(password)
            val response = authApiService.login(LoginRequestDto(encryptedUsername, encryptedPassword))
            val session = response.toDomain()
            sessionStorage.saveToken(session.accessToken)
            sessionStorage.saveUserId(session.userId)
            session
        }
    }

    override suspend fun logout(): Result<Unit> {
        return safeSuspendCall {
            try {
                authApiService.logout()
            } catch (_: Exception) {
                // Ignore remote logout errors and proceed to clear local session
            } finally {
                sessionStorage.clearSession()
            }
        }
    }

    override fun hasActiveSession(): Boolean {
        return sessionStorage.hasToken()
    }
}
