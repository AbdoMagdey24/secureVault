package com.example.securevault.di

import com.example.securevault.core.network.HttpClientFactory
import com.example.securevault.core.network.api.AuthApiService
import com.example.securevault.core.network.api.VaultApiService
import com.example.securevault.core.security.Encryptor
import com.example.securevault.core.security.PlatformAesEncryptor
import com.example.securevault.core.storage.DefaultSessionStorage
import com.example.securevault.core.storage.SessionStorage
import io.ktor.client.HttpClient
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Module
import org.koin.core.annotation.Named
import org.koin.core.annotation.Single
import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration
import org.koin.ksp.generated.module

@Module
class SecurityModule {
    @Single
    @Named("network")
    fun provideNetworkEncryptor(): Encryptor {
        return PlatformAesEncryptor(
            secretKey = "NetworkPayloadSecretKey32BytesLong!",
            iv = "NetworkPayloadIV16"
        )
    }

    @Single
    @Named("storage")
    fun provideStorageEncryptor(): Encryptor {
        return PlatformAesEncryptor(
            secretKey = "LocalStorageSecretKey32BytesLong!!",
            iv = "LocalStorageIV16"
        )
    }
}

@Module
class NetworkModule {
    @Single
    fun provideHttpClient(sessionStorage: SessionStorage): HttpClient {
        return HttpClientFactory.create(sessionStorage)
    }

    @Single
    fun provideAuthApiService(httpClient: HttpClient): AuthApiService {
        return AuthApiService(httpClient)
    }

    @Single
    fun provideVaultApiService(httpClient: HttpClient): VaultApiService {
        return VaultApiService(httpClient)
    }
}

@Module
class StorageModule {
    @Single(binds = [SessionStorage::class])
    fun provideSessionStorage(@Named("storage") encryptor: Encryptor): SessionStorage {
        return DefaultSessionStorage(encryptor = encryptor)
    }
}

@Module(includes = [SecurityModule::class, NetworkModule::class, StorageModule::class])
@ComponentScan("com.example.securevault")
class AppModule

private var isKoinInitialized = false

fun initKoin(appDeclaration: KoinAppDeclaration = {}) {
    if (!isKoinInitialized) {
        startKoin {
            appDeclaration()
            modules(AppModule().module)
        }
        isKoinInitialized = true
    }
}
