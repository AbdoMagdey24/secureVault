package com.example.securevault.presentation.scanner

import androidx.lifecycle.viewModelScope
import com.example.securevault.core.storage.SessionStorage
import com.example.securevault.core.util.toBase64String
import com.example.securevault.domain.model.VaultVerificationResult
import com.example.securevault.domain.usecase.LogoutUseCase
import com.example.securevault.domain.usecase.VerifyQrCodeUseCase
import com.example.securevault.localization.changeAppLocale
import com.example.securevault.presentation.base.BaseViewModel
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch

class ScannerViewModel(
    private val verifyQrCodeUseCase: VerifyQrCodeUseCase,
    private val sessionStorage: SessionStorage,
    private val logoutUseCase: LogoutUseCase
) : BaseViewModel<ScannerState, ScannerEffect>(ScannerState()) {

    fun handleIntent(intent: ScannerIntent) {
        when (intent) {
            is ScannerIntent.OnQrScanned -> verifyQr(intent.rawContent)
            is ScannerIntent.OnImagePicked -> {
                val bitmap = intent.bytes?.toImageBitmap()
                setState { copy(selectedImageBytes = intent.bytes, selectedImageBitmap = bitmap, verificationResult = null, errorMessage = null) }
            }
            is ScannerIntent.OnClearImage -> {
                setState { copy(selectedImageBytes = null, selectedImageBitmap = null) }
            }
            is ScannerIntent.OnUploadImage -> {
                val bytes = currentState.selectedImageBytes
                if (bytes != null) {
                    val base64Payload = bytes.toBase64String()
                    verifyQr(base64Payload)
                } else {
                    setEffect(ScannerEffect.ShowSnackbar("please_select_image"))
                }
            }
            is ScannerIntent.OnLogoutClicked -> logout()
            is ScannerIntent.OnLanguageToggled -> toggleLanguage()
            is ScannerIntent.OnResetResult -> setState { copy(verificationResult = null, errorMessage = null, selectedImageBytes = null, selectedImageBitmap = null) }
        }
    }

    private fun verifyQr(rawContent: String) {
        flow {
            emit(verifyQrCodeUseCase(rawContent))
        }
            .onStart {
                setState { copy(isLoading = true, errorMessage = null, verificationResult = null) }
            }
            .onEach { result ->
                result.onSuccess { verification ->
                    setState { copy(isLoading = false, verificationResult = verification) }
                    setEffect(ScannerEffect.NavigateToResult(verification))
                }.onFailure { error ->
                    val msg = error.message ?: "Upload failed"
                    val failureResult = VaultVerificationResult(isVerified = false, vaultId = "", message = msg)
                    setState { copy(isLoading = false, errorMessage = msg, verificationResult = failureResult) }
                    setEffect(ScannerEffect.NavigateToResult(failureResult))
                }
            }
            .catch { e ->
                val msg = e.message ?: "Upload failed"
                val failureResult = VaultVerificationResult(isVerified = false, vaultId = "", message = msg)
                setState { copy(isLoading = false, errorMessage = msg, verificationResult = failureResult) }
                setEffect(ScannerEffect.NavigateToResult(failureResult))
            }
            .onCompletion {
                setState { copy(isLoading = false) }
            }
            .launchIn(viewModelScope)
    }

    fun resetState() {
        setState { ScannerState(languageCode = currentState.languageCode) }
    }

    private fun logout() {
        viewModelScope.launch {
            logoutUseCase()
            sessionStorage.clearSession()
            resetState()
            setEffect(ScannerEffect.NavigateToLogin)
        }
    }

    private fun toggleLanguage() {
        val newLang = if (currentState.languageCode == "en") "ar" else "en"
        changeAppLocale(newLang)
        setState { copy(languageCode = newLang) }
    }
}
