package com.example.securevault.core.network.api

import com.example.securevault.core.network.dto.VaultImageResponseDto
import com.example.securevault.core.network.dto.VaultVerifyRequestDto
import com.example.securevault.core.network.dto.VaultVerifyResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.content.TextContent
import io.ktor.http.isSuccess
import kotlinx.serialization.json.Json

class VaultApiService(
    private val httpClient: HttpClient
) {
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    suspend fun verifyVault(request: VaultVerifyRequestDto): VaultVerifyResponseDto {
        val requestBody = json.encodeToString(VaultVerifyRequestDto.serializer(), request)
        val response = httpClient.post("api/v1/vault/verify") {
            setBody(TextContent(requestBody, ContentType.Application.Json))
        }
        val responseText = response.bodyAsText()
        if (!response.status.isSuccess()) {
            val parsedError = runCatching { json.decodeFromString(VaultVerifyResponseDto.serializer(), responseText) }.getOrNull()
            if (parsedError != null && parsedError.message.isNotBlank()) {
                return parsedError
            }
            val cleanMsg = parseErrorMessage(responseText, "Invalid or corrupted vault payload")
            return VaultVerifyResponseDto(
                status = "FAILED",
                vaultId = "",
                message = cleanMsg
            )
        }
        return json.decodeFromString(VaultVerifyResponseDto.serializer(), responseText)
    }

    suspend fun getVaultImage(): VaultImageResponseDto {
        val response = httpClient.get("api/v1/vault/image")
        val responseText = response.bodyAsText()
        if (!response.status.isSuccess()) {
            val cleanMsg = parseErrorMessage(responseText, "Failed to load uploaded image from server")
            throw Exception(cleanMsg)
        }
        return json.decodeFromString(VaultImageResponseDto.serializer(), responseText)
    }
}
