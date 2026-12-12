package com.example.securevault.presentation.scanner

import androidx.compose.ui.graphics.ImageBitmap
import com.example.securevault.domain.model.VaultVerificationResult

data class ScannerState(
    val isLoading: Boolean = false,
    val verificationResult: VaultVerificationResult? = null,
    val errorMessage: String? = null,
    val languageCode: String = "en",
    val selectedImageBytes: ByteArray? = null,
    val selectedImageBitmap: ImageBitmap? = null
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is ScannerState) return false
        if (isLoading != other.isLoading) return false
        if (verificationResult != other.verificationResult) return false
        if (errorMessage != other.errorMessage) return false
        if (languageCode != other.languageCode) return false
        if (selectedImageBytes != null) {
            if (other.selectedImageBytes == null) return false
            if (!selectedImageBytes.contentEquals(other.selectedImageBytes)) return false
        } else if (other.selectedImageBytes != null) return false
        if (selectedImageBitmap != other.selectedImageBitmap) return false
        return true
    }

    override fun hashCode(): Int {
        var result = isLoading.hashCode()
        result = 31 * result + (verificationResult?.hashCode() ?: 0)
        result = 31 * result + (errorMessage?.hashCode() ?: 0)
        result = 31 * result + languageCode.hashCode()
        result = 31 * result + (selectedImageBytes?.contentHashCode() ?: 0)
        result = 31 * result + (selectedImageBitmap?.hashCode() ?: 0)
        return result
    }
}
