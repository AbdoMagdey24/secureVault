package com.example.securevault

import androidx.compose.animation.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.example.securevault.domain.model.VaultVerificationResult
import com.example.securevault.presentation.login.LoginScreen
import com.example.securevault.presentation.login.LoginViewModel
import com.example.securevault.presentation.result.ResultScreen
import com.example.securevault.presentation.result.ResultViewModel
import com.example.securevault.presentation.scanner.ScannerScreen
import com.example.securevault.presentation.scanner.ScannerViewModel
import org.koin.compose.KoinContext
import org.koin.compose.koinInject

sealed interface Screen {
    data object Login : Screen
    data object Scanner : Screen
    data class Result(val verificationResult: VaultVerificationResult?) : Screen
}

@Composable
fun App() {
    KoinContext {
        val backStack = remember { mutableStateListOf<Screen>(Screen.Login) }
        val currentScreen = backStack.lastOrNull() ?: Screen.Login

        val loginViewModel: LoginViewModel = koinInject()
        val scannerViewModel: ScannerViewModel = koinInject()
        val resultViewModel: ResultViewModel = koinInject()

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
            scannerViewModel.resetState()
            resultViewModel.resetState()
            loginViewModel.onUsernameChanged("")
            loginViewModel.onPasswordChanged("")
            backStack.clear()
            backStack.add(Screen.Login)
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
                                    backStack.add(Screen.Scanner)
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
                                    backStack.add(Screen.Result(verification))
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
                                    backStack.clear()
                                    backStack.add(Screen.Scanner)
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
