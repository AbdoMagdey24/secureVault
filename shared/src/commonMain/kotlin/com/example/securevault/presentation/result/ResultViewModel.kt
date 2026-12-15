package com.example.securevault.presentation.result

import androidx.lifecycle.viewModelScope
import com.example.securevault.core.storage.SessionStorage
import com.example.securevault.core.util.decodeBase64ToByteArray
import com.example.securevault.domain.model.VaultVerificationResult
import com.example.securevault.domain.usecase.GetVaultImageUseCase
import com.example.securevault.domain.usecase.LogoutUseCase
import com.example.securevault.localization.changeAppLocale
import com.example.securevault.presentation.base.BaseViewModel
import com.example.securevault.presentation.scanner.toImageBitmap
import kotlinx.coroutines.launch
import org.koin.core.annotation.Factory

sealed interface ResultUiEffect {
    data object NavigateToLogin : ResultUiEffect
    data class ShowSnackbar(val message: String) : ResultUiEffect
}

@Factory
class ResultViewModel(
    private val getVaultImageUseCase: GetVaultImageUseCase,
    private val sessionStorage: SessionStorage,
    private val logoutUseCase: LogoutUseCase
) : BaseViewModel<ResultState, ResultUiEffect>(ResultState()) {

    fun initResult(verificationResult: VaultVerificationResult?, languageCode: String) {
        setState {
            copy(
                verificationResult = verificationResult,
                languageCode = languageCode,
                previewImageBitmap = null,
                isLoadingImage = false,
                imageErrorMessage = null
            )
        }
    }

    fun fetchVaultImage() {
        viewModelScope.launch {
            setState { copy(isLoadingImage = true, imageErrorMessage = null) }
            val result = getVaultImageUseCase()
            result.onSuccess { model ->
                try {
                    val bytes = model.imageBase64.decodeBase64ToByteArray()
                    val bitmap = bytes.toImageBitmap()
                    if (bitmap != null) {
                        setState { copy(isLoadingImage = false, previewImageBitmap = bitmap) }
                    } else {
                        setState { copy(isLoadingImage = false, imageErrorMessage = "Failed to render decoded image") }
                    }
                } catch (e: Exception) {
                    setState { copy(isLoadingImage = false, imageErrorMessage = e.message ?: "Failed to decode image") }
                }
            }.onFailure { error ->
                val cleanMsg = error.message ?: "Failed to fetch image"
                setState { copy(isLoadingImage = false, imageErrorMessage = cleanMsg) }
            }
        }
    }

    fun toggleLanguage() {
        val newLang = if (currentState.languageCode == "en") "ar" else "en"
        changeAppLocale(newLang)
        setState { copy(languageCode = newLang) }
    }

    fun logout() {
        viewModelScope.launch {
            logoutUseCase()
            sessionStorage.clearSession()
            resetState()
            setEffect(ResultUiEffect.NavigateToLogin)
        }
    }

    fun resetState() {
        setState { ResultState(languageCode = currentState.languageCode) }
    }
}
