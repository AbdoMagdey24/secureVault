package com.example.securevault.core.network

import io.ktor.client.call.body
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive

val sharedJson: Json = Json {
    ignoreUnknownKeys = true
    isLenient = true
    prettyPrint = true
}

fun parseErrorMessage(responseText: String, defaultMsg: String): String {
    if (responseText.isBlank() || responseText.trim().startsWith("<")) {
        return defaultMsg
    }
    return runCatching {
        val jsonObj = sharedJson.parseToJsonElement(responseText) as? JsonObject
        jsonObj?.get("message")?.jsonPrimitive?.content ?: defaultMsg
    }.getOrDefault(defaultMsg)
}

suspend inline fun <reified T> safeApiCall(
    crossinline call: suspend () -> HttpResponse
): T {
    val response = try {
        call()
    } catch (e: Exception) {
        if (e is ApiException) throw e
        throw ApiException.NetworkError(e.message ?: "Network error occurred", e)
    }

    if (response.status.isSuccess()) {
        return try {
            response.body<T>()
        } catch (e: Exception) {
            throw ApiException.Unknown("Failed to parse response body: ${e.message}", e)
        }
    } else {
        val responseText = try {
            response.bodyAsText()
        } catch (_: Exception) {
            ""
        }
        val parsedMsg = parseErrorMessage(responseText, "invalid_credentials")
        val errorKey = if (response.status.value == 401 || parsedMsg.contains("credentials", ignoreCase = true)) {
            "invalid_credentials"
        } else {
            parsedMsg
        }
        when (response.status.value) {
            401 -> throw ApiException.Unauthorized(errorKey)
            else -> throw ApiException.ServerError(errorKey, response.status.value)
        }
    }
}
