package com.example.securevault.domain.usecase

import com.example.securevault.domain.model.VaultImageModel
import com.example.securevault.domain.repository.VaultRepository
import org.koin.core.annotation.Factory

@Factory
class GetVaultImageUseCase(
    private val vaultRepository: VaultRepository
) {
    suspend operator fun invoke(): Result<VaultImageModel> {
        return vaultRepository.getVaultImage()
    }
}
