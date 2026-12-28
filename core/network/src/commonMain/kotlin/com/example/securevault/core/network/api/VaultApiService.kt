package com.example.securevault.core.network.api

import com.example.securevault.core.network.dto.VaultImageResponseDto
import com.example.securevault.core.network.dto.VaultVerifyRequestDto
import com.example.securevault.core.network.dto.VaultVerifyResponseDto
import com.example.securevault.core.network.endpoints.VaultEndpoints
import com.example.securevault.core.network.safeApiCall
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody

class VaultApiService(
    private val httpClient: HttpClient
) {
    suspend fun verifyVault(request: VaultVerifyRequestDto): VaultVerifyResponseDto {
        return try {
            safeApiCall {
                httpClient.post(VaultEndpoints.VERIFY) {
                    setBody(request)
                }
            }
        } catch (e: Exception) {
            val cleanMsg = e.message ?: "Invalid or corrupted vault payload"
            VaultVerifyResponseDto(
                status = "FAILED",
                vaultId = "",
                message = cleanMsg
            )
        }
    }

    suspend fun getVaultImage(): VaultImageResponseDto {
        return safeApiCall {
            httpClient.get(VaultEndpoints.IMAGE)
        }
    }
}
