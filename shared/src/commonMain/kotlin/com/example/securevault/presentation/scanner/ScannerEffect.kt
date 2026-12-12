package com.example.securevault.presentation.scanner

import com.example.securevault.domain.model.VaultVerificationResult

sealed interface ScannerEffect {
    data object NavigateToLogin : ScannerEffect
    data class NavigateToResult(val result: VaultVerificationResult) : ScannerEffect
    data class ShowSnackbar(val message: String) : ScannerEffect
}
