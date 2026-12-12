package com.example.securevault.domain.model

data class VaultVerificationResult(
    val isVerified: Boolean,
    val vaultId: String,
    val message: String
)
