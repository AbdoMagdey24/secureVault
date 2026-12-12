package com.example.securevault.presentation.scanner

sealed interface ScannerIntent {
    data class OnQrScanned(val rawContent: String) : ScannerIntent
    data class OnImagePicked(val bytes: ByteArray?) : ScannerIntent
    data object OnClearImage : ScannerIntent
    data object OnUploadImage : ScannerIntent
    data object OnLogoutClicked : ScannerIntent
    data object OnLanguageToggled : ScannerIntent
    data object OnResetResult : ScannerIntent
}
