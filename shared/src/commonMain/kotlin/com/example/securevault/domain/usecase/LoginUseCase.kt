package com.example.securevault.domain.usecase

import com.example.securevault.domain.model.AuthSession
import com.example.securevault.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class LoginUseCase(
    private val authRepository: AuthRepository
) {
    operator fun invoke(username: String, password: String): Flow<Result<AuthSession>> = flow {
        if (username.isBlank() || password.isBlank()) {
            emit(Result.failure(IllegalArgumentException("empty_credentials")))
        } else {
            emit(authRepository.login(username.trim(), password))
        }
    }
}
