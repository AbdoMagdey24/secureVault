package com.example.securevault

import androidx.compose.animation.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.example.securevault.core.storage.SessionStorage
import com.example.securevault.domain.model.VaultVerificationResult
import com.example.securevault.presentation.login.LoginScreen
import com.example.securevault.presentation.login.LoginViewModel
import com.example.securevault.presentation.result.ResultScreen
import com.example.securevault.presentation.result.ResultViewModel
import com.example.securevault.presentation.scanner.ScannerScreen
import com.example.securevault.presentation.scanner.ScannerViewModel
import org.koin.compose.KoinContext
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

sealed interface Screen {
    data object Login : Screen
    data object Scanner : Screen
    data class Result(val verificationResult: VaultVerificationResult?) : Screen
}

@Composable
fun App() {
    KoinContext {
        val sessionStorage: SessionStorage = remember {
            object : KoinComponent {
                val storage: SessionStorage by inject()
            }.storage
        }
        var currentScreen by remember { mutableStateOf<Screen>(Screen.Login) }

        val loginViewModel: LoginViewModel = remember {
            object : KoinComponent {
                val vm: LoginViewModel by inject()
            }.vm
        }

        val scannerViewModel: ScannerViewModel = remember {
            object : KoinComponent {
                val vm: ScannerViewModel by inject()
            }.vm
        }

        val resultViewModel: ResultViewModel = remember {
            object : KoinComponent {
                val vm: ResultViewModel by inject()
            }.vm
        }

        val loginUiState by loginViewModel.uiState.collectAsState()
        val scannerUiState by scannerViewModel.uiState.collectAsState()
        val resultUiState by resultViewModel.uiState.collectAsState()

        val activeLanguageCode = when (currentScreen) {
            is Screen.Login -> loginUiState.languageCode
            is Screen.Scanner -> scannerUiState.languageCode
            is Screen.Result -> resultUiState.languageCode
        }
        val layoutDirection = if (activeLanguageCode == "ar") LayoutDirection.Rtl else LayoutDirection.Ltr

        val performLogout = {
            sessionStorage.clearSession()
            scannerViewModel.resetState()
            resultViewModel.resetState()
            loginViewModel.onUsernameChanged("")
            loginViewModel.onPasswordChanged("")
            currentScreen = Screen.Login
        }

        CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
            MaterialTheme {
                AnimatedContent(
                    targetState = currentScreen,
                    transitionSpec = {
                        if (targetState is Screen.Login) {
                            (slideInHorizontally { width -> -width } + fadeIn()).togetherWith(
                                slideOutHorizontally { width -> width } + fadeOut()
                            )
                        } else {
                            (slideInHorizontally { width -> width } + fadeIn()).togetherWith(
                                slideOutHorizontally { width -> -width } + fadeOut()
                            )
                        }
                    }
                ) { screen ->
                    when (screen) {
                        is Screen.Login -> {
                            LoginScreen(
                                viewModel = loginViewModel,
                                onNavigateToScanner = { _ ->
                                    currentScreen = Screen.Scanner
                                }
                            )
                        }
                        is Screen.Scanner -> {
                            ScannerScreen(
                                viewModel = scannerViewModel,
                                onNavigateToLogin = {
                                    performLogout()
                                },
                                onNavigateToResult = { verification ->
                                    currentScreen = Screen.Result(verification)
                                }
                            )
                        }
                        is Screen.Result -> {
                            ResultScreen(
                                viewModel = resultViewModel,
                                verificationResult = screen.verificationResult,
                                onScanAnother = {
                                    scannerViewModel.resetState()
                                    resultViewModel.resetState()
                                    currentScreen = Screen.Scanner
                                },
                                onLogout = {
                                    performLogout()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
