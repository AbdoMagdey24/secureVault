package com.example.securevault.core.network.api

import com.example.securevault.core.network.dto.LoginRequestDto
import com.example.securevault.core.network.dto.LoginResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.content.TextContent
import io.ktor.http.isSuccess
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive

class AuthApiService(
    private val httpClient: HttpClient
) {
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    suspend fun login(request: LoginRequestDto): LoginResponseDto {
        val requestBody = json.encodeToString(LoginRequestDto.serializer(), request)
        val response = httpClient.post("api/v1/auth/login") {
            setBody(TextContent(requestBody, ContentType.Application.Json))
        }
        val responseText = response.bodyAsText()
        if (!response.status.isSuccess()) {
            val parsedMsg = parseErrorMessage(responseText, "invalid_credentials")
            val errorKey = if (parsedMsg.contains("credentials", ignoreCase = true) || response.status.value == 401) {
                "invalid_credentials"
            } else {
                parsedMsg
            }
            throw Exception(errorKey)
        }
        return json.decodeFromString(LoginResponseDto.serializer(), responseText)
    }

    suspend fun logout() {
        runCatching {
            httpClient.post("api/v1/auth/logout")
        }
    }
}

fun parseErrorMessage(responseText: String, defaultMsg: String): String {
    if (responseText.isBlank() || responseText.trim().startsWith("<")) {
        return defaultMsg
    }
    return runCatching {
        val json = Json { ignoreUnknownKeys = true; isLenient = true }
        val jsonObj = json.parseToJsonElement(responseText) as? JsonObject
        jsonObj?.get("message")?.jsonPrimitive?.content ?: defaultMsg
    }.getOrDefault(defaultMsg)
}
