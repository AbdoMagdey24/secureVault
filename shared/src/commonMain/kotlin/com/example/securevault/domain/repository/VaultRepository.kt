package com.example.securevault.domain.repository

import com.example.securevault.domain.model.VaultImageModel
import com.example.securevault.domain.model.VaultVerificationResult

interface VaultRepository {
    suspend fun verifyQrCode(rawQrContent: String): Result<VaultVerificationResult>
    suspend fun getVaultImage(): Result<VaultImageModel>
}
