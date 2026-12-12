package com.example.securevault.data.mapper

import com.example.securevault.core.network.dto.VaultVerifyResponseDto
import com.example.securevault.domain.model.VaultVerificationResult

fun VaultVerifyResponseDto.toDomain(): VaultVerificationResult {
    return VaultVerificationResult(
        isVerified = status.equals("VERIFIED", ignoreCase = true),
        vaultId = vaultId,
        message = message
    )
}
