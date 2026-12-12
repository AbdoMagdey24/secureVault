package com.example.securevault.core.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class VaultVerifyRequestDto(
    val encryptedQrPayload: String
)
