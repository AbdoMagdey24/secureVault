package com.example.securevault.core.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class VaultVerifyResponseDto(
    val status: String,
    val vaultId: String,
    val message: String
)
