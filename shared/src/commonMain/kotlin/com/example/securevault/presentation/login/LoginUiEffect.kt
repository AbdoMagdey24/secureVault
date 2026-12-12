package com.example.securevault.presentation.login

sealed interface LoginUiEffect {
    data class NavigateToScanner(val userId: String) : LoginUiEffect
    data class ShowSnackbar(val message: String) : LoginUiEffect
}
