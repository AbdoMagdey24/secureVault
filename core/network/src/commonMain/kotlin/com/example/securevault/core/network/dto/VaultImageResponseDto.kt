package com.example.securevault.core.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class VaultImageResponseDto(
    val imageBase64: String = "",
    val vaultId: String = ""
)
