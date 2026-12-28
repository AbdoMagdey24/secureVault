package com.example.securevault.core.network

sealed class ApiException(message: String, cause: Throwable? = null) : Exception(message, cause) {
    class Unauthorized(message: String = "invalid_credentials") : ApiException(message)
    class ServerError(message: String, val statusCode: Int) : ApiException(message)
    class NetworkError(message: String, cause: Throwable? = null) : ApiException(message, cause)
    class Unknown(message: String, cause: Throwable? = null) : ApiException(message, cause)
}
