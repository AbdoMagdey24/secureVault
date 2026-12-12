package com.example.securevault.data.repository

import com.example.securevault.core.network.api.VaultApiService
import com.example.securevault.core.network.dto.VaultVerifyRequestDto
import com.example.securevault.core.network.security.PayloadEncryptor
import com.example.securevault.data.mapper.toDomain
import com.example.securevault.domain.model.VaultImageModel
import com.example.securevault.domain.model.VaultVerificationResult
import com.example.securevault.domain.repository.VaultRepository

class VaultRepositoryImpl(
    private val vaultApiService: VaultApiService,
    private val payloadEncryptor: PayloadEncryptor
) : VaultRepository {

    override suspend fun verifyQrCode(rawQrContent: String): Result<VaultVerificationResult> {
        return runCatching {
            val encryptedPayload = payloadEncryptor.encrypt(rawQrContent)
            val response = vaultApiService.verifyVault(VaultVerifyRequestDto(encryptedPayload))
            response.toDomain()
        }
    }

    override suspend fun getVaultImage(): Result<VaultImageModel> {
        return runCatching {
            val response = vaultApiService.getVaultImage()
            VaultImageModel(
                imageBase64 = response.imageBase64,
                vaultId = response.vaultId
            )
        }
    }
}
