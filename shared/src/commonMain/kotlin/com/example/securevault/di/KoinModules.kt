package com.example.securevault.di

import com.example.securevault.core.network.HttpClientFactory
import com.example.securevault.core.network.api.AuthApiService
import com.example.securevault.core.network.api.VaultApiService
import com.example.securevault.core.security.Encryptor
import com.example.securevault.core.security.PlatformAesEncryptor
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
import org.koin.core.qualifier.named
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module

val NetworkPayloadEncryptor = named("NetworkPayloadEncryptor")
val LocalStorageEncryptor = named("LocalStorageEncryptor")

val securityModule = module {
    single<Encryptor>(NetworkPayloadEncryptor) {
        PlatformAesEncryptor(
            secretKey = "NetworkPayloadSecretKey32BytesLong!",
            iv = "NetworkPayloadIV16"
        )
    }
    single<Encryptor>(LocalStorageEncryptor) {
        PlatformAesEncryptor(
            secretKey = "LocalStorageSecretKey32BytesLong!!",
            iv = "LocalStorageIV16"
        )
    }
}

val coreModule = module {
    single<SessionStorage> { DefaultSessionStorage(encryptor = get(LocalStorageEncryptor)) }
    single { HttpClientFactory.create(get()) }
}

val networkModule = module {
    single { AuthApiService(get()) }
    single { VaultApiService(get()) }
}

val dataModule = module {
    single<AuthRepository> { AuthRepositoryImpl(get(), get(), get(NetworkPayloadEncryptor)) }
    single<VaultRepository> { VaultRepositoryImpl(get(), get(NetworkPayloadEncryptor)) }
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
    securityModule,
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
