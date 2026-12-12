package com.example.securevault.di

import com.example.securevault.core.network.HttpClientFactory
import com.example.securevault.core.network.api.AuthApiService
import com.example.securevault.core.network.api.VaultApiService
import com.example.securevault.core.network.security.PayloadEncryptor
import com.example.securevault.core.storage.DefaultSessionStorage
import com.example.securevault.core.storage.SessionStorage
import com.example.securevault.data.repository.AuthRepositoryImpl
import com.example.securevault.data.repository.VaultRepositoryImpl
import com.example.securevault.domain.repository.AuthRepository
import com.example.securevault.domain.repository.VaultRepository
import com.example.securevault.domain.usecase.GetVaultImageUseCase
import com.example.securevault.domain.usecase.LoginUseCase
import com.example.securevault.domain.usecase.LogoutUseCase
import com.example.securevault.domain.usecase.VerifyQrCodeUseCase
import com.example.securevault.presentation.login.LoginViewModel
import com.example.securevault.presentation.result.ResultViewModel
import com.example.securevault.presentation.scanner.ScannerViewModel
import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module

val coreModule = module {
    single<SessionStorage> { DefaultSessionStorage() }
    single { HttpClientFactory.create(get()) }
}

val networkModule = module {
    single { PayloadEncryptor() }
    single { AuthApiService(get()) }
    single { VaultApiService(get()) }
}

val dataModule = module {
    single<AuthRepository> { AuthRepositoryImpl(get(), get(), get()) }
    single<VaultRepository> { VaultRepositoryImpl(get(), get()) }
}

val domainModule = module {
    factory { LoginUseCase(get()) }
    factory { VerifyQrCodeUseCase(get()) }
    factory { GetVaultImageUseCase(get()) }
    factory { LogoutUseCase(get()) }
}

val presentationModule = module {
    single { LoginViewModel(get()) }
    single { ScannerViewModel(get(), get(), get()) }
    single { ResultViewModel(get(), get(), get()) }
}

val appModules = listOf(
    coreModule,
    networkModule,
    dataModule,
    domainModule,
    presentationModule
)

private var isKoinInitialized = false

fun initKoin(appDeclaration: KoinAppDeclaration = {}) {
    if (!isKoinInitialized) {
        startKoin {
            appDeclaration()
            modules(appModules)
        }
        isKoinInitialized = true
    }
}
