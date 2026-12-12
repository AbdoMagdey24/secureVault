package com.example.securevault.presentation.login

import androidx.lifecycle.viewModelScope
import com.example.securevault.domain.usecase.LoginUseCase
import com.example.securevault.localization.changeAppLocale
import com.example.securevault.presentation.base.BaseViewModel
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart

class LoginViewModel(
    private val loginUseCase: LoginUseCase
) : BaseViewModel<LoginUiState, LoginUiEffect>(LoginUiState()) {

    fun onUsernameChanged(username: String) {
        setState { copy(username = username, errorMessage = null) }
    }

    fun onPasswordChanged(password: String) {
        setState { copy(password = password, errorMessage = null) }
    }

    fun onLanguageToggled() {
        val newLang = if (currentState.languageCode == "en") "ar" else "en"
        changeAppLocale(newLang)
        setState { copy(languageCode = newLang) }
    }

    fun onLoginClicked() {
        loginUseCase(currentState.username, currentState.password)
            .onStart {
                setState { copy(isLoading = true, errorMessage = null) }
            }
            .onEach { result ->
                result.onSuccess { session ->
                    setState { copy(isLoading = false) }
                    setEffect(LoginUiEffect.NavigateToScanner(session.userId))
                }.onFailure { error ->
                    val errorKey = error.message ?: "invalid_credentials"
                    setState { copy(isLoading = false, errorMessage = errorKey) }
                    setEffect(LoginUiEffect.ShowSnackbar(errorKey))
                }
            }
            .catch { exception ->
                val errorKey = exception.message ?: "invalid_credentials"
                setState { copy(isLoading = false, errorMessage = errorKey) }
                setEffect(LoginUiEffect.ShowSnackbar(errorKey))
            }
            .onCompletion {
                // Done loading
            }
            .launchIn(viewModelScope)
    }
}
