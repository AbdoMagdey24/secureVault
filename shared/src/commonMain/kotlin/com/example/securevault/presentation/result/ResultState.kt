package com.example.securevault.presentation.result

import androidx.compose.ui.graphics.ImageBitmap
import com.example.securevault.domain.model.VaultVerificationResult

data class ResultState(
    val verificationResult: VaultVerificationResult? = null,
    val isLoadingImage: Boolean = false,
    val previewImageBitmap: ImageBitmap? = null,
    val imageErrorMessage: String? = null,
    val languageCode: String = "en"
)
