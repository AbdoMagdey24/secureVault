package com.example.securevault.core.network.api

import com.example.securevault.core.network.dto.LoginRequestDto
import com.example.securevault.core.network.dto.LoginResponseDto
import com.example.securevault.core.network.endpoints.AuthEndpoints
import com.example.securevault.core.network.safeApiCall
import io.ktor.client.HttpClient
import io.ktor.client.request.post
import io.ktor.client.request.setBody

class AuthApiService(
    private val httpClient: HttpClient
) {
    suspend fun login(request: LoginRequestDto): LoginResponseDto {
        return safeApiCall {
            httpClient.post(AuthEndpoints.LOGIN) {
                setBody(request)
            }
        }
    }

    suspend fun logout() {
        runCatching {
            safeApiCall<Unit> {
                httpClient.post(AuthEndpoints.LOGOUT)
            }
        }
    }
}
