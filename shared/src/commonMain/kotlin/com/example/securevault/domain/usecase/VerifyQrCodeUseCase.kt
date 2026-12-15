package com.example.securevault.domain.usecase

import com.example.securevault.domain.model.VaultVerificationResult
import com.example.securevault.domain.repository.VaultRepository
import org.koin.core.annotation.Factory

@Factory
class VerifyQrCodeUseCase(
    private val vaultRepository: VaultRepository
) {
    suspend operator fun invoke(rawQrContent: String): Result<VaultVerificationResult> {
        if (rawQrContent.isBlank()) {
            return Result.failure(IllegalArgumentException("empty_qr_content"))
        }
        return vaultRepository.verifyQrCode(rawQrContent.trim())
    }
}
